package com.company.smarthome.iot.device

/**
 * Base interface for all devices in the Lumora smart home system.
 * 
 * All device types must implement this interface to ensure consistent
 * properties and behavior across the system.
 */
sealed interface LumoraBaseDevice {
    val deviceId: String
    val deviceName: String
    val deviceType: String
    val connectionStatus: LumoraConnectionStatus
    val state: LumoraDeviceState
    val room: String?
}

/**
 * Concrete device type implementations for the Lumora smart home system.
 * 
 * This file contains data classes for all supported device types (35+),
 * organized by category for easy navigation and maintenance.
 * 
 * Each device type implements LumoraBaseDevice and uses its specific state class.
 * 
 * Requirements: 3.2, 3.3, 3.4
 */

// ==================== Lighting & Ambiance Devices ====================

/**
 * Generic light device with brightness and color control.
 */
data class LumoraLightDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "light",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraLightState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Ceiling light device with brightness and color control.
 */
data class LumoraCeilingLightDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "ceiling_light",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraCeilingLightState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Light strip device with RGB color and dynamic effects.
 */
data class LumoraLightStripDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "light_strip",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraLightStripState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Desk lamp device with brightness and color temperature control.
 */
data class LumoraDeskLampDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "desk_lamp",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraDeskLampState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Curtain device with position control.
 */
data class LumoraCurtainDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "curtain",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraCurtainState,
    override val room: String? = null
) : LumoraBaseDevice

// ==================== Environment & Climate Devices ====================

/**
 * Air conditioner device with temperature and mode control.
 */
data class LumoraAirConditionerDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "air_conditioner",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraAirConditionerState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Air purifier device with PM2.5 monitoring.
 */
data class LumoraAirPurifierDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "air_purifier",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraAirPurifierState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Humidifier device with humidity control.
 */
data class LumoraHumidifierDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "humidifier",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraHumidifierState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Heater device with temperature control and timer.
 */
data class LumoraHeaterDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "heater",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraHeaterState,
    override val room: String? = null
) : LumoraBaseDevice

// ==================== Security & Safety Devices ====================

/**
 * Smart lock device with lock/unlock control.
 */
data class LumoraSmartLockDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "smart_lock",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraSmartLockState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Camera device with PTZ control and recording.
 */
data class LumoraCameraDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "camera",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraCameraState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Smoke detector device with alarm monitoring.
 */
data class LumoraSmokeDetectorDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "smoke_detector",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraSmokeDetectorState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Motion sensor device with motion detection.
 */
data class LumoraMotionSensorDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "motion_sensor",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraMotionSensorState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Water leak sensor device with leak detection.
 */
data class LumoraWaterLeakSensorDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "water_leak_sensor",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraWaterLeakSensorState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Door/window sensor device with open/close detection.
 */
data class LumoraDoorSensorDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "door_sensor",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraDoorSensorState,
    override val room: String? = null
) : LumoraBaseDevice

// ==================== Kitchen & Bathroom Devices ====================

/**
 * Refrigerator device with dual temperature zones.
 */
data class LumoraRefrigeratorDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "refrigerator",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraRefrigeratorState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Water heater device with temperature control.
 */
data class LumoraWaterHeaterDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "water_heater",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraWaterHeaterState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Washing machine device with cycle control.
 */
data class LumoraWashingMachineDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "washing_machine",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraWashingMachineState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Coffee maker device with brew control.
 */
data class LumoraCoffeeMakerDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "coffee_maker",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraCoffeeMakerState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Smart toilet device with seat heating and functions.
 */
data class LumoraSmartToiletDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "smart_toilet",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraSmartToiletState,
    override val room: String? = null
) : LumoraBaseDevice

// ==================== Entertainment Devices ====================

/**
 * Smart TV device with input and app control.
 */
data class LumoraSmartTVDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "smart_tv",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraSmartTVState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Smart speaker device with playback control.
 */
data class LumoraSmartSpeakerDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "smart_speaker",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraSmartSpeakerState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Smart mirror device with display modes.
 */
data class LumoraSmartMirrorDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "smart_mirror",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraSmartMirrorState,
    override val room: String? = null
) : LumoraBaseDevice

// ==================== Additional Device Types ====================

/**
 * Thermostat device with heating/cooling control.
 */
data class LumoraThermostatDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "thermostat",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraThermostatState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Garage door device with position control.
 */
data class LumoraGarageDoorDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "garage_door",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraGarageDoorState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Smart plug device with power monitoring.
 */
data class LumoraSmartPlugDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "smart_plug",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraSmartPlugState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Robot vacuum device with cleaning control.
 */
data class LumoraRobotVacuumDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "robot_vacuum",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraRobotVacuumState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Doorbell device with visitor detection.
 */
data class LumoraDoorbellDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "doorbell",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraDoorbellState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Fan device with speed and oscillation control.
 */
data class LumoraFanDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "fan",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraFanState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Blinds device with position and tilt control.
 */
data class LumoraBlindsDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "blinds",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraBlindsState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Window actuator device with position control.
 */
data class LumoraWindowActuatorDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "window_actuator",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraWindowActuatorState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Air quality monitor device with multi-parameter monitoring.
 */
data class LumoraAirMonitorDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "air_monitor",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraAirMonitorState,
    override val room: String? = null
) : LumoraBaseDevice

/**
 * Generic device for unsupported or custom device types.
 * Provides flexibility for future device type additions without code changes.
 */
data class LumoraGenericDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String,
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraGenericDeviceState,
    override val room: String? = null
) : LumoraBaseDevice
