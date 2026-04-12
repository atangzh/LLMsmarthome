package com.smarthome.mqtt;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.smarthome.model.entity.DeviceStatusCache;
import com.smarthome.model.entity.MqttMessageLog;
import com.smarthome.repository.DeviceStatusCacheRepository;
import com.smarthome.repository.MqttMessageLogRepository;
import com.smarthome.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.MessagingException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class MqttMessageHandler implements MessageHandler {

    @Autowired
    @Lazy
    private DeviceService deviceService;

    @Autowired
    private DeviceStatusCacheRepository deviceStatusCacheRepository;

    @Autowired
    private MqttMessageLogRepository mqttMessageLogRepository;

    private final Map<String, JsonObject> deviceStatusCache = new ConcurrentHashMap<>();

    @Override
    @ServiceActivator(inputChannel = "mqttInputChannel")
    @Transactional
    public void handleMessage(Message<?> message) throws MessagingException {
        Object mqttTopicObj = message.getHeaders().get("mqtt_receivedTopic");
        String topic = mqttTopicObj != null ? mqttTopicObj.toString() : "unknown";
        String payload = message.getPayload() != null ? message.getPayload().toString() : "";

        log.info("收到MQTT消息 - Topic: {}, Payload: {}", topic, payload);

        String deviceId = extractDeviceId(topic);
        String messageType = determineMessageType(topic);

        saveMqttMessageLog(topic, payload, deviceId, messageType);

        try {
            // 先检查是否为有效的 JSON 对象
            JsonElement jsonElement;
            try {
                jsonElement = JsonParser.parseString(payload);
            } catch (Exception e) {
                log.error("❌ 无法解析 MQTT 消息为 JSON: {}", payload);
                return;
            }

            if (!jsonElement.isJsonObject()) {
                log.error("❌ MQTT 消息不是 JSON 对象，实际类型: {}，内容: {}",
                    jsonElement.getClass().getSimpleName(), payload);
                return;
            }

            JsonObject jsonPayload = jsonElement.getAsJsonObject();

            if (topic.startsWith("smart/home/status/")) {
                handleDeviceStatus(topic, jsonPayload);
            } else if (topic.equals("smart/home/response")) {
                handleCommandResponse(jsonPayload);
            } else if (topic.startsWith("smart/home/control/")) {
                handleDeviceControl(topic, jsonPayload);
            } else if (topic.equals("smart/home/device/create")) {
                handleDeviceCreate(jsonPayload);
            }
        } catch (Exception e) {
            log.error("处理MQTT消息失败", e);
        }
    }

    private String extractDeviceId(String topic) {
        if (topic.startsWith("smart/home/status/") || topic.startsWith("smart/home/control/")) {
            return topic.substring(topic.lastIndexOf('/') + 1);
        }
        return null;
    }

    private String determineMessageType(String topic) {
        if (topic.startsWith("smart/home/status/")) {
            return "STATUS";
        } else if (topic.equals("smart/home/response")) {
            return "RESPONSE";
        } else if (topic.startsWith("smart/home/control/")) {
            return "CONTROL";
        }
        return "UNKNOWN";
    }

    @Transactional
    public void saveMqttMessageLog(String topic, String payload, String deviceId, String messageType) {
        try {
            MqttMessageLog logEntry = new MqttMessageLog();
            logEntry.setTopic(topic);
            logEntry.setPayload(payload);
            logEntry.setDeviceId(deviceId);
            logEntry.setMessageType(messageType);
            logEntry.setQos(0);
            logEntry.setRetained(false);
            mqttMessageLogRepository.save(logEntry);
        } catch (Exception e) {
            log.error("保存MQTT消息日志失败", e);
        }
    }

    private void handleDeviceControl(String topic, JsonObject payload) {
        String deviceId = topic.substring(topic.lastIndexOf('/') + 1);
        log.info("收到设备控制命令 - DeviceId: {}, Payload: {}", deviceId, payload);

        try {
            if (payload.has("cmd") && !payload.get("cmd").isJsonNull()) {
                String cmd = null;
                try {
                    cmd = payload.get("cmd").getAsString();
                } catch (Exception e) {
                    log.error("解析 cmd 字段失败: {}", e.getMessage());
                    return;
                }

                if ("delete".equals(cmd)) {
                    log.info("删除设备: deviceId={}", deviceId);
                    deviceService.deleteDevice(deviceId);

                    deviceStatusCache.remove(deviceId);
                    deviceStatusCacheRepository.deleteById(
                        deviceStatusCacheRepository.findByDeviceId(deviceId)
                            .map(DeviceStatusCache::getId)
                            .orElse(null)
                    );
                    log.info("已从缓存中移除设备: {}", deviceId);
                }
            }
        } catch (Exception e) {
            log.error("处理设备控制命令失败", e);
        }
    }

    @Transactional
    public void handleDeviceStatus(String topic, JsonObject payload) {
        String deviceId = topic.substring(topic.lastIndexOf('/') + 1);
        deviceStatusCache.put(deviceId, payload);
        log.info("更新设备状态: deviceId={}, status={}", deviceId, payload);

        try {
            // 安全地获取设备信息
            String deviceName = null;
            if (payload.has("name") && !payload.get("name").isJsonNull()) {
                try {
                    deviceName = payload.get("name").getAsString();
                } catch (Exception e) {
                    log.warn("解析 name 字段失败: {}", e.getMessage());
                }
            }
            
            String deviceType = null;
            if (payload.has("type") && !payload.get("type").isJsonNull()) {
                try {
                    deviceType = payload.get("type").getAsString();
                } catch (Exception e) {
                    log.warn("解析 type 字段失败: {}", e.getMessage());
                }
            }
            
            String status = null;
            if (payload.has("status") && !payload.get("status").isJsonNull()) {
                try {
                    status = payload.get("status").getAsString();
                } catch (Exception e) {
                    log.warn("解析 status 字段失败: {}", e.getMessage());
                }
            }
            
            boolean isRunning = false;
            if (payload.has("isRunning") && !payload.get("isRunning").isJsonNull()) {
                try {
                    isRunning = payload.get("isRunning").getAsBoolean();
                } catch (Exception e) {
                    log.warn("解析 isRunning 字段失败: {}", e.getMessage());
                }
            }

            saveDeviceStatusCache(deviceId, deviceName, deviceType, status, isRunning, payload);

            deviceService.syncDeviceFromMqtt(deviceId, deviceName, deviceType, status, isRunning);
        } catch (Exception e) {
            log.error("同步设备失败", e);
        }
    }

    @Transactional
    public void saveDeviceStatusCache(String deviceId, String deviceName, String deviceType, String status, boolean isRunning, JsonObject properties) {
        try {
            Optional<DeviceStatusCache> existingCache = deviceStatusCacheRepository.findByDeviceId(deviceId);
            LocalDateTime now = LocalDateTime.now();

            DeviceStatusCache cache;
            if (existingCache.isPresent()) {
                cache = existingCache.get();
            } else {
                cache = new DeviceStatusCache();
                cache.setDeviceId(deviceId);
                cache.setCachedAt(now);
            }

            cache.setDeviceName(deviceName);
            cache.setDeviceType(deviceType);
            cache.setStatus(status != null ? status : "unknown");
            cache.setIsRunning(isRunning);
            cache.setProperties(properties != null ? properties.toString() : null);
            cache.setUpdatedAt(now);

            deviceStatusCacheRepository.save(cache);
        } catch (Exception e) {
            log.error("保存设备状态缓存失败", e);
        }
    }

    private void handleCommandResponse(JsonObject payload) {
        if (payload.has("commandId") && !payload.get("commandId").isJsonNull()) {
            try {
                String commandId = payload.get("commandId").getAsString();
                boolean success = false;
                if (payload.has("success") && !payload.get("success").isJsonNull()) {
                    try {
                        success = payload.get("success").getAsBoolean();
                    } catch (Exception e) {
                        log.warn("解析 success 字段失败: {}", e.getMessage());
                    }
                }
                log.info("命令执行结果 - CommandId: {}, Success: {}", commandId, success);
            } catch (Exception e) {
                log.error("解析命令响应失败: {}", e.getMessage());
            }
        }
    }

    private void handleDeviceCreate(JsonObject payload) {
        log.info("收到设备创建消息: {}", payload);
        try {
            String deviceId = null;
            String deviceName = null;
            String deviceType = null;
            
            if (payload.has("deviceId") && !payload.get("deviceId").isJsonNull()) {
                deviceId = payload.get("deviceId").getAsString();
            }
            if (payload.has("deviceName") && !payload.get("deviceName").isJsonNull()) {
                deviceName = payload.get("deviceName").getAsString();
            }
            if (payload.has("deviceType") && !payload.get("deviceType").isJsonNull()) {
                deviceType = payload.get("deviceType").getAsString();
            }
            
            if (deviceId != null && deviceType != null) {
                // 创建设备状态缓存
                JsonObject deviceStatus = new JsonObject();
                deviceStatus.addProperty("deviceId", deviceId);
                deviceStatus.addProperty("name", deviceName != null ? deviceName : deviceId);
                deviceStatus.addProperty("type", deviceType);
                deviceStatus.addProperty("status", "off");
                deviceStatus.addProperty("isRunning", false);
                
                // 添加到内存缓存
                deviceStatusCache.put(deviceId, deviceStatus);
                
                // 保存到数据库
                saveDeviceStatusCache(deviceId, deviceName, deviceType, "off", false, deviceStatus);
                
                log.info("设备已创建并缓存: deviceId={}, type={}", deviceId, deviceType);
            } else {
                log.warn("设备创建消息缺少必要字段: deviceId={}, deviceType={}", deviceId, deviceType);
            }
        } catch (Exception e) {
            log.error("处理设备创建消息失败", e);
        }
    }

    @Transactional(readOnly = true)
    public JsonObject getDeviceStatus(String deviceId) {
        // 首先检查内存缓存
        JsonObject cached = deviceStatusCache.get(deviceId);
        if (cached != null) {
            // 检查缓存是否过期（5分钟）
            if (isCacheValid(deviceId)) {
                return cached;
            } else {
                log.warn("设备 {} 的内存缓存已过期", deviceId);
                deviceStatusCache.remove(deviceId);
            }
        }

        Optional<DeviceStatusCache> cacheOpt = deviceStatusCacheRepository.findByDeviceId(deviceId);
        if (cacheOpt.isPresent()) {
            DeviceStatusCache cache = cacheOpt.get();
            // 检查数据库缓存是否过期（5分钟）
            if (cache.getUpdatedAt() != null &&
                cache.getUpdatedAt().isAfter(LocalDateTime.now().minusMinutes(5))) {
                if (cache.getProperties() != null) {
                    try {
                        JsonElement element = JsonParser.parseString(cache.getProperties());
                        if (element.isJsonObject()) {
                            JsonObject result = element.getAsJsonObject();
                            // 更新内存缓存
                            deviceStatusCache.put(deviceId, result);
                            return result;
                        } else {
                            log.warn("设备 {} 的属性不是 JSON 对象: {}", deviceId, cache.getProperties());
                        }
                    } catch (Exception e) {
                        log.error("解析设备 {} 的属性失败: {}", deviceId, e.getMessage());
                    }
                }
            } else {
                log.warn("设备 {} 的数据库缓存已过期，更新时间: {}", deviceId, cache.getUpdatedAt());
            }
        }
        return null;
    }

    private boolean isCacheValid(String deviceId) {
        Optional<DeviceStatusCache> cacheOpt = deviceStatusCacheRepository.findByDeviceId(deviceId);
        if (cacheOpt.isPresent()) {
            DeviceStatusCache cache = cacheOpt.get();
            return cache.getUpdatedAt() != null &&
                   cache.getUpdatedAt().isAfter(LocalDateTime.now().minusMinutes(5));
        }
        return false;
    }

    @Transactional(readOnly = true)
    public Map<String, JsonObject> getAllDeviceStatuses() {
        Map<String, JsonObject> result = new HashMap<>();
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);

        // 只返回最近5分钟内有更新的设备
        List<DeviceStatusCache> allCaches = deviceStatusCacheRepository.findAll();
        for (DeviceStatusCache cache : allCaches) {
            // 检查设备是否在5分钟内有更新
            if (cache.getUpdatedAt() != null && cache.getUpdatedAt().isAfter(fiveMinutesAgo)) {
                if (cache.getProperties() != null) {
                    try {
                        JsonElement element = JsonParser.parseString(cache.getProperties());
                        if (element.isJsonObject()) {
                            result.put(cache.getDeviceId(), element.getAsJsonObject());
                        } else {
                            log.warn("设备 {} 的属性不是 JSON 对象: {}", cache.getDeviceId(), cache.getProperties());
                        }
                    } catch (Exception e) {
                        log.error("解析设备 {} 的属性失败: {}", cache.getDeviceId(), e.getMessage());
                    }
                }
            } else {
                log.debug("设备 {} 的缓存已过期，跳过", cache.getDeviceId());
            }
        }

        // 更新内存缓存，移除过期的设备
        deviceStatusCache.entrySet().removeIf(entry -> !result.containsKey(entry.getKey()));

        log.info("获取所有设备状态，有效设备数: {}", result.size());
        return result;
    }

    @Transactional
    public void updateDeviceStatus(String deviceId, String status, boolean isRunning) {
        JsonObject cachedStatus = deviceStatusCache.get(deviceId);
        if (cachedStatus != null) {
            cachedStatus.addProperty("status", status);
            cachedStatus.addProperty("isRunning", isRunning);
            log.info("更新内存缓存中的设备状态: deviceId={}, status={}, isRunning={}", deviceId, status, isRunning);
        }

        Optional<DeviceStatusCache> cacheOpt = deviceStatusCacheRepository.findByDeviceId(deviceId);
        if (cacheOpt.isPresent()) {
            DeviceStatusCache cache = cacheOpt.get();
            cache.setStatus(status);
            cache.setIsRunning(isRunning);
            cache.setUpdatedAt(LocalDateTime.now());

            if (cachedStatus != null) {
                cache.setProperties(cachedStatus.toString());
            }

            deviceStatusCacheRepository.save(cache);
            log.info("更新数据库缓存中的设备状态: deviceId={}", deviceId);
        }
    }

    @Transactional
    public void cleanupOldCache(int daysToKeep) {
        LocalDateTime before = LocalDateTime.now().minusDays(daysToKeep);
        int deleted = deviceStatusCacheRepository.deleteByUpdatedAtBefore(before);
        log.info("清理旧设备状态缓存: {} 条记录", deleted);
    }
}
