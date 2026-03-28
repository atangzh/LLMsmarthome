package com.company.smarthome.iot.device

/**
 * Base sealed class for all device states in the Lumora system.
 * 
 * Each device type has its own specific state class that extends this base class,
 * providing type-safe state management and ensuring all states have common properties.
 */
sealed class LumoraDeviceState {
    /** Current status of the device ("on" or "off") */
    abstract val status: String
    
    /** Timestamp when this state was recorded (milliseconds since epoch) */
    abstract val timestamp: Long
}

// ==================== Lighting & Ambiance Devices ====================

/**
 * Generic state for light devices.
 * Supports brightness and color control.
 */
data class LumoraLightState(
    override val status: String,
    override val timestamp: Long,
    val brightness: Int, // 0-100
    val color: String // RGB hex color
) : LumoraDeviceState()

/**
 * State for ceiling light devices.
 * Supports brightness, color temperature, and RGB color control.
 */
data class LumoraCeilingLightState(
    override val status: String,
    override val timestamp: Long,
    val brightness: Int, // 0-100
    val colorTemp: String, // "warm", "neutral", "cool"
    val color: String? = null // RGB hex color (optional)
) : LumoraDeviceState()

/**
 * State for light strip devices.
 * Supports brightness, color, and dynamic effect modes.
 */
data class LumoraLightStripState(
    override val status: String,
    override val timestamp: Long,
    val brightness: Int, // 0-100
    val color: String, // RGB hex color
    val effect: String // "static", "breathing", "rainbow", etc.
) : LumoraDeviceState()

/**
 * State for desk lamp devices.
 * Supports brightness and color temperature control.
 */
data class LumoraDeskLampState(
    override val status: String,
    override val timestamp: Long,
    val brightness: Int, // 0-100
    val colorTemp: String // "warm", "neutral", "cool"
) : LumoraDeviceState()

/**
 * State for curtain devices.
 * Supports position control and open/close operations.
 */
data class LumoraCurtainState(
    override val status: String,
    override val timestamp: Long,
    val position: Int // 0-100 (0=closed, 100=open)
) : LumoraDeviceState()

// ==================== Environment & Climate Devices ====================

/**
 * State for air conditioner devices.
 * Supports temperature, mode, fan speed, and swing control.
 */
data class LumoraAirConditionerState(
    override val status: String,
    override val timestamp: Long,
    val temp: Int, // 16-30°C
    val mode: String, // "cool", "heat", "fan", "dry", "auto"
    val fanSpeed: String, // "low", "medium", "high", "auto"
    val swing: Boolean
) : LumoraDeviceState()

/**
 * State for air purifier devices.
 * Monitors PM2.5 levels and filter life.
 */
data class LumoraAirPurifierState(
    override val status: String,
    override val timestamp: Long,
    val pm25: Int, // PM2.5 concentration
    val filterLife: Int, // 0-100%
    val mode: String // "auto", "sleep", "turbo"
) : LumoraDeviceState()

/**
 * State for humidifier devices.
 * Monitors humidity levels and water level.
 */
data class LumoraHumidifierState(
    override val status: String,
    override val timestamp: Long,
    val humidity: Int, // 0-100%
    val waterLevel: Int, // 0-100%
    val mode: String // "low", "medium", "high"
) : LumoraDeviceState()

/**
 * State for heater devices.
 * Supports temperature control and timer.
 */
data class LumoraHeaterState(
    override val status: String,
    override val timestamp: Long,
    val temp: Int, // Target temperature
    val timer: Int // Minutes remaining (0 = no timer)
) : LumoraDeviceState()

// ==================== Security & Safety Devices ====================

/**
 * State for smart lock devices.
 * Tracks lock status and battery level.
 */
data class LumoraSmartLockState(
    override val status: String,
    override val timestamp: Long,
    val locked: Boolean,
    val battery: Int // 0-100%
) : LumoraDeviceState()

