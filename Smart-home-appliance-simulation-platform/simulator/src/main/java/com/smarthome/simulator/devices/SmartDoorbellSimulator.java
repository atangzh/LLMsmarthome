package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * 智能猫眼/门铃仿真器
 * 功能：门口动态实时模拟
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class SmartDoorbellSimulator extends DeviceSimulator {
    
    private boolean visitorDetected = false;
    private int storageStatus = 75;  // %
    private String lastVisitTime = "";
    private boolean recording = false;
    
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    public SmartDoorbellSimulator(String deviceId) {
        super(deviceId, "smart_doorbell");
        log.info("✅ 智能猫眼/门铃仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("智能门铃已开启");
                }
                return errorResponse(400, "智能门铃已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    visitorDetected = false;
                    recording = false;
                    return successResponse("智能门铃已关闭");
                }
                return errorResponse(400, "智能门铃已经关闭");
            case "toggle":
                toggle();
                if (status.equals("off")) {
                    visitorDetected = false;
                    recording = false;
                }
                return successResponse("智能门铃已" + status);
            case "power":
                boolean newStatus = (boolean) params.get("status");
                status = newStatus ? "on" : "off";
                if (status.equals("off")) {
                    visitorDetected = false;
                    recording = false;
                }
                return successResponse("智能门铃已" + status);
            case "clearStorage":
                storageStatus = 100;
                return successResponse("存储空间已清理");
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
        statusMap.put("visitorDetected", visitorDetected);
        statusMap.put("storageStatus", storageStatus);
        statusMap.put("lastVisitTime", lastVisitTime);
        statusMap.put("recording", recording);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
