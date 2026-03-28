package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 智能电毛巾架仿真器
 * 功能：浴室环境优化
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class TowelHeaterSimulator extends DeviceSimulator {
    
    private boolean dryMode = false;
    private int targetTemp = 50;  // ℃
    private int currentTemp = 25;  // ℃
    
    public TowelHeaterSimulator(String deviceId) {
        super(deviceId, "towel_heater");
        log.info("✅ 智能电毛巾架仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("电毛巾架已开启");
                }
                return errorResponse(400, "电毛巾架已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    dryMode = false;
                    return successResponse("电毛巾架已关闭");
                }
                return errorResponse(400, "电毛巾架已经关闭");
            case "toggle":
                toggle();
                return successResponse("电毛巾架已" + status);
            case "setDryMode":
                dryMode = (boolean) params.get("dryMode");
                if (dryMode) {
                    targetTemp = 60;
                }
                return successResponse("烘干模式已" + (dryMode ? "开启" : "关闭"));
            case "setTargetTemp":
                targetTemp = ((Number) params.get("targetTemp")).intValue();
                targetTemp = Math.max(30, Math.min(70, targetTemp));
                return successResponse("目标温度已设置为" + targetTemp + "℃");
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    @Override
    public Map<String, Object> getStatus() {
        // 模拟加热过程
        if (status.equals("on")) {
            if (currentTemp < targetTemp) {
                currentTemp = Math.min(currentTemp + 2, targetTemp);
            } else if (currentTemp > targetTemp) {
                currentTemp = Math.max(currentTemp - 1, targetTemp);
            }
        } else {
            if (currentTemp > 25) {
                currentTemp = Math.max(currentTemp - 1, 25);
            }
        }
        
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("dryMode", dryMode);
        statusMap.put("targetTemp", targetTemp);
        statusMap.put("currentTemp", currentTemp);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
