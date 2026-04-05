package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class HeaterSimulator extends DeviceSimulator {
    private int currentTemp = 20;
    private int targetTemp = 25;
    private String level = "medium"; // low, medium, high
    private int timer = 0; // 定时关机（小时）
    
    public HeaterSimulator(String deviceId) {
        super(deviceId, "heater");
    }
    
    @Override
    public String toggle() {
        String newStatus = super.toggle();
        if ("on".equals(newStatus)) {
            simulateHeating();
        }
        return newStatus;
    }
    
    private void simulateHeating() {
        new Thread(() -> {
            while ("on".equals(status) && currentTemp < targetTemp) {
                try {
                    Thread.sleep(2000);
                    currentTemp = Math.min(targetTemp, currentTemp + 1);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }).start();
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    simulateHeating();
                    return successResponse("电暖器已开启");
                }
                return errorResponse(400, "电暖器已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("电暖器已关闭");
                }
                return errorResponse(400, "电暖器已经关闭");
            case "toggle":
                toggle();
                return successResponse("电暖器已" + status);
            case "set_target_temp":
                if (!"on".equals(status)) return errorResponse(500, "电暖器未开启");
                targetTemp = ((Number) params.get("targetTemp")).intValue();
                if (targetTemp >= 15 && targetTemp <= 35) {
                    return successResponse("目标温度已设置为" + targetTemp + "℃");
                }
                return errorResponse(400, "温度超出范围（15-35℃）");
            case "set_level":
                if (!"on".equals(status)) return errorResponse(500, "电暖器未开启");
                level = (String) params.get("level");
                return successResponse("档位已设置为" + level);
            case "set_timer":
                timer = ((Number) params.get("timer")).intValue();
                if (timer == 0) {
                    return successResponse("定时已取消");
                }
                return successResponse("将在" + timer + "小时后关机");
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("temp")) {
            int temp = ((Number) params.get("temp")).intValue();
            if (temp >= 15 && temp <= 35) {
                targetTemp = temp;
                return successResponse("目标温度已设置为" + temp + "℃");
            }
            return errorResponse(400, "温度超出范围（15-35℃）");
        }
        if (params.containsKey("targetTemp")) {
            int temp = ((Number) params.get("targetTemp")).intValue();
            if (temp >= 15 && temp <= 35) {
                targetTemp = temp;
                return successResponse("目标温度已设置为" + temp + "℃");
            }
            return errorResponse(400, "温度超出范围（15-35℃）");
        }
        if (params.containsKey("level")) {
            String newLevel = (String) params.get("level");
            level = newLevel;
            return successResponse("档位已设置为" + newLevel);
        }
        if (params.containsKey("power")) {
            String newLevel = (String) params.get("power");
            level = newLevel;
            return successResponse("功率已设置为" + newLevel);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("currentTemp", currentTemp);
        statusMap.put("targetTemp", targetTemp);
        statusMap.put("level", level);
        statusMap.put("timer", timer);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
