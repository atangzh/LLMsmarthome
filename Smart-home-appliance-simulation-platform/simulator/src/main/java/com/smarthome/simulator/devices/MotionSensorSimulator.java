package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

@Data
@EqualsAndHashCode(callSuper = true)
public class MotionSensorSimulator extends DeviceSimulator {
    private boolean motionDetected = false;
    private int stayTime = 0;  // 停留时间（秒）
    private int brightness = 50;  // 环境亮度 0-100
    private String sensitivity = "medium";  // low, medium, high
    private int battery = 88;
    private Random random = new Random();
    private Timer timer;
    
    public MotionSensorSimulator(String deviceId) {
        super(deviceId, "motion_sensor");
        this.status = "on";
        startSimulation();
    }
    
    private void startSimulation() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                // 模拟环境亮度变化
                brightness = Math.max(0, Math.min(100, brightness + random.nextInt(11) - 5));
                
                // 模拟人体移动检测（随机）
                if (random.nextInt(100) < 5) {  // 5%概率检测到移动
                    motionDetected = true;
                    stayTime = 0;
                } else if (motionDetected) {
                    stayTime++;
                    if (stayTime > 30) {  // 30秒后认为无人
                        motionDetected = false;
                        stayTime = 0;
                    }
                }
            }
        }, 0, 1000);
    }
    
    public Map<String, Object> setSensitivity(String newSensitivity) {
        if ("low".equals(newSensitivity) || "medium".equals(newSensitivity) || 
            "high".equals(newSensitivity)) {
            sensitivity = newSensitivity;
            return successResponse("灵敏度已设置为" + newSensitivity);
        }
        return errorResponse(400, "不支持的灵敏度级别");
    }
    
    public Map<String, Object> simulateMotion(boolean detected) {
        motionDetected = detected;
        stayTime = detected ? 0 : stayTime;
        return successResponse("移动状态已设置为" + (detected ? "检测到" : "未检测"));
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("人体感应器已开启");
                }
                return errorResponse(400, "人体感应器已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    motionDetected = false;
                    stayTime = 0;
                    return successResponse("人体感应器已关闭");
                }
                return errorResponse(400, "人体感应器已经关闭");
            case "toggle":
                toggle();
                if (status.equals("off")) {
                    motionDetected = false;
                    stayTime = 0;
                }
                return successResponse("人体感应器已" + status);
            case "set_sensitivity":
                String newSensitivity = (String) params.get("sensitivity");
                return setSensitivity(newSensitivity);
            case "simulate_motion":
                boolean detected = (boolean) params.get("detected");
                return simulateMotion(detected);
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
        statusMap.put("motionDetected", motionDetected);
        statusMap.put("stayTime", stayTime);
        statusMap.put("brightness", brightness);
        statusMap.put("sensitivity", sensitivity);
        statusMap.put("battery", battery);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
