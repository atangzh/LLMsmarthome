package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 智能屏幕氛围灯带仿真器
 * 功能：同步电视画面颜色
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class AmbilightSimulator extends DeviceSimulator {
    
    private String syncMode = "Manual";  // TV/Music/Manual
    private String mainColor = "#FF6B6B";  // HEX颜色
    private int brightness = 80;
    
    public AmbilightSimulator(String deviceId) {
        super(deviceId, "ambilight");
        log.info("✅ 智能屏幕氛围灯带仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("氛围灯带已开启");
                }
                return errorResponse(400, "氛围灯带已经开启");
                
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("氛围灯带已关闭");
                }
                return errorResponse(400, "氛围灯带已经关闭");
                
            case "toggle":
                toggle();
                return successResponse("氛围灯带已" + status);
                
            case "power":
                boolean newStatus = (boolean) params.get("status");
                status = newStatus ? "on" : "off";
                return successResponse("氛围灯带已" + status);
                
            case "setBrightness":
                brightness = ((Number) params.get("brightness")).intValue();
                brightness = Math.max(0, Math.min(100, brightness));
                return successResponse("亮度已设置为" + brightness + "%");
                
            case "setColor":
                mainColor = (String) params.get("color");
                syncMode = "Manual";
                return successResponse("颜色已设置");
                
            case "setSyncMode":
                syncMode = (String) params.get("syncMode");
                return successResponse("同步模式已设置为" + syncMode);
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("brightness")) {
            int bright = ((Number) params.get("brightness")).intValue();
            brightness = Math.max(0, Math.min(100, bright));
            return successResponse("亮度已设置为" + brightness + "%");
        }
        if (params.containsKey("color")) {
            String newColor = (String) params.get("color");
            mainColor = newColor;
            syncMode = "Manual";
            return successResponse("颜色已设置为" + newColor);
        }
        if (params.containsKey("syncMode")) {
            String newMode = (String) params.get("syncMode");
            syncMode = newMode;
            return successResponse("同步模式已设置为" + newMode);
        }
        if (params.containsKey("mode")) {
            String newMode = (String) params.get("mode");
            syncMode = newMode;
            return successResponse("模式已设置为" + newMode);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("syncMode", syncMode);
        statusMap.put("mainColor", mainColor);
        statusMap.put("brightness", brightness);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
