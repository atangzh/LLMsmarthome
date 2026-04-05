package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 智能开窗器仿真器
 * 功能：模拟窗户的物理开启角度
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class WindowActuatorSimulator extends DeviceSimulator {
    
    private int angle = 0;  // 开启角度 0-90
    private boolean rainSensor = false;
    private int windSpeed = 0;  // km/h
    
    public WindowActuatorSimulator(String deviceId) {
        super(deviceId, "window_actuator");
        log.info("✅ 智能开窗器仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("开窗器已开启");
                }
                return errorResponse(400, "开窗器已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    angle = 0;
                    return successResponse("开窗器已关闭");
                }
                return errorResponse(400, "开窗器已经关闭");
            case "toggle":
                toggle();
                if (status.equals("off")) {
                    angle = 0;
                }
                return successResponse("开窗器已" + status);
            case "power":
                boolean newStatus = (boolean) params.get("status");
                status = newStatus ? "on" : "off";
                return successResponse("开窗器已" + status);
            case "setAngle":
                if (status.equals("on") && !rainSensor) {
                    angle = ((Number) params.get("angle")).intValue();
                    angle = Math.max(0, Math.min(90, angle));
                    return successResponse("窗户角度已设置为" + angle + "°");
                } else if (rainSensor) {
                    return errorResponse(400, "检测到下雨，无法开窗");
                }
                return errorResponse(400, "设备未开启");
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
        statusMap.put("angle", angle);
        statusMap.put("rainSensor", rainSensor);
        statusMap.put("windSpeed", windSpeed);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
