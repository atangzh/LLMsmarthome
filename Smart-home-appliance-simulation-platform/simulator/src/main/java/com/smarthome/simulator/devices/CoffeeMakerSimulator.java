package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class CoffeeMakerSimulator extends DeviceSimulator {
    private boolean isWorking = false;
    private String coffeeType = "americano";
    private String strength = "medium";
    private int waterTemp = 90;
    private int cupSize = 120;
    private int waterLevel = 75;
    private int beanLevel = 60;
    private String reserveTime = "";
    
    public CoffeeMakerSimulator(String deviceId) {
        super(deviceId, "coffee_maker");
        this.status = "on";
    }
    
    public Map<String, Object> makeCoffee(String type, String str, int temp, int size) {
        if (waterLevel < 20) {
            return errorResponse(400, "水位不足");
        }
        if (beanLevel < 20) {
            return errorResponse(400, "咖啡豆不足");
        }
        
        isWorking = true;
        coffeeType = type;
        strength = str;
        waterTemp = temp;
        cupSize = size;
        
        // 模拟消耗
        waterLevel = Math.max(0, waterLevel - 10);
        beanLevel = Math.max(0, beanLevel - 5);
        
        // 3秒后完成
        new java.util.Timer().schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                isWorking = false;
            }
        }, 3000);
        
        return successResponse("咖啡制作中");
    }
    
    public Map<String, Object> setCoffeeType(String type) {
        coffeeType = type;
        return successResponse("咖啡类型已设置");
    }
    
    public Map<String, Object> setStrength(String str) {
        strength = str;
        return successResponse("浓度已设置");
    }
    
    public Map<String, Object> setWaterTemp(int temp) {
        if (temp < 85 || temp > 95) {
            return errorResponse(400, "水温范围为85-95℃");
        }
        waterTemp = temp;
        return successResponse("水温已设置为" + temp + "℃");
    }
    
    public Map<String, Object> setCupSize(int size) {
        cupSize = size;
        return successResponse("杯量已设置为" + size + "ml");
    }
    
    public Map<String, Object> setReserve(String time) {
        reserveTime = time;
        return successResponse("预约时间已设置");
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("咖啡机已开启");
                }
                return errorResponse(400, "咖啡机已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    isWorking = false;
                    return successResponse("咖啡机已关闭");
                }
                return errorResponse(400, "咖啡机已经关闭");
            case "make_coffee":
                String type = (String) params.get("type");
                String str = (String) params.get("strength");
                int temp = params.get("waterTemp") != null ? 
                    ((Number) params.get("waterTemp")).intValue() : 90;
                int size = params.get("cupSize") != null ? 
                    ((Number) params.get("cupSize")).intValue() : 120;
                return makeCoffee(type, str, temp, size);
            case "set_coffee_type":
                return setCoffeeType((String) params.get("type"));
            case "set_strength":
                return setStrength((String) params.get("strength"));
            case "set_water_temp":
                int wTemp = ((Number) params.get("temp")).intValue();
                return setWaterTemp(wTemp);
            case "set_cup_size":
                int cSize = ((Number) params.get("size")).intValue();
                return setCupSize(cSize);
            case "set_reserve":
                return setReserve((String) params.get("time"));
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
        statusMap.put("isWorking", isWorking);
        statusMap.put("coffeeType", coffeeType);
        statusMap.put("strength", strength);
        statusMap.put("waterTemp", waterTemp);
        statusMap.put("cupSize", cupSize);
        statusMap.put("waterLevel", waterLevel);
        statusMap.put("beanLevel", beanLevel);
        statusMap.put("reserveTime", reserveTime);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
