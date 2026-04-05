package com.smarthome.simulator.core;

import com.smarthome.mqtt.MqttClientManager;
import com.smarthome.simulator.devices.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class SimulatorManager {
    
    private final MqttClientManager mqttClientManager;
    private final Map<String, DeviceSimulator> runningSimulators = new ConcurrentHashMap<>();
    
    /**
     * 创建并启动设备仿真器
     */
    public DeviceSimulator createSimulator(String deviceId, String deviceType) {
        // 检查是否已存在
        if (runningSimulators.containsKey(deviceId)) {
            log.warn("设备仿真器已存在: {}", deviceId);
            return runningSimulators.get(deviceId);
        }
        
        // 根据类型创建仿真器
        DeviceSimulator simulator = createSimulatorByType(deviceId, deviceType);
        if (simulator == null) {
            log.error("不支持的设备类型: {}", deviceType);
            return null;
        }
        
        // 注册到 MQTT 管理器
        mqttClientManager.registerDevice(deviceId, simulator);
        
        // 添加到运行列表
        runningSimulators.put(deviceId, simulator);
        
        log.info("✅ 设备仿真器已启动: {} ({})", deviceId, deviceType);
        return simulator;
    }
    
    /**
     * 停止设备仿真器
     */
    public boolean stopSimulator(String deviceId) {
        DeviceSimulator simulator = runningSimulators.remove(deviceId);
        if (simulator != null) {
            mqttClientManager.unregisterDevice(deviceId);
            log.info("设备仿真器已停止: {}", deviceId);
            return true;
        }
        return false;
    }
    
    /**
     * 获取设备仿真器
     */
    public DeviceSimulator getSimulator(String deviceId) {
        return runningSimulators.get(deviceId);
    }
    
    /**
     * 获取所有运行中的仿真器
     */
    public Map<String, DeviceSimulator> getAllSimulators() {
        return runningSimulators;
    }
    
    /**
     * 检查仿真器是否运行
     */
    public boolean isRunning(String deviceId) {
        return runningSimulators.containsKey(deviceId);
    }
    
    /**
     * 根据类型创建仿真器实例
     */
    private DeviceSimulator createSimulatorByType(String deviceId, String deviceType) {
        switch (deviceType) {
            // 照明系统
            case "ceiling_light":
                return new CeilingLightSimulator(deviceId);
            case "light_strip":
                return new LightStripSimulator(deviceId);
            case "desk_lamp":
                return new DeskLampSimulator(deviceId);
            case "curtain":
                return new CurtainSimulator(deviceId);
            case "window_tint":
                return new WindowTintSimulator(deviceId);
            case "sleep_aid_lamp":
                return new SleepAidLampSimulator(deviceId);
            case "floor_strip":
                return new FloorStripSimulator(deviceId);
            // 环境系统
            case "air_conditioner":
                return new AirConditionerSimulator(deviceId);
            case "air_purifier":
                return new AirPurifierSimulator(deviceId);
            case "humidifier":
                return new HumidifierSimulator(deviceId);
            case "heater":
                return new HeaterSimulator(deviceId);
            case "window_actuator":
                return new WindowActuatorSimulator(deviceId);
            case "air_monitor":
                return new AirMonitorSimulator(deviceId);
            case "towel_heater":
                return new TowelHeaterSimulator(deviceId);
            // 安全系统
            case "smart_lock":
                return new SmartLockSimulator(deviceId);
            case "camera":
                return new CameraSimulator(deviceId);
            case "smoke_detector":
                return new SmokeDetectorSimulator(deviceId);
            case "motion_sensor":
                return new MotionSensorSimulator(deviceId);
            case "water_leak_sensor":
                return new WaterLeakSensorSimulator(deviceId);
            case "door_sensor":
                return new DoorSensorSimulator(deviceId);
            case "smart_doorbell":
                return new SmartDoorbellSimulator(deviceId);
            case "smart_safe":
                return new SmartSafeSimulator(deviceId);
            case "vibration_sensor":
                return new VibrationSensorSimulator(deviceId);
            // 厨电与卫浴系统
            case "refrigerator":
                return new RefrigeratorSimulator(deviceId);
            case "water_heater":
                return new WaterHeaterSimulator(deviceId);
            case "washing_machine":
                return new WashingMachineSimulator(deviceId);
            case "coffee_maker":
                return new CoffeeMakerSimulator(deviceId);
            case "smart_toilet":
                return new SmartToiletSimulator(deviceId);
            case "laundry_center":
                return new LaundryCenterSimulator(deviceId);
            case "smart_oven":
                return new SmartOvenSimulator(deviceId);
            case "smart_bathtub":
                return new SmartBathtubSimulator(deviceId);
            // 影音与娱乐系统
            case "smart_tv":
            case "tv":  // 别名
                return new SmartTVSimulator(deviceId);
            case "smart_speaker":
            case "speaker":  // 别名
                return new SmartSpeakerSimulator(deviceId);
            case "smart_mirror":
                return new SmartMirrorSimulator(deviceId);
            case "projector_screen":
                return new ProjectorScreenSimulator(deviceId);
            case "ambilight":
                return new AmbilightSimulator(deviceId);
            case "smart_bike":
                return new SmartBikeSimulator(deviceId);
            // 旧设备（兼容）
            case "light":
                return new LightSimulator(deviceId);
            default:
                return null;
        }
    }
    
    /**
     * 停止所有仿真器
     */
    public void stopAll() {
        runningSimulators.keySet().forEach(this::stopSimulator);
        log.info("所有设备仿真器已停止");
    }
}
