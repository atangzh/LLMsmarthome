package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class RefrigeratorSimulator extends DeviceSimulator {
    private int fridgeTemp = 5;
    private int freezerTemp = -18;
    private String mode = "normal";  // normal, eco, quick_freeze
    private double energyConsumption = 1.2;
    private boolean doorOpen = false;
    private List<Map<String, Object>> expiringItems = new ArrayList<>();
    private Timer timer;
    
    public RefrigeratorSimulator(String deviceId) {
        super(deviceId, "refrigerator");
        this.status = "on";
        initExpiringItems();
        startSimulation();
    }
    
    private void initExpiringItems() {
        Map<String, Object> item1 = new HashMap<>();
        item1.put("name", "牛奶");
        item1.put("daysLeft", 2);
        expiringItems.add(item1);
        
        Map<String, Object> item2 = new HashMap<>();
        item2.put("name", "鸡蛋");
        item2.put("daysLeft", 5);
        expiringItems.add(item2);
    }
    
    private void startSimulation() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                // 模拟能耗变化
                if ("quick_freeze".equals(mode)) {
                    energyConsumption = 2.0;
                } else if ("eco".equals(mode)) {
                    energyConsumption = 0.8;
                } else {
                    energyConsumption = 1.2;
                }
                
                // 门开启时能耗增加
                if (doorOpen) {
                    energyConsumption += 0.3;
                }
            }
        }, 0, 5000);
    }
    
    public Map<String, Object> setFridgeTemp(int temp) {
        if (temp < 2 || temp > 8) {
            return errorResponse(400, "冷藏室温度范围为2-8℃");
        }
        fridgeTemp = temp;
        return successResponse("冷藏室温度已设置为" + temp + "℃");
    }
    
    public Map<String, Object> setFreezerTemp(int temp) {
        if (temp < -24 || temp > -16) {
            return errorResponse(400, "冷冻室温度范围为-24至-16℃");
        }
        freezerTemp = temp;
        return successResponse("冷冻室温度已设置为" + temp + "℃");
    }
    
    public Map<String, Object> setMode(String newMode) {
        if ("normal".equals(newMode) || "eco".equals(newMode) || "quick_freeze".equals(newMode)) {
            mode = newMode;
            return successResponse("模式已切换为" + newMode);
        }
        return errorResponse(400, "不支持的模式");
    }
    
    public Map<String, Object> simulateDoor(boolean open) {
        doorOpen = open;
        return successResponse("门状态已设置为" + (open ? "打开" : "关闭"));
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("冰箱已开启");
                }
                return errorResponse(400, "冰箱已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("冰箱已关闭");
                }
                return errorResponse(400, "冰箱已经关闭");
            case "toggle":
                toggle();
                return successResponse("冰箱已" + status);
            case "set_fridge_temp":
                int fridgeT = params.get("temp") != null ? 
                    ((Number) params.get("temp")).intValue() : 5;
                return setFridgeTemp(fridgeT);
            case "set_freezer_temp":
                int freezerT = params.get("temp") != null ? 
                    ((Number) params.get("temp")).intValue() : -18;
                return setFreezerTemp(freezerT);
            case "set_mode":
                String newMode = (String) params.get("mode");
                return setMode(newMode);
            case "simulate_door":
                boolean open = (boolean) params.get("open");
                return simulateDoor(open);
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("temp")) {
            int temp = ((Number) params.get("temp")).intValue();
            return setFridgeTemp(temp);
        }
        if (params.containsKey("fridgeTemp")) {
            int temp = ((Number) params.get("fridgeTemp")).intValue();
            return setFridgeTemp(temp);
        }
        if (params.containsKey("freezerTemp")) {
            int temp = ((Number) params.get("freezerTemp")).intValue();
            return setFreezerTemp(temp);
        }
        if (params.containsKey("mode")) {
            String newMode = (String) params.get("mode");
            return setMode(newMode);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("fridgeTemp", fridgeTemp);
        statusMap.put("freezerTemp", freezerTemp);
        statusMap.put("mode", mode);
        statusMap.put("energyConsumption", energyConsumption);
        statusMap.put("doorOpen", doorOpen);
        statusMap.put("expiringItems", expiringItems);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
