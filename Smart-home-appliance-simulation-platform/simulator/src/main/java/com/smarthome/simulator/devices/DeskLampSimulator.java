package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class DeskLampSimulator extends DeviceSimulator {
    private String mode = "reading"; // reading, computer, night
    private int brightness = 100;
    
    public DeskLampSimulator(String deviceId) {
        super(deviceId, "desk_lamp");
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("台灯已开启");
                }
                return errorResponse(400, "台灯已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("台灯已关闭");
                }
                return errorResponse(400, "台灯已经关闭");
            case "toggle":
                toggle();
                return successResponse("台灯已" + status);
            case "set_mode":
                if (!"on".equals(status)) return errorResponse(500, "台灯未开启");
                mode = (String) params.get("mode");
                switch (mode) {
                    case "reading": brightness = 100; break;
                    case "computer": brightness = 70; break;
                    case "night": brightness = 30; break;
                }
                return successResponse("模式已切换为" + mode);
            case "set_brightness":
                if (!"on".equals(status)) return errorResponse(500, "台灯未开启");
                brightness = ((Number) params.get("brightness")).intValue();
                return successResponse("亮度已调整");
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("brightness")) {
            int bright = ((Number) params.get("brightness")).intValue();
            brightness = bright;
            return successResponse("亮度已调整为" + bright);
        }
        if (params.containsKey("mode")) {
            String newMode = (String) params.get("mode");
            mode = newMode;
            switch (mode) {
                case "reading": brightness = 100; break;
                case "computer": brightness = 70; break;
                case "night": brightness = 30; break;
            }
            return successResponse("模式已切换为" + mode);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("mode", mode);
        statusMap.put("brightness", brightness);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
