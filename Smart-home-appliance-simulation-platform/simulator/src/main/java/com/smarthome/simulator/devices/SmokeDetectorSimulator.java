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
public class SmokeDetectorSimulator extends DeviceSimulator {
    private boolean alarm = false;
    private int smokeLevel = 0;  // 0-100
    private int battery = 92;
    private boolean testing = false;
    private Random random = new Random();
    private Timer timer;
    
    public SmokeDetectorSimulator(String deviceId) {
        super(deviceId, "smoke_detector");
        this.status = "on";
        startSimulation();
    }
    
    private void startSimulation() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (!testing) {
                    // 模拟烟雾浓度微小波动
                    if (smokeLevel > 0) {
                        smokeLevel = Math.max(0, smokeLevel - random.nextInt(3));
                    }
                    
                    // 检查是否触发报警
                    if (smokeLevel > 50 && !alarm) {
                        alarm = true;
                    } else if (smokeLevel < 30 && alarm) {
                        alarm = false;
                    }
                }
            }
        }, 0, 2000);
    }
    
    public Map<String, Object> testAlarm() {
        testing = true;
        alarm = true;
        smokeLevel = 80;
        
        // 5秒后自动恢复
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                testing = false;
                alarm = false;
                smokeLevel = 0;
            }
        }, 5000);
        
        return successResponse("测试报警已启动，5秒后自动恢复");
    }
    
    public Map<String, Object> simulateSmoke(int level) {
        if (level < 0 || level > 100) {
            return errorResponse(400, "烟雾浓度范围为0-100");
        }
        smokeLevel = level;
        alarm = level > 50;
        return successResponse("烟雾浓度已设置为" + level);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("烟雾探测器已开启");
                }
                return errorResponse(400, "烟雾探测器已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    alarm = false;
                    smokeLevel = 0;
                    return successResponse("烟雾探测器已关闭");
                }
                return errorResponse(400, "烟雾探测器已经关闭");
            case "toggle":
                toggle();
                if (status.equals("off")) {
                    alarm = false;
                    smokeLevel = 0;
                }
                return successResponse("烟雾探测器已" + status);
            case "test_alarm":
                return testAlarm();
            case "simulate_smoke":
                int level = params.get("level") != null ? 
                    ((Number) params.get("level")).intValue() : 0;
                return simulateSmoke(level);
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
        statusMap.put("alarm", alarm);
        statusMap.put("smokeLevel", smokeLevel);
        statusMap.put("battery", battery);
        statusMap.put("testing", testing);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
