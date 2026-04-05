package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class LightStripSimulator extends DeviceSimulator {
    private String color = "#ffffff";
    private String effect = "static"; // static, breath, flow, blink, rainbow
    private int brightness = 100;
    
    public LightStripSimulator(String deviceId) {
        super(deviceId, "light_strip");
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("灯带已开启");
                }
                return errorResponse(400, "灯带已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("灯带已关闭");
                }
                return errorResponse(400, "灯带已经关闭");
            case "toggle":
                toggle();
                return successResponse("灯带已" + status);
            case "set_color":
                if (!"on".equals(status)) return errorResponse(500, "灯带未开启");
                color = (String) params.get("color");
                return successResponse("颜色已设置");
            case "set_effect":
                if (!"on".equals(status)) return errorResponse(500, "灯带未开启");
                effect = (String) params.get("effect");
                return successResponse("效果已设置为" + effect);
            case "set_brightness":
                if (!"on".equals(status)) return errorResponse(500, "灯带未开启");
                brightness = ((Number) params.get("brightness")).intValue();
                return successResponse("亮度已调整");
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("color")) {
            String newColor = (String) params.get("color");
            color = newColor;
            return successResponse("颜色已设置为" + newColor);
        }
        if (params.containsKey("effect")) {
            String newEffect = (String) params.get("effect");
            effect = newEffect;
            return successResponse("效果已设置为" + newEffect);
        }
        if (params.containsKey("brightness")) {
            int bright = ((Number) params.get("brightness")).intValue();
            brightness = bright;
            return successResponse("亮度已调整为" + bright);
        }
        if (params.containsKey("mode")) {
            String newEffect = (String) params.get("mode");
            effect = newEffect;
            return successResponse("模式已设置为" + newEffect);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("color", color);
        statusMap.put("effect", effect);
        statusMap.put("brightness", brightness);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
