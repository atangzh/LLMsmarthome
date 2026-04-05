package com.smarthome.simulator.core;

import com.google.gson.Gson;
import lombok.Data;
import java.util.HashMap;
import java.util.Map;

@Data
public abstract class DeviceSimulator {
    protected String deviceId;
    protected String deviceType;
    protected String status = "off";
    protected Gson gson = new Gson();
    
    public DeviceSimulator(String deviceId, String deviceType) {
        this.deviceId = deviceId;
        this.deviceType = deviceType;
    }
    
    /**
     * 处理设备指令
     */
    public abstract Map<String, Object> handleCommand(String cmd, Map<String, Object> params);
    
    /**
     * 获取设备状态
     */
    public abstract Map<String, Object> getStatus();
    
    /**
     * 开关切换
     */
    public String toggle() {
        status = "on".equals(status) ? "off" : "on";
        return status;
    }
    
    /**
     * 创建成功响应
     */
    protected Map<String, Object> successResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", message);
        return response;
    }
    
    /**
     * 创建错误响应
     */
    protected Map<String, Object> errorResponse(int code, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", code);
        response.put("msg", message);
        return response;
    }
}
