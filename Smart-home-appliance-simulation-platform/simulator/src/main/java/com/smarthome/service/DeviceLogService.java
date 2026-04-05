package com.smarthome.service;

import com.smarthome.model.entity.DeviceLog;
import com.smarthome.repository.DeviceLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class DeviceLogService {

    @Autowired
    private DeviceLogRepository deviceLogRepository;

    public DeviceLog logDeviceAction(String deviceId, String deviceName, String action, String parameters, String result, Long userId, String username) {
        DeviceLog log = new DeviceLog();
        log.setDeviceId(deviceId);
        log.setDeviceName(deviceName);
        log.setAction(action);
        log.setParameters(parameters);
        log.setResult(result);
        log.setUserId(userId);
        log.setUsername(username);
        return deviceLogRepository.save(log);
    }

    public DeviceLog logDeviceAction(String deviceId, String deviceName, String action, String parameters, String result, Long userId, String username, String ipAddress, String userAgent) {
        DeviceLog log = new DeviceLog();
        log.setDeviceId(deviceId);
        log.setDeviceName(deviceName);
        log.setAction(action);
        log.setParameters(parameters);
        log.setResult(result);
        log.setUserId(userId);
        log.setUsername(username);
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        return deviceLogRepository.save(log);
    }

    public List<DeviceLog> getDeviceLogs(String deviceId) {
        return deviceLogRepository.findByDeviceIdOrderByCreatedAtDesc(deviceId);
    }

    public List<DeviceLog> getUserLogs(Long userId) {
        return deviceLogRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<DeviceLog> getLogsByAction(String action) {
        return deviceLogRepository.findByActionOrderByCreatedAtDesc(action);
    }

    public List<DeviceLog> getLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return deviceLogRepository.findByDateRange(startDate, endDate);
    }

    public List<DeviceLog> getDeviceLogsByDateRange(String deviceId, LocalDateTime startDate, LocalDateTime endDate) {
        return deviceLogRepository.findByDeviceIdAndDateRange(deviceId, startDate, endDate);
    }

    public long getDeviceActionCount(String deviceId) {
        return deviceLogRepository.countByDeviceId(deviceId);
    }

    public List<DeviceLog> getAllLogs() {
        return deviceLogRepository.findAll();
    }
}
