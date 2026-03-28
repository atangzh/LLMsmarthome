package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class DoorSensorSimulator extends DeviceSimulator {
    private boolean isOpen = false;
    private int openCount = 0;
    private int battery = 95;
    private boolean alertEnabled = true;
    private long lastOpenTime = 0;
    
    public DoorSensorSimulator(String deviceId) {
        super(deviceId, "door_sensor");
        this.status = "on";
    }
    
    public Map<String, Object> simulateDoorState(boolean open) {
        if (open && !isOpen) {
            openCount++;
            lastOpenTime = System.currentTimeMillis();
        }
        isOpen = open;
        
        Map<String, Object> response = successResponse("门状态已设置为" + (open ? "开启" : "关闭"));
        response.put("isOpen", isOpen);
        response.put("openCount", openCount);
        return response;
    }
    
    public Map<String, Object> toggleAlert() {
        alertEnabled = !alertEnabled;
        return successResponse("警报已" + (alertEnabled ? "开启" : "关闭"));
    }
    
    public Map<String, Object> resetCount() {
        openCount = 0;
        return successResponse("开门次数已重置");
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("门磁传感器已开启");
                }
                return errorResponse(400, "门磁传感器已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("门磁传感器已关闭");
                }
                return errorResponse(400, "门磁传感器已经关闭");
            case "toggle":
                toggle();
                return successResponse("门磁传感器已" + status);
            case "simulate_door":
                boolean open = (boolean) params.get("open");
                return simulateDoorState(open);
            case "toggle_alert":
                return toggleAlert();
            case "reset_count":
                return resetCount();
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("isOpen", isOpen);
        statusMap.put("openCount", openCount);
        statusMap.put("battery", battery);
        statusMap.put("alertEnabled", alertEnabled);
        statusMap.put("lastOpenTime", lastOpenTime);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
