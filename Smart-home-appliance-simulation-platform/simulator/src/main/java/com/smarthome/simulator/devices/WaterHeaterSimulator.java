package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

@Data
@EqualsAndHashCode(callSuper = true)
public class WaterHeaterSimulator extends DeviceSimulator {
    private int currentTemp = 45;
    private int targetTemp = 50;
    private String mode = "storage";  // instant, storage, eco
    private int availablePeople = 3;
    private String reserveTime = "";
    private Timer timer;
    
    public WaterHeaterSimulator(String deviceId) {
        super(deviceId, "water_heater");
        this.status = "off";  // 热水器默认关闭
        startHeating();
    }
    
    private void startHeating() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if ("on".equals(status)) {
                    // 加热逻辑
                    if (currentTemp < targetTemp) {
                        currentTemp = Math.min(targetTemp, currentTemp + 1);
                    } else if (currentTemp > targetTemp) {
                        currentTemp = Math.max(targetTemp, currentTemp - 1);
                    }
                    
                    // 计算可洗浴人数（假设每人需要15L，40℃以上）
                    if (currentTemp >= 40) {
                        availablePeople = (currentTemp - 30) / 5;
                    } else {
                        availablePeople = 0;
                    }
                }
            }
        }, 0, 2000);
    }
    
    public Map<String, Object> setTargetTemp(int temp) {
        if (temp < 30 || temp > 75) {
            return errorResponse(400, "温度范围为30-75℃");
        }
        targetTemp = temp;
        return successResponse("目标温度已设置为" + temp + "℃");
    }
    
    public Map<String, Object> setMode(String newMode) {
        if ("instant".equals(newMode) || "storage".equals(newMode) || "eco".equals(newMode)) {
            mode = newMode;
            return successResponse("模式已切换为" + newMode);
        }
        return errorResponse(400, "不支持的模式");
    }
    
    public Map<String, Object> setReserve(String time) {
        reserveTime = time;
        return successResponse("预约时间已设置为" + time);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("热水器已开启");
                }
                return errorResponse(400, "热水器已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("热水器已关闭");
                }
                return errorResponse(400, "热水器已经关闭");
            case "toggle":
                toggle();
                return successResponse("热水器已" + status);
            case "set_target_temp":
                int temp = params.get("temp") != null ? 
                    ((Number) params.get("temp")).intValue() : 50;
                return setTargetTemp(temp);
            case "set_mode":
                String newMode = (String) params.get("mode");
                return setMode(newMode);
            case "set_reserve":
                String time = (String) params.get("time");
                return setReserve(time);
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("temp")) {
            int temp = ((Number) params.get("temp")).intValue();
            return setTargetTemp(temp);
        }
        if (params.containsKey("targetTemp")) {
            int temp = ((Number) params.get("targetTemp")).intValue();
            return setTargetTemp(temp);
        }
        if (params.containsKey("mode")) {
            String newMode = (String) params.get("mode");
            return setMode(newMode);
        }
        if (params.containsKey("reserveTime")) {
            String time = (String) params.get("reserveTime");
            return setReserve(time);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("currentTemp", currentTemp);
        statusMap.put("targetTemp", targetTemp);
        statusMap.put("mode", mode);
        statusMap.put("availablePeople", availablePeople);
        statusMap.put("reserveTime", reserveTime);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
