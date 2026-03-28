package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class HumidifierSimulator extends DeviceSimulator {
    private int currentHumidity = 45;
    private int targetHumidity = 60;
    private String level = "medium"; // low, medium, high
    private int waterLevel = 75; // 水箱水位百分比
    
    public HumidifierSimulator(String deviceId) {
        super(deviceId, "humidifier");
    }
    
    @Override
    public String toggle() {
        String newStatus = super.toggle();
        if ("on".equals(newStatus)) {
            simulateHumidityIncrease();
        }
        return newStatus;
    }
    
    private void simulateHumidityIncrease() {
        new Thread(() -> {
            while ("on".equals(status) && currentHumidity < targetHumidity && waterLevel > 0) {
                try {
                    Thread.sleep(3000);
                    currentHumidity = Math.min(targetHumidity, currentHumidity + 1);
                    waterLevel = Math.max(0, waterLevel - 1);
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
                    simulateHumidityIncrease();
                    return successResponse("加湿器已开启");
                }
                return errorResponse(400, "加湿器已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("加湿器已关闭");
                }
                return errorResponse(400, "加湿器已经关闭");
            case "toggle":
                toggle();
                return successResponse("加湿器已" + status);
            case "set_target_humidity":
                if (!"on".equals(status)) return errorResponse(500, "加湿器未开启");
                targetHumidity = ((Number) params.get("targetHumidity")).intValue();
                return successResponse("目标湿度已设置为" + targetHumidity + "%");
            case "set_level":
                if (!"on".equals(status)) return errorResponse(500, "加湿器未开启");
                level = (String) params.get("level");
                return successResponse("档位已设置为" + level);
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("humidity")) {
            int humidity = ((Number) params.get("humidity")).intValue();
            targetHumidity = humidity;
            return successResponse("目标湿度已设置为" + humidity + "%");
        }
        if (params.containsKey("targetHumidity")) {
            int humidity = ((Number) params.get("targetHumidity")).intValue();
            targetHumidity = humidity;
            return successResponse("目标湿度已设置为" + humidity + "%");
        }
        if (params.containsKey("level")) {
            String newLevel = (String) params.get("level");
            level = newLevel;
            return successResponse("档位已设置为" + newLevel);
        }
        if (params.containsKey("speed")) {
            String newLevel = (String) params.get("speed");
            level = newLevel;
            return successResponse("风速已设置为" + newLevel);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("currentHumidity", currentHumidity);
        statusMap.put("targetHumidity", targetHumidity);
        statusMap.put("level", level);
        statusMap.put("waterLevel", waterLevel);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
