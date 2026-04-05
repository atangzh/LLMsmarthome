package com.smarthome.service;

import com.smarthome.model.entity.UserActivity;
import com.smarthome.repository.UserActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class UserActivityService {

    @Autowired
    private UserActivityRepository userActivityRepository;

    public UserActivity logUserActivity(Long userId, String username, String activityType, String activityDescription) {
        UserActivity activity = new UserActivity();
        activity.setUserId(userId);
        activity.setUsername(username);
        activity.setActivityType(activityType);
        activity.setActivityDescription(activityDescription);
        return userActivityRepository.save(activity);
    }

    public UserActivity logUserActivity(Long userId, String username, String activityType, String activityDescription, String deviceId, String deviceName) {
        UserActivity activity = new UserActivity();
        activity.setUserId(userId);
        activity.setUsername(username);
        activity.setActivityType(activityType);
        activity.setActivityDescription(activityDescription);
        activity.setDeviceId(deviceId);
        activity.setDeviceName(deviceName);
        return userActivityRepository.save(activity);
    }

    public UserActivity logUserActivity(Long userId, String username, String activityType, String activityDescription, String deviceId, String deviceName, String ipAddress, String userAgent) {
        UserActivity activity = new UserActivity();
        activity.setUserId(userId);
        activity.setUsername(username);
        activity.setActivityType(activityType);
        activity.setActivityDescription(activityDescription);
        activity.setDeviceId(deviceId);
        activity.setDeviceName(deviceName);
        activity.setIpAddress(ipAddress);
        activity.setUserAgent(userAgent);
        return userActivityRepository.save(activity);
    }

    public List<UserActivity> getUserActivities(Long userId) {
        return userActivityRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<UserActivity> getUserActivities(String username) {
        return userActivityRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    public List<UserActivity> getActivitiesByType(String activityType) {
        return userActivityRepository.findByActivityTypeOrderByCreatedAtDesc(activityType);
    }

    public List<UserActivity> getUserActivitiesByDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        return userActivityRepository.findByUserIdAndDateRange(userId, startDate, endDate);
    }

    public List<UserActivity> getActivitiesByTypeAndDateRange(String activityType, LocalDateTime startDate, LocalDateTime endDate) {
        return userActivityRepository.findByActivityTypeAndDateRange(activityType, startDate, endDate);
    }

    public long getUserActivityCount(Long userId) {
        return userActivityRepository.countByUserId(userId);
    }

    public long getActivityTypeCount(String activityType) {
        return userActivityRepository.countByActivityType(activityType);
    }

    public List<UserActivity> getAllActivities() {
        return userActivityRepository.findAll();
    }
}
