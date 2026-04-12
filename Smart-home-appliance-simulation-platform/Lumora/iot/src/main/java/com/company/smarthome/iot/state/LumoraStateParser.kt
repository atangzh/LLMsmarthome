package com.company.smarthome.iot.state

import com.company.smarthome.iot.device.*
import org.json.JSONObject

/**
 * Utility class for parsing device states from JSON payloads
 *
 * Converts MQTT message payloads (JSON format) into typed LumoraDeviceState objects.
 */
object LumoraStateParser {
    /**
     * Parse a JSON payload into a LumoraDeviceState object
     *
     * @param deviceType The type of device (e.g., "ceiling_light", "air_conditioner")
     * @param jsonPayload The JSON payload as a string
     * @return The parsed device state, or null if parsing fails
     */
    fun parseState(deviceType: String, jsonPayload: String): LumoraDeviceState? {
        return try {
            val json = JSONObject(jsonPayload)
            val status = json.optString("status", "off")
            val timestamp = json.optLong("timestamp", System.currentTimeMillis())

            when (deviceType) {
                "ceiling_light" -> parseCeilingLightState(json, status, timestamp)
                "light_strip" -> parseLightStripState(json, status, timestamp)
                "desk_lamp" -> parseDeskLampState(json, status, timestamp)
                "curtain" -> parseCurtainState(json, status, timestamp)
                "air_conditioner" -> parseAirConditionerState(json, status, timestamp)
                "air_purifier" -> parseAirPurifierState(json, status, timestamp)
                "humidifier" -> parseHumidifierState(json, status, timestamp)
                "heater" -> parseHeaterState(json, status, timestamp)
                "smart_lock" -> parseSmartLockState(json, status, timestamp)
                "camera" -> parseCameraState(json, status, timestamp)
                "smoke_detector" -> parseSmokeDetectorState(json, status, timestamp)
                "motion_sensor" -> parseMotionSensorState(json, status, timestamp)
                "water_leak_sensor" -> parseWaterLeakSensorState(json, status, timestamp)
                "door_sensor" -> parseDoorSensorState(json, status, timestamp)
                "refrigerator" -> parseRefrigeratorState(json, status, timestamp)
                "water_heater" -> parseWaterHeaterState(json, status, timestamp)
                "washing_machine" -> parseWashingMachineState(json, status, timestamp)
                "coffee_maker" -> parseCoffeeMakerState(json, status, timestamp)
                "smart_toilet" -> parseSmartToiletState(json, status, timestamp)
                "smart_tv" -> parseSmartTVState(json, status, timestamp)
                "smart_speaker" -> parseSmartSpeakerState(json, status, timestamp)
                "smart_mirror" -> parseSmartMirrorState(json, status, timestamp)
                "thermostat" -> parseThermostatState(json, status, timestamp)
                "garage_door" -> parseGarageDoorState(json, status, timestamp)
                "smart_plug" -> parseSmartPlugState(json, status, timestamp)
                "robot_vacuum" -> parseRobotVacuumState(json, status, timestamp)
                "doorbell" -> parseDoorbellState(json, status, timestamp)
                "fan" -> parseFanState(json, status, timestamp)
                "blinds" -> parseBlindsState(json, status, timestamp)
                "window_actuator" -> parseWindowActuatorState(json, status, timestamp)
                "air_monitor" -> parseAirMonitorState(json, status, timestamp)
                else -> parseGenericState(json, status, timestamp)
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun parseCeilingLightState(json: JSONObject, status: String, timestamp: Long): LumoraCeilingLightState {
        return LumoraCeilingLightState(
            status = status,
            timestamp = timestamp,
            brightness = json.optInt("brightness", 100),
            colorTemp = json.optString("colorTemp", "neutral"),
            color = json.optString("color", null)
        )
    }

    private fun parseLightStripState(json: JSONObject, status: String, timestamp: Long): LumoraLightStripState {
        return LumoraLightStripState(
            status = status,
            timestamp = timestamp,
            brightness = json.optInt("brightness", 100),
            color = json.optString("color", "#FFFFFF"),
            effect = json.optString("effect", "static")
        )
    }

    private fun parseDeskLampState(json: JSONObject, status: String, timestamp: Long): LumoraDeskLampState {
        return LumoraDeskLampState(
            status = status,
            timestamp = timestamp,
            brightness = json.optInt("brightness", 100),
            colorTemp = json.optString("colorTemp", "neutral")
        )
    }

    private fun parseCurtainState(json: JSONObject, status: String, timestamp: Long): LumoraCurtainState {
        return LumoraCurtainState(
            status = status,
            timestamp = timestamp,
            position = json.optInt("position", 0)
        )
    }

    private fun parseAirConditionerState(json: JSONObject, status: String, timestamp: Long): LumoraAirConditionerState {
        return LumoraAirConditionerState(
            status = status,
            timestamp = timestamp,
            temp = json.optInt("temp", 24),
            mode = json.optString("mode", "cool"),
            fanSpeed = json.optString("fanSpeed", "auto"),
            swing = json.optBoolean("swing", false)
        )
    }

    private fun parseAirPurifierState(json: JSONObject, status: String, timestamp: Long): LumoraAirPurifierState {
        return LumoraAirPurifierState(
            status = status,
            timestamp = timestamp,
            pm25 = json.optInt("pm25", 0),
            filterLife = json.optInt("filterLife", 100),
            mode = json.optString("mode", "auto")
        )
    }

    private fun parseHumidifierState(json: JSONObject, status: String, timestamp: Long): LumoraHumidifierState {
        return LumoraHumidifierState(
            status = status,
            timestamp = timestamp,
            humidity = json.optInt("humidity", 50),
            waterLevel = json.optInt("waterLevel", 100),
            mode = json.optString("mode", "medium")
        )
    }

    private fun parseHeaterState(json: JSONObject, status: String, timestamp: Long): LumoraHeaterState {
        return LumoraHeaterState(
            status = status,
            timestamp = timestamp,
            temp = json.optInt("temp", 20),
            timer = json.optInt("timer", 0)
        )
    }

    private fun parseSmartLockState(json: JSONObject, status: String, timestamp: Long): LumoraSmartLockState {
        return LumoraSmartLockState(
            status = status,
            timestamp = timestamp,
            locked = json.optBoolean("locked", true),
            battery = json.optInt("battery", 100)
        )
    }

    private fun parseCameraState(json: JSONObject, status: String, timestamp: Long): LumoraCameraState {
        return LumoraCameraState(
            status = status,
            timestamp = timestamp,
            recording = json.optBoolean("recording", false),
            nightVision = json.optBoolean("nightVision", false),
            pan = json.optInt("pan", 0),
            tilt = json.optInt("tilt", 0)
        )
    }

    private fun parseSmokeDetectorState(json: JSONObject, status: String, timestamp: Long): LumoraSmokeDetectorState {
        return LumoraSmokeDetectorState(
            status = status,
            timestamp = timestamp,
            smokeLevel = json.optInt("smokeLevel", 0),
            battery = json.optInt("battery", 100),
            alarm = json.optBoolean("alarm", false)
        )
    }

    private fun parseMotionSensorState(json: JSONObject, status: String, timestamp: Long): LumoraMotionSensorState {
        return LumoraMotionSensorState(
            status = status,
            timestamp = timestamp,
            motionDetected = json.optBoolean("motionDetected", false),
            lightLevel = json.optInt("lightLevel", 50),
            battery = json.optInt("battery", 100)
        )
    }

    private fun parseWaterLeakSensorState(json: JSONObject, status: String, timestamp: Long): LumoraWaterLeakSensorState {
        return LumoraWaterLeakSensorState(
            status = status,
            timestamp = timestamp,
            leakDetected = json.optBoolean("leakDetected", false),
            battery = json.optInt("battery", 100)
        )
    }

    private fun parseDoorSensorState(json: JSONObject, status: String, timestamp: Long): LumoraDoorSensorState {
        return LumoraDoorSensorState(
            status = status,
            timestamp = timestamp,
            open = json.optBoolean("open", false),
            battery = json.optInt("battery", 100)
        )
    }

    private fun parseRefrigeratorState(json: JSONObject, status: String, timestamp: Long): LumoraRefrigeratorState {
        return LumoraRefrigeratorState(
            status = status,
            timestamp = timestamp,
            fridgeTemp = json.optInt("fridgeTemp", 4),
            freezerTemp = json.optInt("freezerTemp", -18),
            energyUsage = json.optDouble("energyUsage", 0.0),
            ecoMode = json.optBoolean("ecoMode", false)
        )
    }

    private fun parseWaterHeaterState(json: JSONObject, status: String, timestamp: Long): LumoraWaterHeaterState {
        return LumoraWaterHeaterState(
            status = status,
            timestamp = timestamp,
            temp = json.optInt("temp", 60),
            targetTemp = json.optInt("targetTemp", 60),
            availableShowers = json.optInt("availableShowers", 3)
        )
    }

    private fun parseWashingMachineState(json: JSONObject, status: String, timestamp: Long): LumoraWashingMachineState {
        return LumoraWashingMachineState(
            status = status,
            timestamp = timestamp,
            mode = json.optString("mode", "normal"),
            progress = json.optInt("progress", 0),
            stage = json.optString("stage", "wash"),
            timeRemaining = json.optInt("timeRemaining", 0)
        )
    }

    private fun parseCoffeeMakerState(json: JSONObject, status: String, timestamp: Long): LumoraCoffeeMakerState {
        return LumoraCoffeeMakerState(
            status = status,
            timestamp = timestamp,
            coffeeType = json.optString("coffeeType", "espresso"),
            brewing = json.optBoolean("brewing", false),
            waterLevel = json.optInt("waterLevel", 100),
            beansLevel = json.optInt("beansLevel", 100)
        )
    }

    private fun parseSmartToiletState(json: JSONObject, status: String, timestamp: Long): LumoraSmartToiletState {
        return LumoraSmartToiletState(
            status = status,
            timestamp = timestamp,
            seatTemp = json.optInt("seatTemp", 25),
            drying = json.optBoolean("drying", false),
            deodorizing = json.optBoolean("deodorizing", false),
            autoFlush = json.optBoolean("autoFlush", true)
        )
    }

    private fun parseSmartTVState(json: JSONObject, status: String, timestamp: Long): LumoraSmartTVState {
        return LumoraSmartTVState(
            status = status,
            timestamp = timestamp,
            volume = json.optInt("volume", 50),
            muted = json.optBoolean("muted", false),
            inputSource = json.optString("inputSource", "hdmi1"),
            currentApp = json.optString("currentApp", null)
        )
    }

    private fun parseSmartSpeakerState(json: JSONObject, status: String, timestamp: Long): LumoraSmartSpeakerState {
        return LumoraSmartSpeakerState(
            status = status,
            timestamp = timestamp,
            volume = json.optInt("volume", 50),
            playing = json.optBoolean("playing", false),
            currentTrack = json.optString("currentTrack", null)
        )
    }

    private fun parseSmartMirrorState(json: JSONObject, status: String, timestamp: Long): LumoraSmartMirrorState {
        val healthDataJson = json.optJSONObject("healthData")
        val healthData = healthDataJson?.let {
            val map = mutableMapOf<String, Any>()
            it.keys().forEach { key ->
                map[key] = it.get(key)
            }
            map
        }

        return LumoraSmartMirrorState(
            status = status,
            timestamp = timestamp,
            brightness = json.optInt("brightness", 100),
            displayMode = json.optString("displayMode", "time"),
            healthData = healthData
        )
    }

    private fun parseThermostatState(json: JSONObject, status: String, timestamp: Long): LumoraThermostatState {
        return LumoraThermostatState(
            status = status,
            timestamp = timestamp,
            currentTemp = json.optInt("currentTemp", 22),
            targetTemp = json.optInt("targetTemp", 22),
            mode = json.optString("mode", "auto"),
            humidity = json.optInt("humidity", 50)
        )
    }

    private fun parseGarageDoorState(json: JSONObject, status: String, timestamp: Long): LumoraGarageDoorState {
        return LumoraGarageDoorState(
            status = status,
            timestamp = timestamp,
            position = json.optInt("position", 0),
            moving = json.optBoolean("moving", false)
        )
    }

    private fun parseSmartPlugState(json: JSONObject, status: String, timestamp: Long): LumoraSmartPlugState {
        return LumoraSmartPlugState(
            status = status,
            timestamp = timestamp,
            powerUsage = json.optDouble("powerUsage", 0.0),
            energyUsage = json.optDouble("energyUsage", 0.0)
        )
    }

    private fun parseRobotVacuumState(json: JSONObject, status: String, timestamp: Long): LumoraRobotVacuumState {
        return LumoraRobotVacuumState(
            status = status,
            timestamp = timestamp,
            cleaning = json.optBoolean("cleaning", false),
            battery = json.optInt("battery", 100),
            mode = json.optString("mode", "auto"),
            area = json.optInt("area", 0)
        )
    }

    private fun parseDoorbellState(json: JSONObject, status: String, timestamp: Long): LumoraDoorbellState {
        return LumoraDoorbellState(
            status = status,
            timestamp = timestamp,
            pressed = json.optBoolean("pressed", false),
            visitorDetected = json.optBoolean("visitorDetected", false),
            battery = json.optInt("battery", 100)
        )
    }

    private fun parseFanState(json: JSONObject, status: String, timestamp: Long): LumoraFanState {
        return LumoraFanState(
            status = status,
            timestamp = timestamp,
            speed = json.optInt("speed", 1),
            oscillating = json.optBoolean("oscillating", false),
            timer = json.optInt("timer", 0)
        )
    }

    private fun parseBlindsState(json: JSONObject, status: String, timestamp: Long): LumoraBlindsState {
        return LumoraBlindsState(
            status = status,
            timestamp = timestamp,
            position = json.optInt("position", 0),
            tiltAngle = json.optInt("tiltAngle", 0)
        )
    }

    private fun parseWindowActuatorState(json: JSONObject, status: String, timestamp: Long): LumoraWindowActuatorState {
        return LumoraWindowActuatorState(
            status = status,
            timestamp = timestamp,
            position = json.optInt("position", 0)
        )
    }

    private fun parseAirMonitorState(json: JSONObject, status: String, timestamp: Long): LumoraAirMonitorState {
        return LumoraAirMonitorState(
            status = status,
            timestamp = timestamp,
            pm25 = json.optInt("pm25", 0),
            co2 = json.optInt("co2", 400),
            voc = json.optInt("voc", 0),
            temp = json.optInt("temp", 22),
            humidity = json.optInt("humidity", 50)
        )
    }

    private fun parseGenericState(json: JSONObject, status: String, timestamp: Long): LumoraGenericDeviceState {
        val properties = mutableMapOf<String, Any>()
        json.keys().forEach { key ->
            if (key != "status" && key != "timestamp") {
                properties[key] = json.get(key)
            }
        }

        return LumoraGenericDeviceState(
            status = status,
            timestamp = timestamp,
            properties = properties
        )
    }
}
