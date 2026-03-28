package com.smarthome.model.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class DeviceStatus {
    private String deviceId;
    private String deviceName;
    private String status;
    private Boolean isRunning;
    private Map<String, Object> properties;
    private LocalDateTime lastUpdated;
}
