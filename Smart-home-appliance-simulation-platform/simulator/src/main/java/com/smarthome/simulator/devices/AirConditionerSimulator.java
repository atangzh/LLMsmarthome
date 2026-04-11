package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class AirConditionerSimulator extends DeviceSimulator {
    private int temp = 25;
    private String mode = "cool";  // cool, heat, fan, dry
    private String fanSpeed = "auto"; // low, medium, high, auto
    private boolean swing = false;
    
    public AirConditionerSimulator(String deviceId) {
        super(deviceId, "air_conditioner");
    }
    
    @Override
    public String toggle() {
        String newStatus = super.toggle();
        if ("off".equals(newStatus)) {
            temp = 25;
        }
        return newStatus;
    }
    
    public Map<String, Object> adjustTemp(int delta) {
        if (!"on".equals(status)) {
            return errorResponse(500, "空调未开启");
        }
        
        int newTemp = temp + delta;
        if (newTemp >= 16 && newTemp <= 30) {
            temp = newTemp;
            Map<String, Object> response = successResponse("温度调整成功");
            response.put("temp", temp);
            return response;
        }
        return errorResponse(400, "温度超出范围（16-30℃）");
    }
    
    public Map<String, Object> setTemp(int newTemp) {
        if (newTemp >= 16 && newTemp <= 30) {
            temp = newTemp;
            Map<String, Object> response = successResponse("温度已设置为" + newTemp + "℃");
            response.put("temp", temp);
            return response;
        }
        return errorResponse(400, "温度超出范围（16-30℃）");
    }
    
    public Map<String, Object> setMode(String newMode) {
        if ("cool".equals(newMode) || "heat".equals(newMode) ||
            "fan".equals(newMode) || "dry".equals(newMode) || "sleep".equals(newMode)) {
            mode = newMode;
            // 睡眠模式自动调整温度和风速
            if ("sleep".equals(newMode)) {
                fanSpeed = "low";
                if (temp < 26) {
                    temp = 26;
                }
            }
            return successResponse("模式已切换为" + newMode);
        }
        return errorResponse(400, "不支持的模式");
    }
    
    public Map<String, Object> setFanSpeed(String newSpeed) {
        if ("low".equals(newSpeed) || "medium".equals(newSpeed) || 
            "high".equals(newSpeed) || "auto".equals(newSpeed)) {
            fanSpeed = newSpeed;
            return successResponse("风速已设置为" + newSpeed);
        }
        return errorResponse(400, "不支持的风速");
    }
    
    public Map<String, Object> setSwing(boolean newSwing) {
        swing = newSwing;
        return successResponse("扫风已" + (swing ? "开启" : "关闭"));
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("空调已开启");
                }
                return errorResponse(400, "空调已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    temp = 25;
                    return successResponse("空调已关闭");
                }
                return errorResponse(400, "空调已经关闭");
            case "toggle":
                toggle();
                return successResponse("空调已" + status);
            case "adjust_temp":
                int delta = params.get("delta") != null ? 
                    ((Number) params.get("delta")).intValue() : 0;
                return adjustTemp(delta);
            case "set_mode":
                String newMode = (String) params.get("mode");
                return setMode(newMode);
            case "set_fan_speed":
                String newSpeed = (String) params.get("fanSpeed");
                return setFanSpeed(newSpeed);
            case "set_swing":
                boolean newSwing = (boolean) params.get("swing");
                return setSwing(newSwing);
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("temp")) {
            int newTemp = ((Number) params.get("temp")).intValue();
            return setTemp(newTemp);
        }
        if (params.containsKey("mode")) {
            String newMode = (String) params.get("mode");
            return setMode(newMode);
        }
        if (params.containsKey("fanSpeed")) {
            String newSpeed = (String) params.get("fanSpeed");
            return setFanSpeed(newSpeed);
        }
        if (params.containsKey("swing")) {
            boolean newSwing = (boolean) params.get("swing");
            return setSwing(newSwing);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("temp", temp);
        statusMap.put("mode", mode);
        statusMap.put("fanSpeed", fanSpeed);
        statusMap.put("swing", swing);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
