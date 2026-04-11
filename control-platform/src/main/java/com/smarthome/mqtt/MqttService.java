package com.smarthome.mqtt;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MqttService {

    @Autowired
    private MessageChannel mqttOutputChannel;

    @Autowired
    private Gson gson;

    public void publishMessage(String topic, String payload) {
        Message<String> message = MessageBuilder.withPayload(payload)
                .setHeader("mqtt_topic", topic)
                .build();

        mqttOutputChannel.send(message);
        log.info("发送MQTT消息到 {}: {}", topic, payload);
    }

    public void sendCommand(String deviceId, String action, JsonObject parameters) {
        String cmd = convertActionToCommand(action);
        JsonObject command = new JsonObject();
        command.addProperty("cmd", cmd);
        command.add("params", parameters);

        String payload = gson.toJson(command);
        Message<String> message = MessageBuilder.withPayload(payload)
                .setHeader("mqtt_topic", "smart/home/control/" + deviceId)
                .build();

        mqttOutputChannel.send(message);
        log.info("发送MQTT命令到 {}: {}", deviceId, payload);
    }

    private String convertActionToCommand(String action) {
        switch (action) {
            case "turnOn":
                return "turn_on";
            case "turnOff":
                return "turn_off";
            case "setProperty":
                return "set_property";
            case "executeScene":
                return "execute_scene";
            default:
                return action;
        }
    }

    public void turnOnDevice(String deviceId) {
        JsonObject parameters = new JsonObject();
        parameters.addProperty("status", "on");
        sendCommand(deviceId, "turnOn", parameters);
    }

    public void turnOffDevice(String deviceId) {
        JsonObject parameters = new JsonObject();
        parameters.addProperty("status", "off");
        sendCommand(deviceId, "turnOff", parameters);
    }

    public void setDeviceProperty(String deviceId, String property, Object value) {
        JsonObject parameters = new JsonObject();
        parameters.addProperty(property, gson.toJson(value));
        sendCommand(deviceId, "setProperty", parameters);
    }

    public void executeScene(String sceneId, String[] deviceIds) {
        JsonObject parameters = new JsonObject();
        parameters.addProperty("sceneId", sceneId);
        for (int i = 0; i < deviceIds.length; i++) {
            parameters.addProperty("deviceId" + i, deviceIds[i]);
        }
        sendCommand("scene", "execute", parameters);
    }

    public void publishDeviceCreate(String deviceId, String deviceType, String deviceName) {
        publishDeviceCreate(deviceId, deviceType, deviceName, false, null);
    }

    public void publishDeviceCreate(String deviceId, String deviceType, String deviceName, boolean autoStart) {
        publishDeviceCreate(deviceId, deviceType, deviceName, autoStart, null);
    }

    public void publishDeviceCreate(String deviceId, String deviceType, String deviceName, boolean autoStart, JsonObject position) {
        JsonObject payload = new JsonObject();
        // 注意：家电平台期望的格式不包含cmd字段
        payload.addProperty("deviceId", deviceId);
        payload.addProperty("deviceType", deviceType);
        payload.addProperty("deviceName", deviceName);
        payload.addProperty("autoStart", autoStart);
        
        // 添加位置信息（如果提供）
        if (position != null) {
            payload.add("position", position);
        }
        
        Message<String> message = MessageBuilder.withPayload(gson.toJson(payload))
                .setHeader("mqtt_topic", "smart/home/device/create")
                .build();
        
        mqttOutputChannel.send(message);
        log.info("发送设备创建MQTT消息: deviceId={}, deviceType={}, deviceName={}, autoStart={}, position={}", 
                deviceId, deviceType, deviceName, autoStart, position);
    }
}
