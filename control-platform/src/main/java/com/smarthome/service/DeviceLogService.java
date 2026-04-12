package com.smarthome.service;

import com.google.gson.Gson;
import com.smarthome.model.entity.DeviceLog;
import com.smarthome.repository.DeviceLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceLogService {

    private final DeviceLogRepository deviceLogRepository;
    private final Gson gson = new Gson();

    public void logDeviceOperation(String deviceId, String deviceName, String action, 
                                  Map<String, Object> parameters, String result, 
                                  Long userId, String username, String ipAddress, String userAgent) {
        try {
            DeviceLog deviceLog = new DeviceLog();
            deviceLog.setDeviceId(deviceId);
            deviceLog.setDeviceName(deviceName);
            deviceLog.setAction(action);
            deviceLog.setParameters(parameters != null ? gson.toJson(parameters) : null);
            deviceLog.setResult(result);
            deviceLog.setUserId(userId);
            deviceLog.setUsername(username);
            deviceLog.setIpAddress(ipAddress);
            deviceLog.setUserAgent(userAgent);
            deviceLog.setCreatedAt(LocalDateTime.now());

            deviceLogRepository.save(deviceLog);
            log.info("设备操作日志已记录 - 设备: {}, 操作: {}, 用户: {}", deviceName, action, username);
        } catch (Exception e) {
            log.error("记录设备操作日志失败", e);
        }
    }

    public void logDeviceOperation(String deviceId, String deviceName, String action, 
                                  Map<String, Object> parameters, String result, Long userId, String username) {
        logDeviceOperation(deviceId, deviceName, action, parameters, result, userId, username, null, null);
    }

    public List<DeviceLog> getDeviceLogs(String deviceId) {
        return deviceLogRepository.findByDeviceIdOrderByCreatedAtDesc(deviceId);
    }

    public List<DeviceLog> getUserDeviceLogs(Long userId) {
        return deviceLogRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<DeviceLog> getLogsByTimeRange(LocalDateTime start, LocalDateTime end) {
        return deviceLogRepository.findByCreatedAtBetween(start, end);
    }

    public List<DeviceLog> getDeviceLogsByTimeRange(String deviceId, LocalDateTime start, LocalDateTime end) {
        return deviceLogRepository.findByDeviceIdAndCreatedAtBetweenOrderByCreatedAtDesc(deviceId, start, end);
    }

    public long getDeviceOperationCount(String deviceId, LocalDateTime since) {
        return deviceLogRepository.findByDeviceIdAndCreatedAtBetweenOrderByCreatedAtDesc(
                deviceId, since, LocalDateTime.now()
        ).size();
    }
}