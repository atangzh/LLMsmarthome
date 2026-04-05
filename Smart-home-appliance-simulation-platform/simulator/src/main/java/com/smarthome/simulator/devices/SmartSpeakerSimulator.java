package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class SmartSpeakerSimulator extends DeviceSimulator {
    private boolean isPlaying = false;
    private int volume = 50;
    private String playMode = "sequence";  // sequence, loop, random, single
    private String soundEffect = "standard";
    private Map<String, String> currentTrack = new HashMap<>();
    
    public SmartSpeakerSimulator(String deviceId) {
        super(deviceId, "smart_speaker");
        this.status = "on";
        initCurrentTrack();
    }
    
    private void initCurrentTrack() {
        currentTrack.put("title", "晴天");
        currentTrack.put("artist", "周杰伦");
        currentTrack.put("album", "叶惠美");
    }
    
    public Map<String, Object> togglePlay() {
        isPlaying = !isPlaying;
        return successResponse(isPlaying ? "开始播放" : "已暂停");
    }
    
    public Map<String, Object> previous() {
        return successResponse("切换到上一曲");
    }
    
    public Map<String, Object> next() {
        return successResponse("切换到下一曲");
    }
    
    public Map<String, Object> setVolume(int vol) {
        if (vol < 0 || vol > 100) {
            return errorResponse(400, "音量范围为0-100");
        }
        volume = vol;
        return successResponse("音量已设置为" + vol);
    }
    
    public Map<String, Object> setPlayMode(String mode) {
        if ("sequence".equals(mode) || "loop".equals(mode) || 
            "random".equals(mode) || "single".equals(mode)) {
            playMode = mode;
            return successResponse("播放模式已设置为" + mode);
        }
        return errorResponse(400, "不支持的播放模式");
    }
    
    public Map<String, Object> setSoundEffect(String effect) {
        soundEffect = effect;
        return successResponse("音效已设置为" + effect);
    }
    
    public Map<String, Object> voiceCommand(String command) {
        String response = "";
        switch (command) {
            case "天气":
                response = "今天晴天，温度15-25℃";
                break;
            case "新闻":
                response = "正在为您播报今日新闻...";
                break;
            case "闹钟":
                response = "闹钟已设置为明天早上7点";
                break;
            default:
                response = "收到指令: " + command;
        }
        Map<String, Object> result = successResponse(response);
        result.put("voiceResponse", response);
        return result;
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("智能音箱已开启");
                }
                return errorResponse(400, "智能音箱已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    isPlaying = false;
                    return successResponse("智能音箱已关闭");
                }
                return errorResponse(400, "智能音箱已经关闭");
            case "toggle_play":
                return togglePlay();
            case "previous":
                return previous();
            case "next":
                return next();
            case "set_volume":
                int vol = ((Number) params.get("volume")).intValue();
                return setVolume(vol);
            case "set_play_mode":
                return setPlayMode((String) params.get("mode"));
            case "set_sound_effect":
                return setSoundEffect((String) params.get("effect"));
            case "voice_command":
                return voiceCommand((String) params.get("command"));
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
        if (params.containsKey("playMode")) {
            String mode = (String) params.get("playMode");
            return setPlayMode(mode);
        }
        if (params.containsKey("soundEffect")) {
            String effect = (String) params.get("soundEffect");
            return setSoundEffect(effect);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("isPlaying", isPlaying);
        statusMap.put("volume", volume);
        statusMap.put("playMode", playMode);
        statusMap.put("soundEffect", soundEffect);
        statusMap.put("currentTrack", currentTrack);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
