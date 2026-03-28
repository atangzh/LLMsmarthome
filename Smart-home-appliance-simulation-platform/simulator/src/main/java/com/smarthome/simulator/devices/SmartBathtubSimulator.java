package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 智能浴缸仿真器
 * 功能：水位与温度自动控制
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class SmartBathtubSimulator extends DeviceSimulator {
    
    private int waterLevel = 0;  // %
    private int waterTemp = 25;  // ℃
    private int targetTemp = 40;  // ℃
    private boolean filling = false;
    
    public SmartBathtubSimulator(String deviceId) {
        super(deviceId, "smart_bathtub");
        log.info("✅ 智能浴缸仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("智能浴缸已开启");
                }
                return errorResponse(400, "智能浴缸已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    filling = false;
                    waterLevel = 0;
                    waterTemp = 25;
                    return successResponse("智能浴缸已关闭");
                }
                return errorResponse(400, "智能浴缸已经关闭");
            case "toggle":
                toggle();
                if (status.equals("off")) {
                    filling = false;
                    waterLevel = 0;
                    waterTemp = 25;
                }
                return successResponse("智能浴缸已" + status);
            case "power":
                boolean newStatus = (boolean) params.get("status");
                status = newStatus ? "on" : "off";
                if (status.equals("off")) {
                    filling = false;
                }
                return successResponse("智能浴缸已" + status);
            case "startFilling":
                if (status.equals("on")) {
                    filling = true;
                    waterLevel = 0;
                    waterTemp = 25;
                    return successResponse("开始注水");
                }
                return errorResponse(400, "设备未开启");
            case "stopFilling":
                filling = false;
                return successResponse("停止注水");
            case "drain":
                waterLevel = 0;
                waterTemp = 25;
                filling = false;
                return successResponse("排水完成");
            case "setTargetTemp":
                targetTemp = ((Number) params.get("targetTemp")).intValue();
                targetTemp = Math.max(30, Math.min(45, targetTemp));
                return successResponse("目标温度已设置为" + targetTemp + "℃");
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("temp")) {
            int temp = ((Number) params.get("temp")).intValue();
            targetTemp = Math.max(30, Math.min(45, temp));
            return successResponse("目标温度已设置为" + targetTemp + "℃");
        }
        if (params.containsKey("targetTemp")) {
            int temp = ((Number) params.get("targetTemp")).intValue();
            targetTemp = Math.max(30, Math.min(45, temp));
            return successResponse("目标温度已设置为" + targetTemp + "℃");
        }
        if (params.containsKey("mode")) {
            String mode = (String) params.get("mode");
            return successResponse("模式已切换为" + mode);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        // 模拟注水过程
        if (status.equals("on") && filling && waterLevel < 100) {
            waterLevel = Math.min(waterLevel + 5, 100);
            if (waterTemp < targetTemp) {
                waterTemp = Math.min(waterTemp + 2, targetTemp);
            }
        }
        
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("waterLevel", waterLevel);
        statusMap.put("waterTemp", waterTemp);
        statusMap.put("targetTemp", targetTemp);
        statusMap.put("filling", filling);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
