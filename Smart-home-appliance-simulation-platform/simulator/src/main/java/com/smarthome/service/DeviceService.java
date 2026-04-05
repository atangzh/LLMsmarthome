package com.smarthome.service;

import com.smarthome.model.entity.Device;
import com.smarthome.repository.DeviceRepository;
import com.smarthome.simulator.core.DeviceSimulator;
import com.smarthome.simulator.core.SimulatorManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceService {
    
    private final SimulatorManager simulatorManager;
    private final com.smarthome.mqtt.MqttClientManager mqttClientManager;
    private final DeviceRepository deviceRepository;
    private final Map<String, Device> deviceCache = new ConcurrentHashMap<>();
    
    @Autowired
    private DeviceLogService deviceLogService;
    
    /**
     * 获取所有设备
     */
    public List<Device> getAllDevices() {
        List<Device> devices = deviceRepository.findAll();
        deviceCache.clear();
        devices.forEach(device -> deviceCache.put(device.getId(), device));
        return devices;
    }
    
    /**
     * 根据用户ID获取设备
     */
    public List<Device> getDevicesByUserId(Long userId) {
        List<Device> devices = deviceRepository.findByUserId(userId);
        devices.forEach(device -> deviceCache.put(device.getId(), device));
        return devices;
    }
    
    /**
     * 根据ID获取设备
     */
    public Device getDeviceById(String id) {
        if (deviceCache.containsKey(id)) {
            return deviceCache.get(id);
        }
        Device device = deviceRepository.findById(id).orElse(null);
        if (device != null) {
            deviceCache.put(id, device);
        }
        return device;
    }
    
    /**
     * 创建设备
     */
    public Device createDevice(Device device) {
        if (deviceRepository.existsById(device.getId())) {
            throw new RuntimeException("设备ID已存在: " + device.getId());
        }
        
        device.setCreatedAt(LocalDateTime.now());
        device.setRunning(false);
        Device savedDevice = deviceRepository.save(device);
        deviceCache.put(savedDevice.getId(), savedDevice);
        
        deviceLogService.logDeviceAction(
            savedDevice.getId(),
            savedDevice.getName(),
            "CREATE",
            null,
            "SUCCESS",
            null,
            null
        );
        
        log.info("设备已创建: {} ({})", savedDevice.getId(), savedDevice.getName());
        return savedDevice;
    }
    
    /**
     * 更新设备
     */
    public Device updateDevice(String id, Device updatedDevice) {
        Device device = deviceRepository.findById(id).orElse(null);
        if (device == null) {
            throw new RuntimeException("设备不存在: " + id);
        }
        
        // 更新设备信息
        if (updatedDevice.getName() != null) {
            device.setName(updatedDevice.getName());
        }
        if (updatedDevice.getPosition() != null) {
            device.setPosition(updatedDevice.getPosition());
        }
        if (updatedDevice.getProperties() != null) {
            device.setProperties(updatedDevice.getProperties());
        }
        
        Device savedDevice = deviceRepository.save(device);
        deviceCache.put(id, savedDevice);
        
        deviceLogService.logDeviceAction(
            id,
            savedDevice.getName(),
            "UPDATE",
            null,
            "SUCCESS",
            null,
            null
        );
        
        log.info("设备已更新: {}", id);
        return savedDevice;
    }
    
    /**
     * 删除设备
     */
    public boolean deleteDevice(String id) {
        Device device = getDeviceById(id);
        String deviceName = device != null ? device.getName() : "未知设备";
        
        // 如果仿真器在运行，先停止
        if (simulatorManager.isRunning(id)) {
            simulatorManager.stopSimulator(id);
        }
        
        if (deviceRepository.existsById(id)) {
            deviceRepository.deleteById(id);
            deviceCache.remove(id);
            
            deviceLogService.logDeviceAction(
                id,
                deviceName,
                "DELETE",
                null,
                "SUCCESS",
                null,
                null
            );
            
            log.info("设备已删除: {}", id);
            return true;
        }
        return false;
    }
    
    /**
     * 启动设备仿真
     */
    public boolean startSimulator(String id) {
        Device device = getDeviceById(id);
        if (device == null) {
            throw new RuntimeException("设备不存在: " + id);
        }
        
        if (device.isRunning()) {
            log.warn("设备仿真器已在运行: {}", id);
            return false;
        }
        
        DeviceSimulator simulator = simulatorManager.createSimulator(id, device.getType());
        if (simulator != null) {
            device.setRunning(true);
            deviceRepository.save(device);
            deviceCache.put(id, device);
            log.info("设备仿真器已启动: {}", id);
            return true;
        }
        return false;
    }
    
    /**
     * 停止设备仿真
     */
    public boolean stopSimulator(String id) {
        Device device = getDeviceById(id);
        if (device == null) {
            throw new RuntimeException("设备不存在: " + id);
        }
        
        if (!device.isRunning()) {
            log.warn("设备仿真器未运行: {}", id);
            return false;
        }
        
        boolean stopped = simulatorManager.stopSimulator(id);
        if (stopped) {
            device.setRunning(false);
            deviceRepository.save(device);
            deviceCache.put(id, device);
            log.info("设备仿真器已停止: {}", id);
        }
        return stopped;
    }
    
    /**
     * 获取设备状态
     */
    public Map<String, Object> getDeviceStatus(String id) {
        DeviceSimulator simulator = simulatorManager.getSimulator(id);
        if (simulator != null) {
            return simulator.getStatus();
        }
        return Map.of("error", "设备仿真器未运行");
    }
    
    /**
     * 发送设备指令
     */
    public Map<String, Object> sendCommand(String id, String cmd, Map<String, Object> params) {
        DeviceSimulator simulator = simulatorManager.getSimulator(id);
        if (simulator == null) {
            deviceLogService.logDeviceAction(
                id,
                getDeviceById(id) != null ? getDeviceById(id).getName() : "未知设备",
                cmd,
                params != null ? new com.google.gson.Gson().toJson(params) : null,
                "FAILED",
                null,
                null
            );
            return Map.of("code", 500, "msg", "设备仿真器未运行");
        }
        
        // 执行命令
        Map<String, Object> commandResult = simulator.handleCommand(cmd, params);
        
        // 记录设备操作日志
        String result = (commandResult.get("code") != null && (int)commandResult.get("code") == 200) ? "SUCCESS" : "FAILED";
        deviceLogService.logDeviceAction(
            id,
            getDeviceById(id) != null ? getDeviceById(id).getName() : "未知设备",
            cmd,
            params != null ? new com.google.gson.Gson().toJson(params) : null,
            result,
            null,
            null
        );
        
        // 如果命令执行成功,通过 MQTT 推送最新状态并返回
        if (commandResult.get("code") != null && (int)commandResult.get("code") == 200) {
            Map<String, Object> status = simulator.getStatus();
            
            // 通过 MQTT 发布设备状态，让仿真平台前端实时更新
            String statusTopic = "smart/home/status/" + id;
            String statusPayload = new com.google.gson.Gson().toJson(status);
            mqttClientManager.publish(statusTopic, statusPayload);
            
            return status;
        }
        
        // 如果命令执行失败,返回错误信息
        return commandResult;
    }
    
    /**
     * 获取可发现的设备列表
     * 返回所有已创建但未被用户添加的设备
     */
    public List<Device> getDiscoverableDevices() {
        // 返回所有设备（在实际应用中，这里可以过滤已添加的设备）
        List<Device> devices = deviceRepository.findAll();
        devices.forEach(device -> deviceCache.put(device.getId(), device));
        return devices;
    }
    
    /**
     * 添加设备到用户列表
     * 在实际应用中，这里会将设备关联到用户账户
     */
    public Device addDeviceToUser(String id) {
        Device device = getDeviceById(id);
        if (device == null) {
            return null;
        }
        
        // 标记设备已被添加（在实际应用中，这里会创建用户-设备关联）
        log.info("设备已添加到用户列表: {} ({})", device.getId(), device.getName());
        return device;
    }
}
