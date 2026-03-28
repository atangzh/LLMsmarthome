package com.smarthome.controller;

import com.smarthome.model.entity.UserActivity;
import com.smarthome.service.UserActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user-activities")
@CrossOrigin(origins = "*")
public class UserActivityController {

    @Autowired
    private UserActivityService userActivityService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllActivities() {
        List<UserActivity> activities = userActivityService.getAllActivities();
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取用户活动成功");
        response.put("data", activities);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserActivities(@PathVariable Long userId) {
        List<UserActivity> activities = userActivityService.getUserActivities(userId);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取用户活动成功");
        response.put("data", activities);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<Map<String, Object>> getUserActivitiesByUsername(@PathVariable String username) {
        List<UserActivity> activities = userActivityService.getUserActivities(username);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取用户活动成功");
        response.put("data", activities);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/type/{activityType}")
    public ResponseEntity<Map<String, Object>> getActivitiesByType(@PathVariable String activityType) {
        List<UserActivity> activities = userActivityService.getActivitiesByType(activityType);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取活动类型成功");
        response.put("data", activities);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}/date-range")
    public ResponseEntity<Map<String, Object>> getUserActivitiesByDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<UserActivity> activities = userActivityService.getUserActivitiesByDateRange(userId, startDate, endDate);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取用户日期范围活动成功");
        response.put("data", activities);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/type/{activityType}/date-range")
    public ResponseEntity<Map<String, Object>> getActivitiesByTypeAndDateRange(
            @PathVariable String activityType,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<UserActivity> activities = userActivityService.getActivitiesByTypeAndDateRange(activityType, startDate, endDate);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取活动类型日期范围成功");
        response.put("data", activities);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}/count")
    public ResponseEntity<Map<String, Object>> getUserActivityCount(@PathVariable Long userId) {
        long count = userActivityService.getUserActivityCount(userId);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取用户活动次数成功");
        response.put("data", count);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/type/{activityType}/count")
    public ResponseEntity<Map<String, Object>> getActivityTypeCount(@PathVariable String activityType) {
        long count = userActivityService.getActivityTypeCount(activityType);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "获取活动类型次数成功");
        response.put("data", count);
        return ResponseEntity.ok(response);
    }
}
