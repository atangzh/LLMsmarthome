package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class WaterLeakSensorSimulator extends DeviceSimulator {
    private boolean leakDetected = false;
    private int battery = 90;
    private boolean acknowledged = false;
    private long lastLeakTime = 0;
    
    public WaterLeakSensorSimulator(String deviceId) {
        super(deviceId, "water_leak_sensor");
        this.status = "on";
    }
    
    public Map<String, Object> simulateLeak(boolean detected) {
        leakDetected = detected;
        acknowledged = false;
        if (detected) {
            lastLeakTime = System.currentTimeMillis();
        }
        return successResponse("漏水状态已设置为" + (detected ? "检测到" : "未检测"));
    }
    
    public Map<String, Object> acknowledge() {
        if (!leakDetected) {
            return errorResponse(400, "当前无漏水警报");
        }
        acknowledged = true;
        return successResponse("警报已确认");
    }
    
    public Map<String, Object> reset() {
        leakDetected = false;
        acknowledged = false;
        return successResponse("传感器已重置");
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("水浸传感器已开启");
                }
                return errorResponse(400, "水浸传感器已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    leakDetected = false;
                    acknowledged = false;
                    return successResponse("水浸传感器已关闭");
                }
                return errorResponse(400, "水浸传感器已经关闭");
            case "toggle":
                toggle();
                if (status.equals("off")) {
                    leakDetected = false;
                    acknowledged = false;
                }
                return successResponse("水浸传感器已" + status);
            case "simulate_leak":
                boolean detected = (boolean) params.get("detected");
                return simulateLeak(detected);
            case "acknowledge":
                return acknowledge();
            case "reset":
                return reset();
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
        statusMap.put("leakDetected", leakDetected);
        statusMap.put("battery", battery);
        statusMap.put("acknowledged", acknowledged);
        statusMap.put("lastLeakTime", lastLeakTime);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
