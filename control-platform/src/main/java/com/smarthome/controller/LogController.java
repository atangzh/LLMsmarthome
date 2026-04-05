package com.smarthome.controller;

import com.smarthome.model.entity.DeviceLog;
import com.smarthome.model.entity.UserActivity;
import com.smarthome.service.DeviceLogService;
import com.smarthome.service.UserActivityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/logs")
@CrossOrigin(
    origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:3002", "http://localhost:3003", "http://127.0.0.1:3000", "http://127.0.0.1:3001", "http://127.0.0.1:3002", "http://127.0.0.1:3003"},
    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS},
    allowedHeaders = {"*"},
    allowCredentials = "true",
    maxAge = 3600
)
@RequiredArgsConstructor
public class LogController {

    private final DeviceLogService deviceLogService;
    private final UserActivityService userActivityService;

    @GetMapping("/device/{deviceId}")
    public ResponseEntity<List<DeviceLog>> getDeviceLogs(@PathVariable String deviceId) {
        List<DeviceLog> logs = deviceLogService.getDeviceLogs(deviceId);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/device/recent")
    public ResponseEntity<Map<String, Object>> getRecentDeviceLogs(
            @RequestParam(defaultValue = "10") int limit) {
        List<DeviceLog> allLogs = deviceLogService.getLogsByTimeRange(
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now()
        );
        
        List<DeviceLog> recentLogs = allLogs.stream()
                .limit(limit)
                .toList();
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", recentLogs);
        response.put("total", recentLogs.size());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/device/range")
    public ResponseEntity<List<DeviceLog>> getDeviceLogsByRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        List<DeviceLog> logs = deviceLogService.getLogsByTimeRange(start, end);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DeviceLog>> getUserDeviceLogs(@PathVariable Long userId) {
        List<DeviceLog> logs = deviceLogService.getUserDeviceLogs(userId);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/activity/recent")
    public ResponseEntity<Map<String, Object>> getRecentActivities(
            @RequestParam(defaultValue = "10") int limit) {
        List<UserActivity> allActivities = userActivityService.getActivitiesByTimeRange(
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now()
        );
        
        List<UserActivity> recentActivities = allActivities.stream()
                .limit(limit)
                .toList();
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", recentActivities);
        response.put("total", recentActivities.size());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/activity/{userId}")
    public ResponseEntity<List<UserActivity>> getUserActivities(@PathVariable Long userId) {
        List<UserActivity> activities = userActivityService.getUserActivities(userId);
        return ResponseEntity.ok(activities);
    }

    @GetMapping("/activity/type/{type}")
    public ResponseEntity<List<UserActivity>> getActivitiesByType(@PathVariable String type) {
        List<UserActivity> activities = userActivityService.getActivitiesByType(type);
        return ResponseEntity.ok(activities);
    }
}