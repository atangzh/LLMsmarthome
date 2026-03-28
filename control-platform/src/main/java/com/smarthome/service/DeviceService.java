package com.smarthome.service;

import com.google.gson.Gson;
import com.smarthome.model.dto.DeviceStatus;
import com.smarthome.model.entity.Device;
import com.smarthome.mqtt.MqttMessageHandler;
import com.smarthome.mqtt.MqttService;
import com.smarthome.repository.DeviceRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class DeviceService {

    @Autowired
    private MqttService mqttService;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    @Lazy
    private MqttMessageHandler mqttMessageHandler;

    private final Gson gson = new Gson();

    public List<Device> getAllDevices() {
        return deviceRepository.findAll();
    }

    public List<Device> getDevicesByUserId(Long userId) {
        return deviceRepository.findByUserId(userId);
    }

    @Transactional
    public void assignUnassignedDevicesToUser(Long userId) {
        List<Device> unassignedDevices = deviceRepository.findByUserIdIsNull();
        for (Device device : unassignedDevices) {
            device.setUserId(userId);
            device.setLastUpdated(LocalDateTime.now());
            deviceRepository.save(device);
        }
        log.info("已将{}个未分配设备分配给用户: userId={}", unassignedDevices.size(), userId);
    }

    public Device getDeviceById(String id) {
        return deviceRepository.findById(id).orElse(null);
    }

    @Transactional
    public Device createDevice(Device device) {
        if (device.getId() == null || device.getId().isEmpty()) {
            device.setId(device.getType() + "_" + System.currentTimeMillis());
        }
        
        if (device.getStatus() == null) {
            device.setStatus("off");
        }
        
        if (device.getIsRunning() == null) {
            device.setIsRunning(false);
        }
        
        if (device.getProperties() == null) {
            device.setProperties(new HashMap<>());
        }
        
        if (device.getCreatedAt() == null) {
            device.setCreatedAt(LocalDateTime.now());
        }
        
        if (device.getLastUpdated() == null) {
            device.setLastUpdated(LocalDateTime.now());
        }
        
        deviceRepository.save(device);
        
        log.info("设备创建成功: id={}, type={}, name={}, userId={}", device.getId(), device.getType(), device.getName(), device.getUserId());
        
        return device;
    }

    @Transactional
    public Device updateDevice(String id, Device device) {
        Optional<Device> existingDeviceOpt = deviceRepository.findById(id);
        if (existingDeviceOpt.isEmpty()) {
            return null;
        }
        
        Device existingDevice = existingDeviceOpt.get();
        
        if (device.getName() != null) {
            existingDevice.setName(device.getName());
        }
        if (device.getStatus() != null) {
            existingDevice.setStatus(device.getStatus());
        }
        if (device.getPosition() != null) {
            existingDevice.setPosition(device.getPosition());
        }
        if (device.getProperties() != null) {
            existingDevice.setProperties(device.getProperties());
        }
        if (device.getIsRunning() != null) {
            existingDevice.setIsRunning(device.getIsRunning());
        }
        
        deviceRepository.save(existingDevice);
        
        log.info("设备更新成功: id={}", id);
        
        return existingDevice;
    }

    @Transactional
    public void deleteDevice(String id) {
        if (deviceRepository.existsById(id)) {
            deviceRepository.deleteById(id);
            log.info("设备删除成功: id={}", id);
        }
    }

    @Transactional
    public void startDevice(String id) {
        Optional<Device> deviceOpt = deviceRepository.findById(id);
        if (deviceOpt.isPresent()) {
            Device device = deviceOpt.get();
            device.setIsRunning(true);
            device.setStatus("on");
            device.setLastUpdated(LocalDateTime.now());
            deviceRepository.save(device);
            
            mqttMessageHandler.updateDeviceStatus(id, device.getStatus(), device.getIsRunning());
            
            String topic = "smart/home/control/" + id;
            String payload = gson.toJson(Map.of("cmd", "on", "params", Map.of()));
            mqttService.publishMessage(topic, payload);
            
            log.info("设备启动成功: id={}", id);
        }
    }

    @Transactional
    public void stopDevice(String id) {
        Optional<Device> deviceOpt = deviceRepository.findById(id);
        if (deviceOpt.isPresent()) {
            Device device = deviceOpt.get();
            device.setIsRunning(false);
            device.setStatus("off");
            device.setLastUpdated(LocalDateTime.now());
            deviceRepository.save(device);
            
            mqttMessageHandler.updateDeviceStatus(id, device.getStatus(), device.getIsRunning());
            
            String topic = "smart/home/control/" + id;
            String payload = gson.toJson(Map.of("cmd", "off", "params", Map.of()));
            mqttService.publishMessage(topic, payload);
            
            log.info("设备停止成功: id={}", id);
        }
    }

    public void sendCommand(String id, Map<String, Object> command) {
        Optional<Device> deviceOpt = deviceRepository.findById(id);
        if (deviceOpt.isPresent()) {
            Device device = deviceOpt.get();
            
            String cmd = (String) command.get("cmd");
            
            if (cmd != null) {
                if ("toggle".equals(cmd) || "on".equals(cmd) || "off".equals(cmd)) {
                    boolean isOn = !"off".equals(cmd);
                    device.setStatus(isOn ? "on" : "off");
                    device.setIsRunning(isOn);
                    device.setLastUpdated(LocalDateTime.now());
                    deviceRepository.save(device);
                    
                    mqttMessageHandler.updateDeviceStatus(id, device.getStatus(), device.getIsRunning());
                    
                    log.info("本地设备状态已更新: id={}, status={}, isRunning={}", id, device.getStatus(), device.getIsRunning());
                }
            }
            
            String topic = "smart/home/control/" + id;
            String payload = gson.toJson(command);
            mqttService.publishMessage(topic, payload);
            
            log.info("命令发送成功: id={}, command={}, topic={}", id, command, topic);
        }
    }

    public DeviceStatus getDeviceStatus(String id) {
        Optional<Device> deviceOpt = deviceRepository.findById(id);
        if (deviceOpt.isEmpty()) {
            return null;
        }
        
        Device device = deviceOpt.get();
        
        DeviceStatus status = new DeviceStatus();
        status.setDeviceId(device.getId());
        status.setStatus(device.getStatus());
        status.setIsRunning(device.getIsRunning());
        status.setProperties(device.getProperties());
        status.setLastUpdated(LocalDateTime.now());
        
        return status;
    }

    @Transactional
    public void syncDeviceFromMqtt(String deviceId, String deviceName, String deviceType, String status, boolean isRunning) {
        Optional<Device> deviceOpt = deviceRepository.findById(deviceId);
        
        if (deviceOpt.isEmpty()) {
            Device device = new Device();
            device.setId(deviceId);
            device.setName(deviceName != null ? deviceName : "未知设备");
            device.setType(deviceType);
            device.setStatus(status);
            device.setIsRunning(isRunning);
            device.setCreatedAt(LocalDateTime.now());
            device.setLastUpdated(LocalDateTime.now());
            deviceRepository.save(device);
            log.info("从MQTT同步设备: id={}, name={}, type={}, status={}", deviceId, deviceName, deviceType, status);
        } else {
            Device device = deviceOpt.get();
            device.setStatus(status);
            device.setIsRunning(isRunning);
            device.setLastUpdated(LocalDateTime.now());
            if (deviceName != null) {
                device.setName(deviceName);
            }
            if (deviceType != null) {
                device.setType(deviceType);
            }
            deviceRepository.save(device);
            log.info("从MQTT更新设备状态: id={}, name={}, type={}, status={}", deviceId, deviceName, deviceType, status);
        }
    }

    public List<Device> getDevicesByType(String type) {
        return deviceRepository.findByType(type);
    }
}