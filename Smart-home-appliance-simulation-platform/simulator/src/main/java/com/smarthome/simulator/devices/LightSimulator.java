package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class LightSimulator extends DeviceSimulator {
    private int brightness = 100;
    private String color = "white";
    
    public LightSimulator(String deviceId) {
        super(deviceId, "light");
    }
    
    public Map<String, Object> setBrightness(int newBrightness) {
        if (!"on".equals(status)) {
            return errorResponse(500, "灯光未开启");
        }
        if (newBrightness >= 0 && newBrightness <= 100) {
            brightness = newBrightness;
            Map<String, Object> response = successResponse("亮度调整成功");
            response.put("brightness", brightness);
            return response;
        }
        return errorResponse(400, "亮度超出范围（0-100）");
    }
    
    public Map<String, Object> setColor(String newColor) {
        if (!"on".equals(status)) {
            return errorResponse(500, "灯光未开启");
        }
        String[] validColors = {"white", "warm", "cool", "red", "green", "blue"};
        for (String validColor : validColors) {
            if (validColor.equals(newColor)) {
                color = newColor;
                return successResponse("颜色已切换为" + newColor);
            }
        }
        return errorResponse(400, "不支持的颜色");
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("灯光已开启");
                }
                return errorResponse(400, "灯光已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("灯光已关闭");
                }
                return errorResponse(400, "灯光已经关闭");
            case "toggle":
                toggle();
                return successResponse("灯光已" + status);
            case "set_brightness":
                int newBrightness = params.get("brightness") != null ? 
                    ((Number) params.get("brightness")).intValue() : 100;
                return setBrightness(newBrightness);
            case "set_color":
                String newColor = (String) params.get("color");
                return setColor(newColor);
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
        statusMap.put("color", color);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
