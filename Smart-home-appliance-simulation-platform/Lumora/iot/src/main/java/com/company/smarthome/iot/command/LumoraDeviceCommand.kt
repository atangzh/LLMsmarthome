package com.company.smarthome.iot.command

/**
 * Sealed class representing device commands
 *
 * All device commands extend this base class and include device ID and timestamp.
 * Commands are serialized to JSON and sent via MQTT to control devices.
 *
 * Requirements: 5.1, 5.2
 */
sealed class LumoraDeviceCommand {
    abstract val deviceId: String
    abstract val timestamp: Long

    /**
     * Turn on a device
     */
    data class TurnOn(
        override val deviceId: String,
        override val timestamp: Long = System.currentTimeMillis()
    ) : LumoraDeviceCommand()

    /**
     * Turn off a device
     */
    data class TurnOff(
        override val deviceId: String,
        override val timestamp: Long = System.currentTimeMillis()
    ) : LumoraDeviceCommand()

    /**
     * Set brightness for light devices
     */
    data class SetBrightness(
        override val deviceId: String,
        val brightness: Int,
        override val timestamp: Long = System.currentTimeMillis()
    ) : LumoraDeviceCommand()

    /**
     * Set temperature for air conditioner or heater devices
     */
    data class SetTemperature(
        override val deviceId: String,
        val temperature: Int,
        override val timestamp: Long = System.currentTimeMillis()
    ) : LumoraDeviceCommand()

    /**
     * Set position for curtain or blind devices
     */
    data class SetPosition(
        override val deviceId: String,
        val position: Int,
        override val timestamp: Long = System.currentTimeMillis()
    ) : LumoraDeviceCommand()

    /**
     * Set mode for devices that support multiple modes (e.g., AC mode: cool/heat/fan)
     */
    data class SetMode(
        override val deviceId: String,
        val mode: String,
        override val timestamp: Long = System.currentTimeMillis()
    ) : LumoraDeviceCommand()

    /**
     * Custom command for flexible device control
     * Allows sending arbitrary parameter-value pairs to devices
     */
    data class CustomCommand(
        override val deviceId: String,
        val command: String,
        val parameters: Map<String, Any>,
        override val timestamp: Long = System.currentTimeMillis()
    ) : LumoraDeviceCommand()
}
