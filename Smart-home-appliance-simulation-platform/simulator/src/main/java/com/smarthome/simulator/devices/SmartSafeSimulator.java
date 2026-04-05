package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 智能保险箱仿真器
 * 功能：安全存取记录
 */
@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class SmartSafeSimulator extends DeviceSimulator {
    
    private boolean locked = true;
    private int attemptCount = 0;
    private String lastAccessTime = "";
    
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    public SmartSafeSimulator(String deviceId) {
        super(deviceId, "smart_safe");
        this.status = "on";  // 保险箱始终在线
        log.info("✅ 智能保险箱仿真器已创建: {}", deviceId);
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        log.info("📥 收到命令: {} - {}", cmd, params);
        
        switch (cmd) {
            case "turn_on":
            case "on":
                return errorResponse(400, "保险箱始终在线，无法关闭");
            case "turn_off":
            case "off":
                return errorResponse(400, "保险箱始终在线，无法关闭");
            case "toggle":
                return errorResponse(400, "保险箱始终在线，无法切换");
            case "unlock":
                String password = (String) params.get("password");
                if ("123456".equals(password)) {
                    locked = false;
                    attemptCount = 0;
                    lastAccessTime = dateFormat.format(new Date());
                    log.info("✅ 保险箱已解锁");
                    return successResponse("保险箱已解锁");
                } else {
                    attemptCount++;
                    log.warn("❌ 密码错误，尝试次数: {}", attemptCount);
                    return errorResponse(401, "密码错误，尝试次数: " + attemptCount);
                }
            case "lock":
                locked = true;
                lastAccessTime = dateFormat.format(new Date());
                log.info("🔒 保险箱已锁定");
                return successResponse("保险箱已锁定");
            case "resetAttempts":
                attemptCount = 0;
                return successResponse("错误尝试次数已重置");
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
        statusMap.put("locked", locked);
        statusMap.put("attemptCount", attemptCount);
        statusMap.put("lastAccessTime", lastAccessTime);
        statusMap.put("timestamp", System.currentTimeMillis());
        return statusMap;
    }
}
