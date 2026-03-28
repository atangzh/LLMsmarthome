package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class CameraSimulator extends DeviceSimulator {
    private int panAngle = 0;    // 水平角度 -180 到 180
    private int tiltAngle = 0;   // 垂直角度 -90 到 90
    private boolean privacyMode = false;
    private boolean motionDetection = true;
    private boolean recording = false;
    private String recordMode = "event";  // continuous, event, off
    
    public CameraSimulator(String deviceId) {
        super(deviceId, "camera");
        this.status = "on";
    }
    
    public Map<String, Object> setPTZ(Integer pan, Integer tilt) {
        if (privacyMode) {
            return errorResponse(403, "隐私模式下无法控制云台");
        }
        
        if (pan != null) {
            panAngle = Math.max(-180, Math.min(180, pan));
        }
        if (tilt != null) {
            tiltAngle = Math.max(-90, Math.min(90, tilt));
        }
        
        Map<String, Object> response = successResponse("云台已调整");
        response.put("panAngle", panAngle);
        response.put("tiltAngle", tiltAngle);
        return response;
    }
    
    public Map<String, Object> togglePrivacy() {
        privacyMode = !privacyMode;
        if (privacyMode) {
            recording = false;
        }
        return successResponse("隐私模式已" + (privacyMode ? "开启" : "关闭"));
    }
    
    public Map<String, Object> toggleMotionDetection() {
        motionDetection = !motionDetection;
        return successResponse("移动侦测已" + (motionDetection ? "开启" : "关闭"));
    }
    
    public Map<String, Object> setRecordMode(String mode) {
        if ("continuous".equals(mode) || "event".equals(mode) || "off".equals(mode)) {
            recordMode = mode;
            recording = !"off".equals(mode);
            return successResponse("录制模式已设置为" + mode);
        }
        return errorResponse(400, "不支持的录制模式");
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "set_ptz":
                Integer pan = params.get("pan") != null ? 
                    ((Number) params.get("pan")).intValue() : null;
                Integer tilt = params.get("tilt") != null ? 
                    ((Number) params.get("tilt")).intValue() : null;
                return setPTZ(pan, tilt);
            case "toggle_privacy":
                return togglePrivacy();
            case "toggle_motion_detection":
                return toggleMotionDetection();
            case "set_record_mode":
                String mode = (String) params.get("mode");
                return setRecordMode(mode);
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
        statusMap.put("panAngle", panAngle);
        statusMap.put("tiltAngle", tiltAngle);
        statusMap.put("privacyMode", privacyMode);
        statusMap.put("motionDetection", motionDetection);
        statusMap.put("recording", recording);
        statusMap.put("recordMode", recordMode);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
