package com.smarthome.simulator.devices;

import com.smarthome.simulator.core.DeviceSimulator;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.text.SimpleDateFormat;
import java.util.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class SmartLockSimulator extends DeviceSimulator {
    private boolean locked = true;
    private int battery = 85;
    private List<String> tempPasswords = new ArrayList<>();
    private List<Map<String, String>> unlockLogs = new ArrayList<>();
    
    public SmartLockSimulator(String deviceId) {
        super(deviceId, "smart_lock");
        this.status = locked ? "off" : "on";  // locked=true时status=off（锁定），locked=false时status=on（解锁）
        initLogs();
    }
    
    private void initLogs() {
        Map<String, String> log1 = new HashMap<>();
        log1.put("time", "2026-02-15 14:30");
        log1.put("method", "指纹解锁");
        log1.put("user", "主人");
        unlockLogs.add(log1);
        
        Map<String, String> log2 = new HashMap<>();
        log2.put("time", "2026-02-15 12:15");
        log2.put("method", "密码解锁");
        log2.put("user", "家人");
        unlockLogs.add(log2);
    }
    
    public Map<String, Object> toggleLock() {
        locked = !locked;
        status = locked ? "off" : "on";  // 更新status字段
        battery = Math.max(0, battery - 1);
        
        if (!locked) {
            addUnlockLog("远程解锁", "用户");
        }
        
        Map<String, Object> response = successResponse("门锁已" + (locked ? "锁定" : "解锁"));
        response.put("locked", locked);
        response.put("battery", battery);
        return response;
    }
    
    public Map<String, Object> addTempPassword(String password) {
        if (password == null || password.length() != 6) {
            return errorResponse(400, "密码必须为6位");
        }
        tempPasswords.add(password);
        return successResponse("临时密码已添加");
    }
    
    private void addUnlockLog(String method, String user) {
        Map<String, String> log = new HashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        log.put("time", sdf.format(new Date()));
        log.put("method", method);
        log.put("user", user);
        unlockLogs.add(0, log);
        
        if (unlockLogs.size() > 10) {
            unlockLogs.remove(unlockLogs.size() - 1);
        }
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if (locked) {
                    locked = false;
                    status = "on";
                    battery = Math.max(0, battery - 1);
                    addUnlockLog("远程解锁", "用户");
                    Map<String, Object> response = successResponse("门锁已解锁");
                    response.put("locked", locked);
                    response.put("battery", battery);
                    return response;
                }
                return errorResponse(400, "门锁已经解锁");
            case "turn_off":
            case "off":
                if (!locked) {
                    locked = true;
                    status = "off";
                    battery = Math.max(0, battery - 1);
                    Map<String, Object> response = successResponse("门锁已锁定");
                    response.put("locked", locked);
                    response.put("battery", battery);
                    return response;
                }
                return errorResponse(400, "门锁已经锁定");
            case "toggle":
                return toggleLock();
            case "toggle_lock":
                return toggleLock();
            case "add_temp_password":
                String password = (String) params.get("password");
                return addTempPassword(password);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);  // 添加status字段
        statusMap.put("locked", locked);
        statusMap.put("battery", battery);
        statusMap.put("tempPasswords", tempPasswords);
        statusMap.put("logs", unlockLogs);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
