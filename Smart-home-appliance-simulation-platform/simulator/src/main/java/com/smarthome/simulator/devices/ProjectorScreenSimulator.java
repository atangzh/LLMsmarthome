package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 智能电动幕布仿真器
 * 功能：影院模式的关键支点
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class ProjectorScreenSimulator extends DeviceSimulator {
    
    private int dropLevel = 0;  // 下降百分比 0-100
    private boolean autoMode = false;
    
    public ProjectorScreenSimulator(String deviceId) {
        super(deviceId, "projector_screen");
        log.info("✅ 智能电动幕布仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("电动幕布已开启");
                }
                return errorResponse(400, "电动幕布已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    dropLevel = 0;
                    return successResponse("电动幕布已关闭");
                }
                return errorResponse(400, "电动幕布已经关闭");
            case "toggle":
                toggle();
                if (status.equals("off")) {
                    dropLevel = 0;
                }
                return successResponse("电动幕布已" + status);
            case "power":
                boolean newStatus = (boolean) params.get("status");
                status = newStatus ? "on" : "off";
                return successResponse("电动幕布已" + status);
            case "setDropLevel":
                if (status.equals("on")) {
                    dropLevel = ((Number) params.get("dropLevel")).intValue();
                    dropLevel = Math.max(0, Math.min(100, dropLevel));
                    return successResponse("幕布位置已设置为" + dropLevel + "%");
                }
                return errorResponse(400, "设备未开启");
            case "drop":
                if (status.equals("on")) {
                    dropLevel = 100;
                    return successResponse("幕布已完全展开");
                }
                return errorResponse(400, "设备未开启");
            case "retract":
                if (status.equals("on")) {
                    dropLevel = 0;
                    return successResponse("幕布已完全收起");
                }
                return errorResponse(400, "设备未开启");
            case "setAutoMode":
                autoMode = (boolean) params.get("autoMode");
                return successResponse("自动模式已" + (autoMode ? "开启" : "关闭"));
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
        statusMap.put("dropLevel", dropLevel);
        statusMap.put("autoMode", autoMode);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
