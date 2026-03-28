package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class SmartMirrorSimulator extends DeviceSimulator {
    private String displayMode = "home";  // home, health, weather, calendar
    private int brightness = 70;
    private boolean voiceAssistant = true;
    private boolean faceWake = true;
    private List<String> displayItems = new ArrayList<>();
    private Map<String, Object> healthData = new HashMap<>();
    private Map<String, Object> weatherData = new HashMap<>();
    
    public SmartMirrorSimulator(String deviceId) {
        super(deviceId, "smart_mirror");
        initDisplayItems();
        initHealthData();
        initWeatherData();
    }
    
    private void initDisplayItems() {
        displayItems.add("time");
        displayItems.add("date");
        displayItems.add("weather");
    }
    
    private void initHealthData() {
        healthData.put("weight", 65.5);
        healthData.put("bmi", 22.3);
        healthData.put("heartRate", 72);
        healthData.put("bodyFat", 18.5);
    }
    
    private void initWeatherData() {
        weatherData.put("temp", 22);
        weatherData.put("description", "晴天");
        weatherData.put("humidity", 55);
        weatherData.put("windSpeed", 2.5);
    }
    
    public Map<String, Object> setDisplayMode(String mode) {
        if ("home".equals(mode) || "health".equals(mode) || 
            "weather".equals(mode) || "calendar".equals(mode)) {
            displayMode = mode;
            return successResponse("界面已切换为" + mode);
        }
        return errorResponse(400, "不支持的显示模式");
    }
    
    public Map<String, Object> setBrightness(int bright) {
        if (bright < 0 || bright > 100) {
            return errorResponse(400, "亮度范围为0-100");
        }
        brightness = bright;
        return successResponse("亮度已设置为" + bright);
    }
    
    public Map<String, Object> setVoiceAssistant(boolean enabled) {
        voiceAssistant = enabled;
        return successResponse("语音助手已" + (enabled ? "开启" : "关闭"));
    }
    
    public Map<String, Object> setFaceWake(boolean enabled) {
        faceWake = enabled;
        return successResponse("人脸识别唤醒已" + (enabled ? "开启" : "关闭"));
    }
    
    public Map<String, Object> setDisplayItems(List<String> items) {
        displayItems = items;
        return successResponse("显示内容已更新");
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("智能魔镜已开启");
                }
                return errorResponse(400, "智能魔镜已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("智能魔镜已关闭");
                }
                return errorResponse(400, "智能魔镜已经关闭");
            case "toggle":
                toggle();
                return successResponse("魔镜显示已" + status);
            case "set_display_mode":
                return setDisplayMode((String) params.get("mode"));
            case "set_brightness":
                int bright = ((Number) params.get("brightness")).intValue();
                return setBrightness(bright);
            case "set_voice_assistant":
                return setVoiceAssistant((boolean) params.get("enabled"));
            case "set_face_wake":
                return setFaceWake((boolean) params.get("enabled"));
            case "set_display_items":
                @SuppressWarnings("unchecked")
                List<String> items = (List<String>) params.get("items");
                return setDisplayItems(items);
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
        statusMap.put("displayMode", displayMode);
        statusMap.put("brightness", brightness);
        statusMap.put("voiceAssistant", voiceAssistant);
        statusMap.put("faceWake", faceWake);
        statusMap.put("displayItems", displayItems);
        statusMap.put("healthData", healthData);
        statusMap.put("weatherData", weatherData);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
