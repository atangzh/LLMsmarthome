package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Data
@EqualsAndHashCode(callSuper = true)
public class AirPurifierSimulator extends DeviceSimulator {
    private int pm25 = 35;
    private String level = "auto"; // sleep, low, medium, high, auto
    private int filterLife = 85; // 滤芯寿命百分比
    private Random random = new Random();
    
    public AirPurifierSimulator(String deviceId) {
        super(deviceId, "air_purifier");
        this.status = "off";  // 净化器默认关闭
    }
    
    @Override
    public String toggle() {
        String newStatus = super.toggle();
        if ("on".equals(newStatus)) {
            // 开启时模拟PM2.5下降
            simulatePM25Decrease();
        }
        return newStatus;
    }
    
    private void simulatePM25Decrease() {
        // 模拟PM2.5逐渐下降
        new Thread(() -> {
            while ("on".equals(status) && pm25 > 10) {
                try {
                    Thread.sleep(5000);
                    pm25 = Math.max(10, pm25 - random.nextInt(5));
                    filterLife = Math.max(0, filterLife - 1);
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
                    simulatePM25Decrease();
                    return successResponse("净化器已开启");
                }
                return errorResponse(400, "净化器已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("净化器已关闭");
                }
                return errorResponse(400, "净化器已经关闭");
            case "toggle":
                toggle();
                return successResponse("净化器已" + status);
            case "set_level":
                if (!"on".equals(status)) return errorResponse(500, "净化器未开启");
                level = (String) params.get("level");
                return successResponse("档位已设置为" + level);
            case "reset_filter":
                filterLife = 100;
                return successResponse("滤芯已更换");
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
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
        if (params.containsKey("mode")) {
            String newLevel = (String) params.get("mode");
            level = newLevel;
            return successResponse("模式已设置为" + newLevel);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("pm25", pm25);
        statusMap.put("level", level);
        statusMap.put("filterLife", filterLife);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
