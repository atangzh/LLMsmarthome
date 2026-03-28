package com.smarthome.controller;

import com.google.gson.JsonObject;
import com.smarthome.model.dto.DeviceStatus;
import com.smarthome.model.entity.Device;
import com.smarthome.mqtt.MqttMessageHandler;
import com.smarthome.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@CrossOrigin(
    origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:3002", "http://localhost:3003", "http://127.0.0.1:3000", "http://127.0.0.1:3001", "http://127.0.0.1:3002", "http://127.0.0.1:3003"},
    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS},
    allowedHeaders = {"*"},
    allowCredentials = "true",
    maxAge = 3600
)
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private MqttMessageHandler mqttMessageHandler;

    @GetMapping("/devices")
    public ResponseEntity<List<Device>> getAllDevices() {
        log.info("获取所有设备");
        List<Device> devices = deviceService.getAllDevices();
        return ResponseEntity.ok(devices);
    }

    @PostMapping("/devices/assign-to-user/{userId}")
    public ResponseEntity<Void> assignDevicesToUser(@PathVariable Long userId) {
        log.info("将无用户设备分配给用户: userId={}", userId);
        deviceService.assignUnassignedDevicesToUser(userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/devices/user/{userId}")
    public ResponseEntity<List<Device>> getDevicesByUserId(@PathVariable Long userId) {
        log.info("获取用户设备: userId={}", userId);
        List<Device> devices = deviceService.getDevicesByUserId(userId);
        return ResponseEntity.ok(devices);
    }

    @GetMapping("/devices/{id}")
    public ResponseEntity<Device> getDevice(@PathVariable String id) {
        log.info("获取设备: id={}", id);
        Device device = deviceService.getDeviceById(id);
        if (device == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(device);
    }

    @PostMapping("/devices")
    public ResponseEntity<Device> createDevice(@RequestBody Device device) {
        log.info("创建设备: type={}, name={}", device.getType(), device.getName());
        try {
            Device createdDevice = deviceService.createDevice(device);
            return ResponseEntity.ok(createdDevice);
        } catch (Exception e) {
            log.error("创建设备失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/devices/{id}")
    public ResponseEntity<Device> updateDevice(@PathVariable String id, @RequestBody Device device) {
        log.info("更新设备: id={}", id);
        Device updatedDevice = deviceService.updateDevice(id, device);
        if (updatedDevice == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedDevice);
    }

    @DeleteMapping("/devices/{id}")
    public ResponseEntity<Void> deleteDevice(@PathVariable String id) {
        log.info("删除设备: id={}", id);
        deviceService.deleteDevice(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/devices/{id}/start")
    public ResponseEntity<Void> startDevice(@PathVariable String id) {
        log.info("启动设备: id={}", id);
        deviceService.startDevice(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/devices/{id}/stop")
    public ResponseEntity<Void> stopDevice(@PathVariable String id) {
        log.info("停止设备: id={}", id);
        deviceService.stopDevice(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/devices/{id}/command")
    public ResponseEntity<Void> sendCommand(@PathVariable String id, @RequestBody Map<String, Object> command) {
        log.info("发送命令: id={}, command={}", id, command);
        deviceService.sendCommand(id, command);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/devices/{id}/status")
    public ResponseEntity<DeviceStatus> getDeviceStatus(@PathVariable String id) {
        log.info("获取设备状态: id={}", id);
        DeviceStatus status = deviceService.getDeviceStatus(id);
        if (status == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(status);
    }

    @GetMapping("/mqtt/devices")
    public ResponseEntity<List<DeviceStatus>> getAllMqttDevices() {
        log.info("获取所有MQTT缓存的设备状态");
        Map<String, JsonObject> allDevices = mqttMessageHandler.getAllDeviceStatuses();
        List<DeviceStatus> deviceStatuses = new ArrayList<>();

        for (Map.Entry<String, JsonObject> entry : allDevices.entrySet()) {
            JsonObject device = entry.getValue();
            
            String deviceStatus = device.has("status") ? device.get("status").getAsString() : "unknown";
            
            if ("deleted".equals(deviceStatus)) {
                log.info("跳过已删除的设备: {}", entry.getKey());
                continue;
            }
            
            log.info("处理设备 - ID: {}, 完整数据: {}", entry.getKey(), device);
            
            DeviceStatus status = new DeviceStatus();
            status.setDeviceId(entry.getKey());
            
            if (device.has("name")) {
                String name = device.get("name").getAsString();
                status.setDeviceName(name);
                log.info("设备名称: {}", name);
            } else {
                status.setDeviceName("未知设备");
                log.warn("设备 {} 缺少 name 字段", entry.getKey());
            }
            
            status.setStatus(deviceStatus);
            status.setIsRunning(device.has("isRunning") ? device.get("isRunning").getAsBoolean() : false);

            if (device.has("properties")) {
                try {
                    com.google.gson.reflect.TypeToken<Map<String, Object>> typeToken = 
                        new com.google.gson.reflect.TypeToken<Map<String, Object>>() {};
                    Map<String, Object> properties = new com.google.gson.Gson().fromJson(
                        device.get("properties"), typeToken.getType());
                    status.setProperties(properties);
                } catch (Exception e) {
                    log.error("解析设备属性失败", e);
                    status.setProperties(null);
                }
            } else {
                status.setProperties(null);
            }

            deviceStatuses.add(status);
        }

        log.info("返回{}个设备状态", deviceStatuses.size());
        return ResponseEntity.ok(deviceStatuses);
    }
}
