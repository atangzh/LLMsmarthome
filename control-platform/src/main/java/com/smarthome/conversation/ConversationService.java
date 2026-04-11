package com.smarthome.conversation;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.smarthome.model.entity.ConversationMessage;
import com.smarthome.model.entity.ConversationSession;
import com.smarthome.repository.ConversationMessageRepository;
import com.smarthome.repository.ConversationSessionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class ConversationService {

    @Value("${conversation.max-history}")
    private int maxHistory;

    @Value("${conversation.context-ttl}")
    private long contextTtl;

    @Autowired(required = false)
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ConversationSessionRepository sessionRepository;

    @Autowired
    private ConversationMessageRepository messageRepository;

    public ConversationService() {
    }

    private volatile Boolean redisAvailableCache = null;
    private volatile long lastRedisCheckTime = 0;
    private static final long REDIS_CHECK_INTERVAL = 30000; // 30秒检查一次

    private boolean isRedisAvailable() {
        // 使用缓存结果，避免频繁检查
        long now = System.currentTimeMillis();
        if (redisAvailableCache != null && (now - lastRedisCheckTime) < REDIS_CHECK_INTERVAL) {
            return redisAvailableCache;
        }

        try {
            if (redisTemplate == null || redisTemplate.getConnectionFactory() == null) {
                redisAvailableCache = false;
                lastRedisCheckTime = now;
                return false;
            }

            // 使用超时机制检查 Redis
            redisTemplate.getConnectionFactory().getConnection().ping();
            redisAvailableCache = true;
            lastRedisCheckTime = now;
            return true;
        } catch (Exception e) {
            log.debug("Redis不可用，使用数据库存储: {}", e.getMessage());
            redisAvailableCache = false;
            lastRedisCheckTime = now;
            return false;
        }
    }

    @Transactional
    public String createSession() {
        String sessionId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusSeconds(contextTtl);

        if (isRedisAvailable()) {
            JsonArray emptyHistory = new JsonArray();
            redisTemplate.opsForValue().set(
                    "conversation:" + sessionId,
                    emptyHistory.toString(),
                    Duration.ofSeconds(contextTtl)
            );
        }

        ConversationSession session = new ConversationSession();
        session.setSessionId(sessionId);
        session.setHistoryJson("[]");
        session.setMessageCount(0);
        session.setCreatedAt(now);
        session.setUpdatedAt(now);
        session.setExpiresAt(expiresAt);
        sessionRepository.save(session);

        log.info("创建新会话: {}", sessionId);
        return sessionId;
    }

    @Transactional(readOnly = true)
    public JsonArray getConversationHistory(String sessionId) {
        if (isRedisAvailable()) {
            String historyJson = redisTemplate.opsForValue().get("conversation:" + sessionId);
            if (historyJson != null) {
                return JsonParser.parseString(historyJson).getAsJsonArray();
            }
        }

        Optional<ConversationSession> sessionOpt = sessionRepository.findBySessionId(sessionId);
        if (sessionOpt.isPresent()) {
            ConversationSession session = sessionOpt.get();
            if (session.getExpiresAt() != null && session.getExpiresAt().isBefore(LocalDateTime.now())) {
                log.debug("会话已过期: {}", sessionId);
                return new JsonArray();
            }
            return JsonParser.parseString(session.getHistoryJson()).getAsJsonArray();
        }

        return new JsonArray();
    }

    @Transactional
    public void addMessage(String sessionId, String role, String content) {
        JsonArray history = getConversationHistory(sessionId);

        JsonObject message = new JsonObject();
        message.addProperty("role", role);
        message.addProperty("content", content);

        history.add(message);

        if (history.size() > maxHistory * 2) {
            JsonArray newHistory = new JsonArray();
            int start = history.size() - maxHistory * 2;
            for (int i = start; i < history.size(); i++) {
                newHistory.add(history.get(i));
            }
            history = newHistory;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusSeconds(contextTtl);

        if (isRedisAvailable()) {
            redisTemplate.opsForValue().set(
                    "conversation:" + sessionId,
                    history.toString(),
                    Duration.ofSeconds(contextTtl)
            );
        }

        Optional<ConversationSession> sessionOpt = sessionRepository.findBySessionId(sessionId);
        if (sessionOpt.isPresent()) {
            ConversationSession session = sessionOpt.get();
            session.setHistoryJson(history.toString());
            session.setMessageCount(history.size());
            session.setUpdatedAt(now);
            session.setExpiresAt(expiresAt);
            sessionRepository.save(session);
        } else {
            ConversationSession session = new ConversationSession();
            session.setSessionId(sessionId);
            session.setHistoryJson(history.toString());
            session.setMessageCount(history.size());
            session.setCreatedAt(now);
            session.setUpdatedAt(now);
            session.setExpiresAt(expiresAt);
            sessionRepository.save(session);
        }

        Integer maxSeq = messageRepository.findMaxSequenceNumBySessionId(sessionId);
        int sequenceNum = (maxSeq != null ? maxSeq : 0) + 1;

        ConversationMessage conversationMessage = new ConversationMessage();
        conversationMessage.setSessionId(sessionId);
        conversationMessage.setRole(role);
        conversationMessage.setContent(content);
        conversationMessage.setSequenceNum(sequenceNum);
        conversationMessage.setCreatedAt(now);
        messageRepository.save(conversationMessage);

        log.debug("添加消息到会话 {}: {}", sessionId, role);
    }

    @Transactional
    public void clearConversation(String sessionId) {
        if (isRedisAvailable()) {
            redisTemplate.delete("conversation:" + sessionId);
        }

        sessionRepository.deleteBySessionId(sessionId);
        messageRepository.deleteBySessionId(sessionId);

        log.info("清除会话: {}", sessionId);
    }

    @Transactional(readOnly = true)
    public boolean sessionExists(String sessionId) {
        if (isRedisAvailable()) {
            return Boolean.TRUE.equals(redisTemplate.hasKey("conversation:" + sessionId));
        }

        Optional<ConversationSession> sessionOpt = sessionRepository.findBySessionId(sessionId);
        if (sessionOpt.isPresent()) {
            ConversationSession session = sessionOpt.get();
            return session.getExpiresAt() == null || !session.getExpiresAt().isBefore(LocalDateTime.now());
        }
        return false;
    }

    @Transactional(readOnly = true)
    public List<ConversationMessage> getMessages(String sessionId) {
        return messageRepository.findBySessionIdOrderBySequenceNumAsc(sessionId);
    }

    @Transactional
    public void cleanupExpiredSessions() {
        int deleted = sessionRepository.deleteExpiredSessions(LocalDateTime.now());
        log.info("清理过期会话: {} 个", deleted);
    }
}
