package com.smarthome.mqtt;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.smarthome.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.MessagingException;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class MqttMessageHandler implements MessageHandler {

    @Autowired
    private Gson gson;

    @Autowired
    @Lazy
    private DeviceService deviceService;

    private final Map<String, JsonObject> deviceStatusCache = new ConcurrentHashMap<>();

    @Override
    @ServiceActivator(inputChannel = "mqttInputChannel")
    public void handleMessage(Message<?> message) throws MessagingException {
        Object mqttTopicObj = message.getHeaders().get("mqtt_receivedTopic");
        String topic = mqttTopicObj != null ? mqttTopicObj.toString() : "unknown";
        String payload = message.getPayload() != null ? message.getPayload().toString() : "";

        log.info("收到MQTT消息 - Topic: {}, Payload: {}", topic, payload);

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
                    log.info("已从MQTT缓存中移除设备: {}", deviceId);
                }
            }
        } catch (Exception e) {
            log.error("处理设备控制命令失败", e);
        }
    }

    private void handleDeviceStatus(String topic, JsonObject payload) {
        String deviceId = topic.substring(topic.lastIndexOf('/') + 1);
        deviceStatusCache.put(deviceId, payload);
        log.info("更新设备状态: deviceId={}, status={}", deviceId, payload);

        try {
            String deviceName = payload.has("name") ? payload.get("name").getAsString() : null;
            String deviceType = payload.has("type") ? payload.get("type").getAsString() : null;
            String status = payload.has("status") ? payload.get("status").getAsString() : null;
            boolean isRunning = payload.has("isRunning") ? payload.get("isRunning").getAsBoolean() : false;

            deviceService.syncDeviceFromMqtt(deviceId, deviceName, deviceType, status, isRunning);
        } catch (Exception e) {
            log.error("同步设备失败", e);
        }
    }

    private void handleCommandResponse(JsonObject payload) {
        String commandId = payload.get("commandId").getAsString();
        boolean success = payload.get("success").getAsBoolean();
        log.info("命令执行结果 - CommandId: {}, Success: {}", commandId, success);
    }

    public JsonObject getDeviceStatus(String deviceId) {
        return deviceStatusCache.get(deviceId);
    }

    public Map<String, JsonObject> getAllDeviceStatuses() {
        return new ConcurrentHashMap<>(deviceStatusCache);
    }

    public void updateDeviceStatus(String deviceId, String status, boolean isRunning) {
        JsonObject cachedStatus = deviceStatusCache.get(deviceId);
        if (cachedStatus != null) {
            cachedStatus.addProperty("status", status);
            cachedStatus.addProperty("isRunning", isRunning);
            log.info("更新MQTT缓存中的设备状态: deviceId={}, status={}, isRunning={}", deviceId, status, isRunning);
        }
    }
}
