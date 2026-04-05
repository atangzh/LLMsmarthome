package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class SmartTVSimulator extends DeviceSimulator {
    private String inputSource = "system";
    private int volume = 30;
    private boolean isMuted = false;
    private int currentChannel = 1;
    private String currentApp = "";
    private String pictureMode = "standard";
    private int brightness = 50;
    private int contrast = 50;
    
    public SmartTVSimulator(String deviceId) {
        super(deviceId, "smart_tv");
        this.status = "off";  // 电视默认关闭
    }
    
    public Map<String, Object> setInputSource(String source) {
        inputSource = source;
        return successResponse("输入源已切换为" + source);
    }
    
    public Map<String, Object> setVolume(int vol) {
        if (vol < 0 || vol > 100) {
            return errorResponse(400, "音量范围为0-100");
        }
        volume = vol;
        isMuted = false;
        return successResponse("音量已设置为" + vol);
    }
    
    public Map<String, Object> mute() {
        isMuted = !isMuted;
        return successResponse(isMuted ? "已静音" : "已取消静音");
    }
    
    public Map<String, Object> channelUp() {
        currentChannel++;
        return successResponse("频道已切换至" + currentChannel);
    }
    
    public Map<String, Object> channelDown() {
        currentChannel = Math.max(1, currentChannel - 1);
        return successResponse("频道已切换至" + currentChannel);
    }
    
    public Map<String, Object> launchApp(String app) {
        currentApp = app;
        inputSource = "system";
        return successResponse("正在启动应用: " + app);
    }
    
    public Map<String, Object> setPictureMode(String mode) {
        pictureMode = mode;
        return successResponse("画质模式已设置为" + mode);
    }
    
    public Map<String, Object> setBrightness(int bright) {
        if (bright < 0 || bright > 100) {
            return errorResponse(400, "亮度范围为0-100");
        }
        brightness = bright;
        return successResponse("亮度已设置为" + bright);
    }
    
    public Map<String, Object> setContrast(int cont) {
        if (cont < 0 || cont > 100) {
            return errorResponse(400, "对比度范围为0-100");
        }
        contrast = cont;
        return successResponse("对比度已设置为" + cont);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("电视已开启");
                }
                return errorResponse(400, "电视已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    currentApp = "";
                    return successResponse("电视已关闭");
                }
                return errorResponse(400, "电视已经关闭");
            case "toggle":
                toggle();
                return successResponse("电视已" + status);
            case "set_input_source":
                return setInputSource((String) params.get("source"));
            case "set_volume":
                int vol = ((Number) params.get("volume")).intValue();
                return setVolume(vol);
            case "mute":
                return mute();
            case "channel_up":
                return channelUp();
            case "channel_down":
                return channelDown();
            case "launch_app":
                return launchApp((String) params.get("app"));
            case "set_picture_mode":
                return setPictureMode((String) params.get("mode"));
            case "set_brightness":
                int bright = ((Number) params.get("brightness")).intValue();
                return setBrightness(bright);
            case "set_contrast":
                int cont = ((Number) params.get("contrast")).intValue();
                return setContrast(cont);
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("volume")) {
            int vol = ((Number) params.get("volume")).intValue();
            return setVolume(vol);
        }
        if (params.containsKey("brightness")) {
            int bright = ((Number) params.get("brightness")).intValue();
            return setBrightness(bright);
        }
        if (params.containsKey("contrast")) {
            int cont = ((Number) params.get("contrast")).intValue();
            return setContrast(cont);
        }
        if (params.containsKey("pictureMode")) {
            String mode = (String) params.get("pictureMode");
            return setPictureMode(mode);
        }
        if (params.containsKey("inputSource")) {
            String source = (String) params.get("inputSource");
            return setInputSource(source);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("inputSource", inputSource);
        statusMap.put("volume", volume);
        statusMap.put("isMuted", isMuted);
        statusMap.put("currentChannel", currentChannel);
        statusMap.put("currentApp", currentApp);
        statusMap.put("pictureMode", pictureMode);
        statusMap.put("brightness", brightness);
        statusMap.put("contrast", contrast);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
