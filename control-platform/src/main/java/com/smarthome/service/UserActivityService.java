package com.smarthome.service;

import com.smarthome.model.entity.UserActivity;
import com.smarthome.repository.UserActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserActivityService {

    private final UserActivityRepository userActivityRepository;

    public void logActivity(Long userId, String username, String activityType, 
                          String activityDescription, String deviceId, String deviceName,
                          String ipAddress, String userAgent) {
        try {
            UserActivity activity = new UserActivity();
            activity.setUserId(userId);
            activity.setUsername(username);
            activity.setActivityType(activityType);
            activity.setActivityDescription(activityDescription);
            activity.setDeviceId(deviceId);
            activity.setDeviceName(deviceName);
            activity.setIpAddress(ipAddress);
            activity.setUserAgent(userAgent);
            activity.setCreatedAt(LocalDateTime.now());

            userActivityRepository.save(activity);
            log.info("用户行为已记录 - 用户: {}, 类型: {}, 描述: {}", 
                    username, activityType, activityDescription);
        } catch (Exception e) {
            log.error("记录用户行为失败", e);
        }
    }

    public void logActivity(Long userId, String username, String activityType, 
                          String activityDescription) {
        logActivity(userId, username, activityType, activityDescription, null, null, null, null);
    }

    public void logLogin(Long userId, String username, String ipAddress, String userAgent) {
        logActivity(userId, username, "LOGIN", "用户登录", null, null, ipAddress, userAgent);
    }

    public void logLogout(Long userId, String username, String ipAddress, String userAgent) {
        logActivity(userId, username, "LOGOUT", "用户登出", null, null, ipAddress, userAgent);
    }

    public void logDeviceControl(Long userId, String username, String deviceId, 
                                String deviceName, String action, String ipAddress, String userAgent) {
        logActivity(userId, username, "DEVICE_CONTROL", 
                   String.format("控制设备 %s - %s", deviceName, action), 
                   deviceId, deviceName, ipAddress, userAgent);
    }

    public void logSceneExecution(Long userId, String username, String sceneName, 
                                  String ipAddress, String userAgent) {
        logActivity(userId, username, "SCENE_EXECUTION", 
                   String.format("执行场景: %s", sceneName), 
                   null, null, ipAddress, userAgent);
    }

    public void logVoiceCommand(Long userId, String username, String command, 
                               String ipAddress, String userAgent) {
        logActivity(userId, username, "VOICE_COMMAND", 
                   String.format("语音指令: %s", command), 
                   null, null, ipAddress, userAgent);
    }

    public void logUserRegistration(Long userId, String username, String ipAddress, String userAgent) {
        logActivity(userId, username, "USER_REGISTRATION", "用户注册", null, null, ipAddress, userAgent);
    }

    public List<UserActivity> getUserActivities(Long userId) {
        return userActivityRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<UserActivity> getActivitiesByType(String activityType) {
        return userActivityRepository.findByActivityTypeOrderByCreatedAtDesc(activityType);
    }

    public List<UserActivity> getActivitiesByTimeRange(LocalDateTime start, LocalDateTime end) {
        return userActivityRepository.findByCreatedAtBetween(start, end);
    }

    public List<UserActivity> getUserActivitiesByTimeRange(Long userId, LocalDateTime start, LocalDateTime end) {
        return userActivityRepository.findByUserIdAndCreatedAtBetweenOrderByCreatedAtDesc(userId, start, end);
    }
}