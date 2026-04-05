package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 智能床头呼吸灯仿真器
 * 功能：支持睡眠辅助呼吸律动
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class SleepAidLampSimulator extends DeviceSimulator {
    
    private String rhythm = "Normal";  // Slow/Normal/Fast
    private int timer = 0;  // 定时关闭（分钟）
    private int brightness = 50;  // 亮度 0-100
    
    public SleepAidLampSimulator(String deviceId) {
        super(deviceId, "sleep_aid_lamp");
        log.info("✅ 智能床头呼吸灯仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("呼吸灯已开启");
                }
                return errorResponse(400, "呼吸灯已经开启");
                
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("呼吸灯已关闭");
                }
                return errorResponse(400, "呼吸灯已经关闭");
                
            case "toggle":
                toggle();
                return successResponse("呼吸灯已" + status);
                
            case "power":
                boolean newStatus = (boolean) params.get("status");
                status = newStatus ? "on" : "off";
                return successResponse("呼吸灯已" + status);
                
            case "setBrightness":
                if (status.equals("on")) {
                    brightness = ((Number) params.get("brightness")).intValue();
                    brightness = Math.max(0, Math.min(100, brightness));
                    return successResponse("亮度已设置为" + brightness + "%");
                }
                return errorResponse(400, "设备未开启");
                
            case "setRhythm":
                rhythm = (String) params.get("rhythm");
                return successResponse("呼吸节奏已设置为" + rhythm);
                
            case "setTimer":
                timer = ((Number) params.get("timer")).intValue();
                return successResponse("定时器已设置为" + timer + "分钟");
                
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
        statusMap.put("rhythm", rhythm);
        statusMap.put("timer", timer);
        statusMap.put("brightness", brightness);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
