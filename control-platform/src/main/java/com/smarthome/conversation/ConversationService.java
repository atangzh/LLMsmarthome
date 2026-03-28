package com.smarthome.conversation;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class ConversationService {

    @Value("${conversation.max-history}")
    private int maxHistory;

    @Value("${conversation.context-ttl}")
    private long contextTtl;

    @Autowired(required = false)
    private RedisTemplate<String, String> redisTemplate;

    private final Map<String, JsonArray> memoryStorage = new ConcurrentHashMap<>();

    public ConversationService() {
    }

    private boolean isRedisAvailable() {
        try {
            if (redisTemplate == null || redisTemplate.getConnectionFactory() == null) {
                return false;
            }
            redisTemplate.getConnectionFactory().getConnection().ping();
            return true;
        } catch (Exception e) {
            log.debug("Redis不可用，使用内存存储", e);
            return false;
        }
    }

    public String createSession() {
        String sessionId = UUID.randomUUID().toString();
        JsonArray emptyHistory = new JsonArray();
        
        if (isRedisAvailable()) {
            redisTemplate.opsForValue().set(
                    "conversation:" + sessionId,
                    emptyHistory.toString(),
                    Duration.ofSeconds(contextTtl)
            );
        } else {
            memoryStorage.put("conversation:" + sessionId, emptyHistory);
        }
        
        log.info("创建新会话: {}", sessionId);
        return sessionId;
    }

    public JsonArray getConversationHistory(String sessionId) {
        if (isRedisAvailable()) {
            String historyJson = redisTemplate.opsForValue().get("conversation:" + sessionId);
            if (historyJson == null) {
                return new JsonArray();
            }
            return JsonParser.parseString(historyJson).getAsJsonArray();
        } else {
            return memoryStorage.getOrDefault("conversation:" + sessionId, new JsonArray());
        }
    }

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

        if (isRedisAvailable()) {
            redisTemplate.opsForValue().set(
                    "conversation:" + sessionId,
                    history.toString(),
                    Duration.ofSeconds(contextTtl)
            );
        } else {
            memoryStorage.put("conversation:" + sessionId, history);
        }

        log.debug("添加消息到会话 {}: {}", sessionId, role);
    }

    public void clearConversation(String sessionId) {
        if (isRedisAvailable()) {
            redisTemplate.delete("conversation:" + sessionId);
        } else {
            memoryStorage.remove("conversation:" + sessionId);
        }
        log.info("清除会话: {}", sessionId);
    }

    public boolean sessionExists(String sessionId) {
        if (isRedisAvailable()) {
            return Boolean.TRUE.equals(redisTemplate.hasKey("conversation:" + sessionId));
        } else {
            return memoryStorage.containsKey("conversation:" + sessionId);
        }
    }
}
