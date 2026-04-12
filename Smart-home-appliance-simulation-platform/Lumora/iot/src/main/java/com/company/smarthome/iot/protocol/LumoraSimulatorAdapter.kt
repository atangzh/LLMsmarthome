package com.company.smarthome.iot.protocol

import com.company.smarthome.iot.command.LumoraDeviceCommand
import com.google.gson.Gson
import com.google.gson.JsonObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Adapter for converting Lumora commands to Smart Home Simulator format
 * 
 * This adapter bridges the Lumora Android app with the Smart Home Simulation Platform,
 * converting between the two different message formats:
 * 
 * Simulator format:
 * ```json
 * {
 *   "cmd": "toggle",
 *   "params": { "delta": 2 }
 * }
 * ```
 * 
 * Lumora format:
 * ```kotlin
 * SetTemperature(deviceId, temperature, timestamp)
 * ```
 */
@Singleton
class LumoraSimulatorAdapter @Inject constructor() {
    
    private val gson = Gson()
    
    /**
     * Convert Lumora command to Simulator JSON format
     */
    fun convertToSimulatorFormat(command: LumoraDeviceCommand): String {
        val jsonObject = JsonObject()
        
        when (command) {
            is LumoraDeviceCommand.TurnOn -> {
                jsonObject.addProperty("cmd", "toggle")
                jsonObject.add("params", JsonObject())
            }
            
            is LumoraDeviceCommand.TurnOff -> {
                jsonObject.addProperty("cmd", "toggle")
                jsonObject.add("params", JsonObject())
            }
            
            is LumoraDeviceCommand.SetBrightness -> {
                jsonObject.addProperty("cmd", "set_brightness")
                val params = JsonObject()
                params.addProperty("brightness", command.brightness)
                jsonObject.add("params", params)
            }
            
            is LumoraDeviceCommand.SetTemperature -> {
                // For air conditioner temperature adjustment
                jsonObject.addProperty("cmd", "set_temp")
                val params = JsonObject()
                params.addProperty("temperature", command.temperature)
                jsonObject.add("params", params)
            }
            
            is LumoraDeviceCommand.SetMode -> {
                jsonObject.addProperty("cmd", "set_mode")
                val params = JsonObject()
                params.addProperty("mode", command.mode)
                jsonObject.add("params", params)
            }
            
            is LumoraDeviceCommand.SetPosition -> {
                jsonObject.addProperty("cmd", "set_position")
                val params = JsonObject()
                params.addProperty("position", command.position)
                jsonObject.add("params", params)
            }
            
            is LumoraDeviceCommand.CustomCommand -> {
                jsonObject.addProperty("cmd", command.command)
                val params = JsonObject()
                command.parameters.forEach { (key, value) ->
                    when (value) {
                        is String -> params.addProperty(key, value)
                        is Number -> params.addProperty(key, value)
                        is Boolean -> params.addProperty(key, value)
                        else -> params.addProperty(key, value.toString())
                    }
                }
                jsonObject.add("params", params)
            }
        }
        
        return gson.toJson(jsonObject)
    }
    
    /**
     * Parse simulator status message to extract device state
     * 
     * Simulator status format:
     * ```json
     * {
     *   "device_id": "ac_001",
     *   "type": "air_conditioner",
     *   "status": "on",
     *   "temperature": 24,
     *   "mode": "cool",
     *   "timestamp": 1234567890
     * }
     * ```
     */
    fun parseSimulatorStatus(jsonString: String): Map<String, Any> {
        return try {
            gson.fromJson(jsonString, Map::class.java) as Map<String, Any>
        } catch (e: Exception) {
            emptyMap()
        }
    }
    
    /**
     * Get control topic for a device
     * Format: smart/home/control/{device_id}
     */
    fun getControlTopic(deviceId: String): String {
        return "smart/home/control/$deviceId"
    }
    
    /**
     * Get status topic for a device
     * Format: smart/home/status/{device_id}
     */
    fun getStatusTopic(deviceId: String): String {
        return "smart/home/status/$deviceId"
    }
    
    /**
     * Extract device ID from topic
     * Example: smart/home/status/ac_001 -> ac_001
     */
    fun extractDeviceIdFromTopic(topic: String): String? {
        val parts = topic.split("/")
        return if (parts.size >= 4) parts[3] else null
    }
}
