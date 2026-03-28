package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 智能洗烘一体机仿真器
 * 功能：多阶段状态机模拟
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class LaundryCenterSimulator extends DeviceSimulator {
    
    private String stage = "Idle";  // Idle/Wash/Rinse/Spin/Dry
    private int remainingTime = 0;  // 分钟
    private int temperature = 30;  // ℃
    private int spinSpeed = 0;  // rpm
    
    public LaundryCenterSimulator(String deviceId) {
        super(deviceId, "laundry_center");
        log.info("✅ 智能洗烘一体机仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("洗烘一体机已开启");
                }
                return errorResponse(400, "洗烘一体机已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    stage = "Idle";
                    remainingTime = 0;
                    spinSpeed = 0;
                    return successResponse("洗烘一体机已关闭");
                }
                return errorResponse(400, "洗烘一体机已经关闭");
            case "toggle":
                toggle();
                if (status.equals("off")) {
                    stage = "Idle";
                    remainingTime = 0;
                    spinSpeed = 0;
                }
                return successResponse("洗烘一体机已" + status);
            case "power":
                boolean newStatus = (boolean) params.get("status");
                status = newStatus ? "on" : "off";
                if (status.equals("off")) {
                    stage = "Idle";
                    remainingTime = 0;
                    spinSpeed = 0;
                }
                return successResponse("洗烘一体机已" + status);
            case "start":
                if (status.equals("on") && stage.equals("Idle")) {
                    stage = "Wash";
                    remainingTime = 90;
                    spinSpeed = 400;
                    return successResponse("洗涤程序已启动");
                }
                return errorResponse(400, "无法启动");
            case "setTemperature":
                temperature = ((Number) params.get("temperature")).intValue();
                return successResponse("温度已设置为" + temperature + "℃");
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("temp")) {
            int temp = ((Number) params.get("temp")).intValue();
            temperature = temp;
            return successResponse("温度已设置为" + temperature + "℃");
        }
        if (params.containsKey("temperature")) {
            int temp = ((Number) params.get("temperature")).intValue();
            temperature = temp;
            return successResponse("温度已设置为" + temperature + "℃");
        }
        if (params.containsKey("mode")) {
            String mode = (String) params.get("mode");
            stage = mode;
            return successResponse("模式已切换为" + mode);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("stage", stage);
        statusMap.put("remainingTime", remainingTime);
        statusMap.put("temperature", temperature);
        statusMap.put("spinSpeed", spinSpeed);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
