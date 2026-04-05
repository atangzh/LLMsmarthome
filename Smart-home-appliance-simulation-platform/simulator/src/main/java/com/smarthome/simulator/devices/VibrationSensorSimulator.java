package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 智能震动传感器仿真器
 * 功能：贴在贵重物品上
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class VibrationSensorSimulator extends DeviceSimulator {
    
    private int vibrationLevel = 0;  // 0-100
    private boolean alert = false;
    private String sensitivity = "Medium";  // Low/Medium/High
    
    public VibrationSensorSimulator(String deviceId) {
        super(deviceId, "vibration_sensor");
        log.info("✅ 智能震动传感器仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("震动传感器已开启");
                }
                return errorResponse(400, "震动传感器已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    vibrationLevel = 0;
                    alert = false;
                    return successResponse("震动传感器已关闭");
                }
                return errorResponse(400, "震动传感器已经关闭");
            case "toggle":
                toggle();
                if (status.equals("off")) {
                    vibrationLevel = 0;
                    alert = false;
                }
                return successResponse("震动传感器已" + status);
            case "power":
                boolean newStatus = (boolean) params.get("status");
                status = newStatus ? "on" : "off";
                if (status.equals("off")) {
                    vibrationLevel = 0;
                    alert = false;
                }
                return successResponse("震动传感器已" + status);
            case "setSensitivity":
                sensitivity = (String) params.get("sensitivity");
                return successResponse("灵敏度已设置为" + sensitivity);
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
        statusMap.put("vibrationLevel", vibrationLevel);
        statusMap.put("alert", alert);
        statusMap.put("sensitivity", sensitivity);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
