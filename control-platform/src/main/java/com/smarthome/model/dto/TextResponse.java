package com.smarthome.model.dto;

import lombok.Data;

@Data
public class TextResponse {
    private String response;
    private boolean success;
    private String message;
    private DeviceStatus[] deviceStatuses;
    
    public void setResponse(String response) {
        this.response = response;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public void setDeviceStatuses(DeviceStatus[] deviceStatuses) {
        this.deviceStatuses = deviceStatuses;
    }
}