/**
 * State for camera devices.
 * Supports recording, PTZ control, and night vision.
 */
data class LumoraCameraState(
    override val status: String,
    override val timestamp: Long,
    val recording: Boolean,
    val nightVision: Boolean,
    val pan: Int, // -180 to 180 degrees
    val tilt: Int // -90 to 90 degrees
) : LumoraDeviceState()

/**
 * State for smoke detector devices.
 * Monitors smoke concentration and battery level.
 */
data class LumoraSmokeDetectorState(
    override val status: String,
    override val timestamp: Long,
    val smokeLevel: Int, // 0-100
    val battery: Int, // 0-100%
    val alarm: Boolean
) : LumoraDeviceState()

/**
 * State for motion sensor devices.
 * Detects motion and monitors ambient light.
 */
data class LumoraMotionSensorState(
    override val status: String,
    override val timestamp: Long,
    val motionDetected: Boolean,
    val lightLevel: Int, // 0-100
    val battery: Int // 0-100%
) : LumoraDeviceState()

/**
 * State for water leak sensor devices.
 * Detects water leaks and monitors battery level.
 */
data class LumoraWaterLeakSensorState(
    override val status: String,
    override val timestamp: Long,
    val leakDetected: Boolean,
    val battery: Int // 0-100%
) : LumoraDeviceState()

/**
 * State for door/window sensor devices.
 * Monitors open/close status and battery level.
 */
data class LumoraDoorSensorState(
    override val status: String,
    override val timestamp: Long,
    val open: Boolean,
    val battery: Int // 0-100%
) : LumoraDeviceState()

// ==================== Kitchen & Bathroom Devices ====================

/**
 * State for refrigerator devices.
 * Monitors dual temperature zones and energy consumption.
 */
data class LumoraRefrigeratorState(
    override val status: String,
    override val timestamp: Long,
    val fridgeTemp: Int, // Refrigerator compartment temperature
    val freezerTemp: Int, // Freezer compartment temperature
    val energyUsage: Double, // kWh
    val ecoMode: Boolean
) : LumoraDeviceState()

/**
 * State for water heater devices.
 * Monitors temperature and estimates available hot water.
 */
data class LumoraWaterHeaterState(
    override val status: String,
    override val timestamp: Long,
    val temp: Int, // Current water temperature
    val targetTemp: Int, // Target temperature
    val availableShowers: Int // Estimated number of showers available
) : LumoraDeviceState()

/**
 * State for washing machine devices.
 * Tracks wash cycle progress and current stage.
 */
data class LumoraWashingMachineState(
    override val status: String,
    override val timestamp: Long,
    val mode: String, // "normal", "quick", "delicate", "heavy"
    val progress: Int, // 0-100%
    val stage: String, // "wash", "rinse", "spin", "complete"
    val timeRemaining: Int // Minutes
) : LumoraDeviceState()

/**
 * State for coffee maker devices.
 * Tracks brewing status and resource levels.
 */
data class LumoraCoffeeMakerState(
    override val status: String,
    override val timestamp: Long,
    val coffeeType: String, // "espresso", "americano", "latte", "cappuccino"
    val brewing: Boolean,
    val waterLevel: Int, // 0-100%
    val beansLevel: Int // 0-100%
) : LumoraDeviceState()

/**
 * State for smart toilet devices.
 * Controls seat temperature and various functions.
 */
data class LumoraSmartToiletState(
    override val status: String,
    override val timestamp: Long,
    val seatTemp: Int, // Seat temperature
    val drying: Boolean,
    val deodorizing: Boolean,
    val autoFlush: Boolean
) : LumoraDeviceState()

// ==================== Entertainment Devices ====================

/**
 * State for smart TV devices.
 * Controls input source, volume, and app launching.
 */
data class LumoraSmartTVState(
    override val status: String,
    override val timestamp: Long,
    val volume: Int, // 0-100
    val muted: Boolean,
    val inputSource: String, // "hdmi1", "hdmi2", "usb", "app"
    val currentApp: String? // Currently running app
) : LumoraDeviceState()

