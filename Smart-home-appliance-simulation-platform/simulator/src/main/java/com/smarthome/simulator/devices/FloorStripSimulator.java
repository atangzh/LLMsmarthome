package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 智能感应踢脚灯仿真器
 * 功能：基于人体感应的局部照明
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class FloorStripSimulator extends DeviceSimulator {
    
    private boolean motionDetected = false;
    private int timeout = 30;  // 自动关闭延时（秒）
    private int brightness = 80;
    private String color = "#FFD700";  // 默认金色
    
    public FloorStripSimulator(String deviceId) {
        super(deviceId, "floor_strip");
        log.info("✅ 智能感应踢脚灯仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("踢脚灯已开启");
                }
                return errorResponse(400, "踢脚灯已经开启");
                
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    motionDetected = false;
                    return successResponse("踢脚灯已关闭");
                }
                return errorResponse(400, "踢脚灯已经关闭");
                
            case "toggle":
                toggle();
                if (status.equals("off")) {
                    motionDetected = false;
                }
                return successResponse("踢脚灯已" + status);
                
            case "power":
                boolean newStatus = (boolean) params.get("status");
                status = newStatus ? "on" : "off";
                if (status.equals("off")) {
                    motionDetected = false;
                }
                return successResponse("踢脚灯已" + status);
                
            case "setBrightness":
                brightness = ((Number) params.get("brightness")).intValue();
                brightness = Math.max(0, Math.min(100, brightness));
                return successResponse("亮度已设置为" + brightness + "%");
                
            case "setColor":
                color = (String) params.get("color");
                return successResponse("颜色已设置");
                
            case "setTimeout":
                timeout = ((Number) params.get("timeout")).intValue();
                return successResponse("延时已设置为" + timeout + "秒");
                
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
        statusMap.put("motionDetected", motionDetected);
        statusMap.put("timeout", timeout);
        statusMap.put("brightness", brightness);
        statusMap.put("color", color);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
