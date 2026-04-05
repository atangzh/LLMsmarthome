package com.smarthome.mqtt;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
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
    private Gson gson;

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
            JsonObject jsonPayload = gson.fromJson(payload, JsonObject.class);

            if (topic.startsWith("smart/home/status/")) {
                handleDeviceStatus(topic, jsonPayload);
            } else if (topic.equals("smart/home/response")) {
                handleCommandResponse(jsonPayload);
            } else if (topic.startsWith("smart/home/control/")) {
                handleDeviceControl(topic, jsonPayload);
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
            if (payload.has("cmd")) {
                String cmd = payload.get("cmd").getAsString();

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
            String deviceName = payload.has("name") ? payload.get("name").getAsString() : null;
            String deviceType = payload.has("type") ? payload.get("type").getAsString() : null;
            String status = payload.has("status") ? payload.get("status").getAsString() : null;
            boolean isRunning = payload.has("isRunning") ? payload.get("isRunning").getAsBoolean() : false;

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
        if (payload.has("commandId")) {
            String commandId = payload.get("commandId").getAsString();
            boolean success = payload.has("success") ? payload.get("success").getAsBoolean() : false;
            log.info("命令执行结果 - CommandId: {}, Success: {}", commandId, success);
        }
    }

    @Transactional(readOnly = true)
    public JsonObject getDeviceStatus(String deviceId) {
        JsonObject cached = deviceStatusCache.get(deviceId);
        if (cached != null) {
            return cached;
        }

        Optional<DeviceStatusCache> cacheOpt = deviceStatusCacheRepository.findByDeviceId(deviceId);
        if (cacheOpt.isPresent()) {
            DeviceStatusCache cache = cacheOpt.get();
            if (cache.getProperties() != null) {
                return gson.fromJson(cache.getProperties(), JsonObject.class);
            }
        }
        return null;
    }

    @Transactional(readOnly = true)
    public Map<String, JsonObject> getAllDeviceStatuses() {
        Map<String, JsonObject> result = new HashMap<>(deviceStatusCache);

        List<DeviceStatusCache> allCaches = deviceStatusCacheRepository.findAll();
        for (DeviceStatusCache cache : allCaches) {
            if (!result.containsKey(cache.getDeviceId()) && cache.getProperties() != null) {
                result.put(cache.getDeviceId(), gson.fromJson(cache.getProperties(), JsonObject.class));
            }
        }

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
