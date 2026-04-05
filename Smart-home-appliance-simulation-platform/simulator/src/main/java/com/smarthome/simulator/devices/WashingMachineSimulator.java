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
public class WashingMachineSimulator extends DeviceSimulator {
    private boolean isRunning = false;
    private boolean isPaused = false;
    private String stage = "idle";  // idle, wash, rinse, spin, done
    private int progress = 0;
    private int remainingTime = 45;
    private String program = "standard";
    private String waterTemp = "cold";
    private String errorCode = "";
    private Timer timer;
    
    public WashingMachineSimulator(String deviceId) {
        super(deviceId, "washing_machine");
        this.status = "off";  // 洗衣机默认关闭
    }
    
    public Map<String, Object> start(String prog, String temp) {
        if (isRunning) {
            return errorResponse(400, "洗衣机正在运行");
        }
        
        program = prog;
        waterTemp = temp;
        isRunning = true;
        isPaused = false;
        stage = "wash";
        progress = 0;
        status = "on";  // 启动时设置status为on
        
        startWashing();
        return successResponse("洗衣机已启动");
    }
    
    private void startWashing() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (isRunning && !isPaused) {
                    progress += 2;
                    remainingTime = Math.max(0, remainingTime - 1);
                    
                    // 阶段切换
                    if (progress >= 30 && "wash".equals(stage)) {
                        stage = "rinse";
                    } else if (progress >= 70 && "rinse".equals(stage)) {
                        stage = "spin";
                    } else if (progress >= 100) {
                        stage = "done";
                        isRunning = false;
                        status = "off";  // 完成时设置status为off
                        timer.cancel();
                    }
                }
            }
        }, 0, 1000);
    }
    
    public Map<String, Object> pause() {
        isPaused = !isPaused;
        return successResponse(isPaused ? "已暂停" : "已继续");
    }
    
    public Map<String, Object> stop() {
        isRunning = false;
        isPaused = false;
        stage = "idle";
        progress = 0;
        status = "off";  // 停止时设置status为off
        if (timer != null) {
            timer.cancel();
        }
        return successResponse("洗衣机已停止");
    }
    
    @Override
    public Map<String, Object> handleCommand(String cmd, Map<String, Object> params) {
        switch (cmd) {
            case "turn_on":
            case "on":
                if ("off".equals(status)) {
                    status = "on";
                    return successResponse("洗衣机已开启");
                }
                return errorResponse(400, "洗衣机已经开启");
            case "turn_off":
            case "off":
                if ("on".equals(status)) {
                    status = "off";
                    isRunning = false;
                    isPaused = false;
                    stage = "idle";
                    progress = 0;
                    if (timer != null) {
                        timer.cancel();
                    }
                    return successResponse("洗衣机已关闭");
                }
                return errorResponse(400, "洗衣机已经关闭");
            case "toggle":
                toggle();
                return successResponse("洗衣机已" + status);
            case "start":
                String prog = (String) params.get("program");
                String temp = (String) params.get("waterTemp");
                return start(prog, temp);
            case "pause":
                return pause();
            case "stop":
                return stop();
            case "set_program":
                program = (String) params.get("program");
                return successResponse("程序已设置");
            case "set_water_temp":
                waterTemp = (String) params.get("temp");
                return successResponse("水温已设置");
            case "set_property":
                return setProperty(params);
            default:
                return errorResponse(400, "未知指令");
        }
    }
    
    private Map<String, Object> setProperty(Map<String, Object> params) {
        if (params.containsKey("program")) {
            String prog = (String) params.get("program");
            program = prog;
            return successResponse("程序已设置为" + prog);
        }
        if (params.containsKey("temp")) {
            String temp = (String) params.get("temp");
            waterTemp = temp;
            return successResponse("水温已设置为" + temp);
        }
        if (params.containsKey("waterTemp")) {
            String temp = (String) params.get("waterTemp");
            waterTemp = temp;
            return successResponse("水温已设置为" + temp);
        }
        if (params.containsKey("mode")) {
            String prog = (String) params.get("mode");
            program = prog;
            return successResponse("程序已设置为" + prog);
        }
        return errorResponse(400, "未知属性");
    }
    
    @Override
    public Map<String, Object> getStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("deviceId", deviceId);
        statusMap.put("type", deviceType);
        statusMap.put("status", status);  // 添加status字段
        statusMap.put("isRunning", isRunning);
        statusMap.put("isPaused", isPaused);
        statusMap.put("stage", stage);
        statusMap.put("progress", progress);
        statusMap.put("remainingTime", remainingTime);
        statusMap.put("program", program);
        statusMap.put("waterTemp", waterTemp);
        statusMap.put("errorCode", errorCode);
        statusMap.put("timestamp", System.currentTimeMillis() / 1000.0);
        return statusMap;
    }
}
