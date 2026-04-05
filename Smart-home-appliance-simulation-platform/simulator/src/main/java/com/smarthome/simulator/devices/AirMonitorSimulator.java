package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * 全屋空气质量监测仪仿真器
 * 功能：多维度环境数据中心
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class AirMonitorSimulator extends DeviceSimulator {
    
    private int co2 = 400;  // ppm
    private double hcho = 0.02;  // mg/m³
    private int aqi = 50;  // 空气质量指数
    private double temperature = 22.0;  // ℃
    private int humidity = 50;  // %
    
    public AirMonitorSimulator(String deviceId) {
        super(deviceId, "air_monitor");
        log.info("✅ 全屋空气质量监测仪仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("空气监测仪已开启");
                }
                return errorResponse(400, "空气监测仪已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    return successResponse("空气监测仪已关闭");
                }
                return errorResponse(400, "空气监测仪已经关闭");
            case "toggle":
                toggle();
                return successResponse("空气监测仪已" + status);
            case "power":
                boolean newStatus = (boolean) params.get("status");
                status = newStatus ? "on" : "off";
                return successResponse("空气监测仪已" + status);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    @Override
    public Map<String, Object> getStatus() {
        // 模拟数据变化
        if (status.equals("on")) {
            co2 = 400 + (int) (Math.random() * 600);
            hcho = 0.01 + Math.random() * 0.09;
            aqi = 30 + (int) (Math.random() * 100);
            temperature = 20 + Math.random() * 10;
            humidity = 40 + (int) (Math.random() * 30);
        }
        
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);
        statusMap.put("co2", co2);
        statusMap.put("hcho", Math.round(hcho * 100.0) / 100.0);
        statusMap.put("aqi", aqi);
        statusMap.put("temperature", Math.round(temperature * 10.0) / 10.0);
        statusMap.put("humidity", humidity);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
