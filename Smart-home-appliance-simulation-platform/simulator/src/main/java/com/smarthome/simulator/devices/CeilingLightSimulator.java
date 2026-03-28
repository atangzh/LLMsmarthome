package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class CeilingLightSimulator extends DeviceSimulator {
    private int brightness = 100;
    private String colorTemp = "neutral"; // cold, neutral, warm
    
    public CeilingLightSimulator(String deviceId) {
        super(deviceId, "ceiling_light");
    }
    
    public Map<String, Object> setBrightness(int newBrightness) {
        if (!"on".equals(status)) {
            return errorResponse(500, "灯光未开启");
        }
        if (newBrightness >= 0 && newBrightness <= 100) {
            brightness = newBrightness;
            Map<String, Object> response = successResponse("亮度已调整");
            response.put("brightness", brightness);
            return response;
        }
        return errorResponse(400, "亮度超出范围（0-100）");
    }
    
    public Map<String, Object> setColorTemp(String newColorTemp) {
        if (!"on".equals(status)) {
            return errorResponse(500, "灯光未开启");
        }
        if ("cold".equals(newColorTemp) || "neutral".equals(newColorTemp) || "warm".equals(newColorTemp)) {
            colorTemp = newColorTemp;
            return successResponse("色温已调整为" + newColorTemp);
        }
        return errorResponse(400, "不支持的色温");
    }
    
    public Map<String, Object> setScene(Map<String, Object> sceneConfig) {
        if (!"on".equals(status)) {
            return errorResponse(500, "灯光未开启");
        }
        if (sceneConfig.containsKey("brightness")) {
            brightness = ((Number) sceneConfig.get("brightness")).intValue();
        }
        if (sceneConfig.containsKey("colorTemp")) {
            colorTemp = (String) sceneConfig.get("colorTemp");
        }
        return successResponse("场景已应用");
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
                status = "on";
                return successResponse("顶灯已开启");
            case "turn_off":
                status = "off";
                return successResponse("顶灯已关闭");
            case "toggle":
                toggle();
                return successResponse("顶灯已" + status);
            case "set_brightness":
                int newBrightness = params != null && params.get("brightness") != null ? 
                    ((Number) params.get("brightness")).intValue() : 100;
                return setBrightness(newBrightness);
            case "set_color_temp":
                String newColorTemp = params != null ? (String) params.get("colorTemp") : null;
                return setColorTemp(newColorTemp);
            case "set_scene":
                return setScene(params);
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
        statusMap.put("brightness", brightness);
        statusMap.put("colorTemp", colorTemp);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
