package com.smarthome.config;

import com.smarthome.ai.DeepSeekService;
import com.smarthome.conversation.ConversationService;
import com.smarthome.mqtt.MqttMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CacheCleanupScheduler {

    @Autowired
    private ConversationService conversationService;

    @Autowired
    private MqttMessageHandler mqttMessageHandler;

    @Autowired
    private DeepSeekService deepSeekService;

    @Scheduled(fixedRate = 3600000)
    public void cleanupExpiredConversations() {
        log.info("开始清理过期会话...");
        try {
            conversationService.cleanupExpiredSessions();
        } catch (Exception e) {
            log.error("清理过期会话失败", e);
        }
    }

    @Scheduled(fixedRate = 86400000)
    public void cleanupOldDeviceCache() {
        log.info("开始清理旧设备状态缓存...");
        try {
            mqttMessageHandler.cleanupOldCache(7);
        } catch (Exception e) {
            log.error("清理旧设备状态缓存失败", e);
        }
    }

    @Scheduled(fixedRate = 3600000)
    public void cleanupExpiredAiCache() {
        log.info("开始清理过期AI响应缓存...");
        try {
            deepSeekService.cleanupExpiredCache();
        } catch (Exception e) {
            log.error("清理过期AI响应缓存失败", e);
        }
    }
}
