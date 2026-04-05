package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class CurtainSimulator extends DeviceSimulator {
    private int openPercent = 0; // 0-100
    private String speed = "normal"; // slow, normal, fast
    
    public CurtainSimulator(String deviceId) {
        super(deviceId, "curtain");
        this.status = "on"; // 窗帘默认开启
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
            case "open":
                openPercent = 100;
                return successResponse("窗帘已打开");
            case "turn_off":
            case "off":
            case "close":
                openPercent = 0;
                return successResponse("窗帘已关闭");
            case "set_open_percent":
                openPercent = ((Number) params.get("openPercent")).intValue();
                if (openPercent < 0) openPercent = 0;
                if (openPercent > 100) openPercent = 100;
                return successResponse("窗帘已调整至" + openPercent + "%");
            case "set_speed":
                speed = (String) params.get("speed");
                return successResponse("电机速度已设置为" + speed);
            case "toggle":
                openPercent = (openPercent > 50) ? 0 : 100;
                return successResponse("窗帘已" + (openPercent == 100 ? "打开" : "关闭"));
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("openPercent")) {
            int percent = ((Number) params.get("openPercent")).intValue();
            if (percent < 0) percent = 0;
            if (percent > 100) percent = 100;
            openPercent = percent;
            return successResponse("窗帘已调整至" + openPercent + "%");
        }
        if (params.containsKey("speed")) {
            String newSpeed = (String) params.get("speed");
            speed = newSpeed;
            return successResponse("电机速度已设置为" + newSpeed);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("openPercent", openPercent);
        statusMap.put("speed", speed);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
