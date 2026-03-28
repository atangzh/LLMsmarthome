package com.smarthome.controller;

import com.smarthome.common.Result;
import com.smarthome.model.dto.CommandDTO;
import com.smarthome.model.entity.Device;
import com.smarthome.service.DeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DeviceController {
    
    private final DeviceService deviceService;
    
    /**
     * 获取所有设备
     */
    @GetMapping
    public Result<List<Device>> getAllDevices() {
        List<Device> devices = deviceService.getAllDevices();
        return Result.success(devices);
    }
    
    /**
     * 根据用户ID获取设备
     */
    @GetMapping("/user/{userId}")
    public Result<List<Device>> getDevicesByUserId(@PathVariable Long userId) {
        List<Device> devices = deviceService.getDevicesByUserId(userId);
        return Result.success(devices);
    }
    
    /**
     * 获取设备详情
     */
    @GetMapping("/{id}")
    public Result<Device> getDevice(@PathVariable String id) {
        Device device = deviceService.getDeviceById(id);
        if (device == null) {
            return Result.error("设备不存在");
        }
        return Result.success(device);
    }
    
    /**
     * 创建设备
     */
    @PostMapping
    public Result<Device> createDevice(@RequestBody Device device) {
        try {
            if (device.getUserId() == null) {
                return Result.error("用户ID不能为空");
            }
            Device created = deviceService.createDevice(device);
            return Result.success(created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新设备
     */
    @PutMapping("/{id}")
    public Result<Device> updateDevice(@PathVariable String id, @RequestBody Device device) {
        try {
            Device updated = deviceService.updateDevice(id, device);
            return Result.success(updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除设备
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteDevice(@PathVariable String id) {
        boolean deleted = deviceService.deleteDevice(id);
        if (deleted) {
            return Result.success(null);
        }
        return Result.error("删除失败");
    }
    
    /**
     * 启动设备仿真
     */
    @PostMapping("/{id}/start")
    public Result<Void> startSimulator(@PathVariable String id) {
        try {
            boolean started = deviceService.startSimulator(id);
            if (started) {
                return Result.success(null, "设备仿真器已启动");
            }
            return Result.error("启动失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 停止设备仿真
     */
    @PostMapping("/{id}/stop")
    public Result<Void> stopSimulator(@PathVariable String id) {
        try {
            boolean stopped = deviceService.stopSimulator(id);
            if (stopped) {
                return Result.success(null, "设备仿真器已停止");
            }
            return Result.error("停止失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取设备状态
     */
    @GetMapping("/{id}/status")
    public Result<Map<String, Object>> getDeviceStatus(@PathVariable String id) {
        Map<String, Object> status = deviceService.getDeviceStatus(id);
        return Result.success(status);
    }
    
    /**
     * 发送控制指令
     */
    @PostMapping("/{id}/command")
    public Result<Map<String, Object>> sendCommand(
            @PathVariable String id,
            @RequestBody CommandDTO command) {
        log.info("收到设备控制指令: {} -> cmd='{}', params={}", id, command.getCmd(), command.getParams());
        Map<String, Object> result = deviceService.sendCommand(
                id, command.getCmd(), command.getParams());
        return Result.success(result);
    }
    
    /**
     * 获取可发现的设备列表（未添加的设备）
     * 用于 Android App 的设备发现功能
     */
    @GetMapping("/discoverable")
    public Result<List<Device>> getDiscoverableDevices() {
        List<Device> devices = deviceService.getDiscoverableDevices();
        return Result.success(devices);
    }
    
    /**
     * 添加设备到用户列表
     * 用于 Android App 添加已发现的设备
     */
    @PostMapping("/{id}/add")
    public Result<Device> addDeviceToUser(@PathVariable String id) {
        try {
            Device device = deviceService.addDeviceToUser(id);
            if (device != null) {
                return Result.success(device, "设备已添加");
            }
            return Result.error("设备不存在或已添加");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
