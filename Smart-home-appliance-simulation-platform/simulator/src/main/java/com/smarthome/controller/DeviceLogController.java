package com.smarthome.controller;

import com.smarthome.model.entity.DeviceLog;
import com.smarthome.service.DeviceLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/device-logs")
@CrossOrigin(origins = "*")
public class DeviceLogController {

    @Autowired
    private DeviceLogService deviceLogService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllLogs() {
        List<DeviceLog> logs = deviceLogService.getAllLogs();
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取设备日志成功");
        response.put("data", logs);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/device/{deviceId}")
    public ResponseEntity<Map<String, Object>> getDeviceLogs(@PathVariable String deviceId) {
        List<DeviceLog> logs = deviceLogService.getDeviceLogs(deviceId);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取设备日志成功");
        response.put("data", logs);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserLogs(@PathVariable Long userId) {
        List<DeviceLog> logs = deviceLogService.getUserLogs(userId);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取用户设备日志成功");
        response.put("data", logs);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/action/{action}")
    public ResponseEntity<Map<String, Object>> getLogsByAction(@PathVariable String action) {
        List<DeviceLog> logs = deviceLogService.getLogsByAction(action);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取操作日志成功");
        response.put("data", logs);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/date-range")
    public ResponseEntity<Map<String, Object>> getLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<DeviceLog> logs = deviceLogService.getLogsByDateRange(startDate, endDate);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取日期范围日志成功");
        response.put("data", logs);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/device/{deviceId}/date-range")
    public ResponseEntity<Map<String, Object>> getDeviceLogsByDateRange(
            @PathVariable String deviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<DeviceLog> logs = deviceLogService.getDeviceLogsByDateRange(deviceId, startDate, endDate);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取设备日期范围日志成功");
        response.put("data", logs);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/device/{deviceId}/count")
    public ResponseEntity<Map<String, Object>> getDeviceActionCount(@PathVariable String deviceId) {
        long count = deviceLogService.getDeviceActionCount(deviceId);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取设备操作次数成功");
        response.put("data", count);
        return ResponseEntity.ok(response);
    }
}
