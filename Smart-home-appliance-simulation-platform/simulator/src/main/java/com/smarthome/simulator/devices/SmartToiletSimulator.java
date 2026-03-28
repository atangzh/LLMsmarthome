package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class SmartToiletSimulator extends DeviceSimulator {
    private int seatTemp = 25;
    private int waterTemp = 30;
    private String waterPressure = "medium";  // low, medium, high
    private boolean autoLid = true;
    private String dryTemp = "medium";  // off, low, medium, high
    private boolean deodorize = true;
    private boolean nightLight = true;
    private int usageCount = 8;
    
    public SmartToiletSimulator(String deviceId) {
        super(deviceId, "smart_toilet");
        this.status = "on";
    }
    
    public Map<String, Object> setSeatTemp(int temp) {
        if (temp < 0 || temp > 40) {
            return errorResponse(400, "座圈温度范围为0-40℃");
        }
        seatTemp = temp;
        return successResponse("座圈温度已设置为" + temp + "℃");
    }
    
    public Map<String, Object> setWaterTemp(int temp) {
        if (temp < 0 || temp > 40) {
            return errorResponse(400, "水温范围为0-40℃");
        }
        waterTemp = temp;
        return successResponse("水温已设置为" + temp + "℃");
    }
    
    public Map<String, Object> setWaterPressure(String pressure) {
        if ("low".equals(pressure) || "medium".equals(pressure) || "high".equals(pressure)) {
            waterPressure = pressure;
            return successResponse("水压已设置为" + pressure);
        }
        return errorResponse(400, "不支持的水压级别");
    }
    
    public Map<String, Object> setAutoLid(boolean enabled) {
        autoLid = enabled;
        return successResponse("自动翻盖已" + (enabled ? "开启" : "关闭"));
    }
    
    public Map<String, Object> setDryTemp(String temp) {
        dryTemp = temp;
        return successResponse("烘干温度已设置");
    }
    
    public Map<String, Object> setDeodorize(boolean enabled) {
        deodorize = enabled;
        return successResponse("除臭功能已" + (enabled ? "开启" : "关闭"));
    }
    
    public Map<String, Object> setNightLight(boolean enabled) {
        nightLight = enabled;
        return successResponse("夜灯已" + (enabled ? "开启" : "关闭"));
    }
    
    public Map<String, Object> flush() {
        usageCount++;
        return successResponse("冲水中");
    }
    
    public Map<String, Object> wash() {
        return successResponse("冲洗中");
    }
    
    public Map<String, Object> dry() {
        return successResponse("烘干中");
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("智能马桶已开启");
                }
                return errorResponse(400, "智能马桶已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("智能马桶已关闭");
                }
                return errorResponse(400, "智能马桶已经关闭");
            case "toggle":
                toggle();
                return successResponse("智能马桶已" + status);
            case "set_seat_temp":
                int sTemp = ((Number) params.get("temp")).intValue();
                return setSeatTemp(sTemp);
            case "set_water_temp":
                int wTemp = ((Number) params.get("temp")).intValue();
                return setWaterTemp(wTemp);
            case "set_water_pressure":
                return setWaterPressure((String) params.get("pressure"));
            case "set_auto_lid":
                return setAutoLid((boolean) params.get("enabled"));
            case "set_dry_temp":
                return setDryTemp((String) params.get("temp"));
            case "set_deodorize":
                return setDeodorize((boolean) params.get("enabled"));
            case "set_night_light":
                return setNightLight((boolean) params.get("enabled"));
            case "flush":
                return flush();
            case "wash":
                return wash();
            case "dry":
                return dry();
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
        statusMap.put("seatTemp", seatTemp);
        statusMap.put("waterTemp", waterTemp);
        statusMap.put("waterPressure", waterPressure);
        statusMap.put("autoLid", autoLid);
        statusMap.put("dryTemp", dryTemp);
        statusMap.put("deodorize", deodorize);
        statusMap.put("nightLight", nightLight);
        statusMap.put("usageCount", usageCount);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
