package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 智能蒸烤箱仿真器
 * 功能：内腔实时状态
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class SmartOvenSimulator extends DeviceSimulator {
    
    private int innerTemp = 25;  // ℃
    private int targetTemp = 180;  // ℃
    private String recipeName = "";
    private boolean isHeating = false;
    private String mode = "Bake";  // Steam/Bake/Grill
    
    public SmartOvenSimulator(String deviceId) {
        super(deviceId, "smart_oven");
        log.info("✅ 智能蒸烤箱仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("蒸烤箱已开启");
                }
                return errorResponse(400, "蒸烤箱已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    isHeating = false;
                    recipeName = "";
                    return successResponse("蒸烤箱已关闭");
                }
                return errorResponse(400, "蒸烤箱已经关闭");
            case "toggle":
                toggle();
                if (status.equals("off")) {
                    isHeating = false;
                    recipeName = "";
                }
                return successResponse("蒸烤箱已" + status);
            case "power":
                boolean newStatus = (boolean) params.get("status");
                status = newStatus ? "on" : "off";
                if (status.equals("off")) {
                    isHeating = false;
                    recipeName = "";
                }
                return successResponse("蒸烤箱已" + status);
            case "setTargetTemp":
                targetTemp = ((Number) params.get("targetTemp")).intValue();
                targetTemp = Math.max(50, Math.min(250, targetTemp));
                return successResponse("目标温度已设置为" + targetTemp + "℃");
            case "setMode":
                mode = (String) params.get("mode");
                return successResponse("模式已切换为" + mode);
            case "startHeating":
                if (status.equals("on")) {
                    isHeating = true;
                    recipeName = (String) params.getOrDefault("recipeName", "自定义");
                    return successResponse("开始加热");
                }
                return errorResponse(400, "设备未开启");
            case "stopHeating":
                isHeating = false;
                return successResponse("停止加热");
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("temp")) {
            int temp = ((Number) params.get("temp")).intValue();
            targetTemp = Math.max(50, Math.min(250, temp));
            return successResponse("目标温度已设置为" + targetTemp + "℃");
        }
        if (params.containsKey("targetTemp")) {
            int temp = ((Number) params.get("targetTemp")).intValue();
            targetTemp = Math.max(50, Math.min(250, temp));
            return successResponse("目标温度已设置为" + targetTemp + "℃");
        }
        if (params.containsKey("mode")) {
            String newMode = (String) params.get("mode");
            mode = newMode;
            return successResponse("模式已切换为" + mode);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        // 模拟加热过程
        if (status.equals("on") && isHeating) {
            if (innerTemp < targetTemp) {
                innerTemp = Math.min(innerTemp + 5, targetTemp);
            }
        } else if (innerTemp > 25) {
            innerTemp = Math.max(innerTemp - 3, 25);
        }
        
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("innerTemp", innerTemp);
        statusMap.put("targetTemp", targetTemp);
        statusMap.put("recipeName", recipeName);
        statusMap.put("isHeating", isHeating);
        statusMap.put("mode", mode);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
