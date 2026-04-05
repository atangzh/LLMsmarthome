package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 智能变色玻璃仿真器
 * 功能：控制玻璃透明度（0-100%）
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class WindowTintSimulator extends DeviceSimulator {
    
    private int opacity = 0;  // 透明度 0-100
    private String mode = "Manual";  // Auto/Manual
    
    public WindowTintSimulator(String deviceId) {
        super(deviceId, "window_tint");
        log.info("✅ 智能变色玻璃仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("变色玻璃已开启");
                }
                return errorResponse(400, "变色玻璃已经开启");
                
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    opacity = 0;
                    return successResponse("变色玻璃已关闭");
                }
                return errorResponse(400, "变色玻璃已经关闭");
                
            case "toggle":
                toggle();
                if (status.equals("off")) {
                    opacity = 0;
                }
                return successResponse("变色玻璃已" + status);
                
            case "power":
                boolean newStatus = (boolean) params.get("status");
                status = newStatus ? "on" : "off";
                if (status.equals("off")) {
                    opacity = 0;
                }
                return successResponse("变色玻璃已" + status);
                
            case "setOpacity":
                if (status.equals("on")) {
                    opacity = ((Number) params.get("opacity")).intValue();
                    opacity = Math.max(0, Math.min(100, opacity));
                    return successResponse("透明度已设置为" + opacity + "%");
                }
                return errorResponse(400, "设备未开启");
                
            case "setMode":
                mode = (String) params.get("mode");
                if (mode.equals("Auto") && status.equals("on")) {
                    opacity = 50;
                }
                return successResponse("模式已切换为" + mode);
                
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
        statusMap.put("opacity", opacity);
        statusMap.put("mode", mode);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
