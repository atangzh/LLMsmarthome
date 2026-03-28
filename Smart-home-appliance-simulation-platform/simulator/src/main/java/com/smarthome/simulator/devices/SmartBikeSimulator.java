package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 智能健身单车仿真器
 * 功能：运动数据上报
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class SmartBikeSimulator extends DeviceSimulator {
    
    private int rpm = 0;  // 转速（每分钟转数）
    private int resistance = 1;  // 阻力等级 1-32
    private int calories = 0;  // 消耗卡路里
    private double distance = 0.0;  // 骑行距离（km）
    private int duration = 0;  // 运动时长（秒）
    
    public SmartBikeSimulator(String deviceId) {
        super(deviceId, "smart_bike");
        log.info("✅ 智能健身单车仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("健身单车已开启");
                }
                return errorResponse(400, "健身单车已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    rpm = 0;
                    calories = 0;
                    distance = 0.0;
                    duration = 0;
                    return successResponse("健身单车已关闭");
                }
                return errorResponse(400, "健身单车已经关闭");
            case "toggle":
                toggle();
                if (status.equals("off")) {
                    rpm = 0;
                    calories = 0;
                    distance = 0.0;
                    duration = 0;
                }
                return successResponse("健身单车已" + status);
            case "power":
                boolean newStatus = (boolean) params.get("status");
                status = newStatus ? "on" : "off";
                if (status.equals("off")) {
                    rpm = 0;
                    calories = 0;
                    distance = 0.0;
                    duration = 0;
                }
                return successResponse("健身单车已" + status);
            case "setResistance":
                resistance = ((Number) params.get("resistance")).intValue();
                resistance = Math.max(1, Math.min(32, resistance));
                return successResponse("阻力已设置为" + resistance);
            case "reset":
                calories = 0;
                distance = 0.0;
                duration = 0;
                return successResponse("数据已重置");
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    @Override
    public Map<String, Object> getStatus() {
        // 模拟骑行数据
        if (status.equals("on")) {
            rpm = 60 + (int) (Math.random() * 80);
            distance += (rpm * 0.002);
            calories += (rpm * resistance) / 100;
            duration++;
        }
        
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("rpm", rpm);
        statusMap.put("resistance", resistance);
        statusMap.put("calories", calories);
        statusMap.put("distance", Math.round(distance * 100.0) / 100.0);
        statusMap.put("duration", duration);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