/**
 * State for smart speaker devices.
 * Controls playback and volume.
 */
data class LumoraSmartSpeakerState(
    override val status: String,
    override val timestamp: Long,
    val volume: Int, // 0-100
    val playing: Boolean,
    val currentTrack: String? // Currently playing track
) : LumoraDeviceState()

/**
 * State for smart mirror devices.
 * Displays health data and weather information.
 */
data class LumoraSmartMirrorState(
    override val status: String,
    override val timestamp: Long,
    val brightness: Int, // 0-100
    val displayMode: String, // "time", "weather", "health", "full"
    val healthData: Map<String, Any>? // Health metrics
) : LumoraDeviceState()

// ==================== Additional Device Types for Extensibility ====================

/**
 * State for thermostat devices.
 * Controls heating/cooling with scheduling support.
 */
data class LumoraThermostatState(
    override val status: String,
    override val timestamp: Long,
    val currentTemp: Int,
    val targetTemp: Int,
    val mode: String, // "heat", "cool", "auto", "off"
    val humidity: Int // 0-100%
) : LumoraDeviceState()

/**
 * State for garage door devices.
 * Controls door position and monitors status.
 */
data class LumoraGarageDoorState(
    override val status: String,
    override val timestamp: Long,
    val position: Int, // 0-100 (0=closed, 100=open)
    val moving: Boolean
) : LumoraDeviceState()

/**
 * State for smart plug devices.
 * Monitors power consumption.
 */
data class LumoraSmartPlugState(
    override val status: String,
    override val timestamp: Long,
    val powerUsage: Double, // Watts
    val energyUsage: Double // kWh
) : LumoraDeviceState()

/**
 * State for robot vacuum devices.
 * Tracks cleaning status and battery.
 */
data class LumoraRobotVacuumState(
    override val status: String,
    override val timestamp: Long,
    val cleaning: Boolean,
    val battery: Int, // 0-100%
    val mode: String, // "auto", "spot", "edge", "return"
    val area: Int // Cleaned area in m²
) : LumoraDeviceState()

/**
 * State for doorbell devices.
 * Detects button press and visitor presence.
 */
data class LumoraDoorbellState(
    override val status: String,
    override val timestamp: Long,
    val pressed: Boolean,
    val visitorDetected: Boolean,
    val battery: Int // 0-100%
) : LumoraDeviceState()

/**
 * State for fan devices.
 * Controls speed and oscillation.
 */
data class LumoraFanState(
    override val status: String,
    override val timestamp: Long,
    val speed: Int, // 1-5
    val oscillating: Boolean,
    val timer: Int // Minutes remaining
) : LumoraDeviceState()

/**
 * State for blinds devices.
 * Controls position and tilt angle.
 */
data class LumoraBlindsState(
    override val status: String,
    override val timestamp: Long,
    val position: Int, // 0-100
    val tiltAngle: Int // -90 to 90 degrees
) : LumoraDeviceState()

/**
 * State for window actuator devices.
 * Controls window opening position.
 */
data class LumoraWindowActuatorState(
    override val status: String,
    override val timestamp: Long,
    val position: Int // 0-100 (0=closed, 100=open)
) : LumoraDeviceState()

/**
 * State for air quality monitor devices.
 * Monitors multiple air quality parameters.
 */
data class LumoraAirMonitorState(
    override val status: String,
    override val timestamp: Long,
    val pm25: Int,
    val co2: Int, // ppm
    val voc: Int, // ppb
    val temp: Int,
    val humidity: Int
) : LumoraDeviceState()

/**
 * Generic device state for unsupported or custom device types.
 * Stores state as a flexible map of key-value pairs.
 */
data class LumoraGenericDeviceState(
    override val status: String,
    override val timestamp: Long,
    val properties: Map<String, Any>
) : LumoraDeviceState()
