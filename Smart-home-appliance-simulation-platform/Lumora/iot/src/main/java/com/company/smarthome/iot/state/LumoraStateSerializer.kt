package com.company.smarthome.iot.state

import com.company.smarthome.iot.device.*
import org.json.JSONObject

/**
 * Utility class for serializing device states to JSON
 *
 * Converts typed LumoraDeviceState objects into JSON strings for storage and transmission.
 */
object LumoraStateSerializer {
    /**
     * Serialize a LumoraDeviceState object to JSON string
     *
     * @param state The device state to serialize
     * @return JSON string representation of the state
     */
    fun serializeState(state: LumoraDeviceState): String {
        val json = JSONObject()
        json.put("status", state.status)
        json.put("timestamp", state.timestamp)

        when (state) {
            is LumoraLightState -> {
                json.put("brightness", state.brightness)
            }
            is LumoraCeilingLightState -> {
                json.put("brightness", state.brightness)
                json.put("colorTemp", state.colorTemp)
                state.color?.let { json.put("color", it) }
            }
            is LumoraLightStripState -> {
                json.put("brightness", state.brightness)
                json.put("color", state.color)
                json.put("effect", state.effect)
            }
            is LumoraDeskLampState -> {
                json.put("brightness", state.brightness)
                json.put("colorTemp", state.colorTemp)
            }
            is LumoraCurtainState -> {
                json.put("position", state.position)
            }
            is LumoraAirConditionerState -> {
                json.put("temp", state.temp)
                json.put("mode", state.mode)
                json.put("fanSpeed", state.fanSpeed)
                json.put("swing", state.swing)
            }
            is LumoraAirPurifierState -> {
                json.put("pm25", state.pm25)
                json.put("filterLife", state.filterLife)
                json.put("mode", state.mode)
            }
            is LumoraHumidifierState -> {
                json.put("humidity", state.humidity)
                json.put("waterLevel", state.waterLevel)
                json.put("mode", state.mode)
            }
            is LumoraHeaterState -> {
                json.put("temp", state.temp)
                json.put("timer", state.timer)
            }
            is LumoraSmartLockState -> {
                json.put("locked", state.locked)
                json.put("battery", state.battery)
            }
            is LumoraCameraState -> {
                json.put("recording", state.recording)
                json.put("nightVision", state.nightVision)
                json.put("pan", state.pan)
                json.put("tilt", state.tilt)
            }
            is LumoraSmokeDetectorState -> {
                json.put("smokeLevel", state.smokeLevel)
                json.put("battery", state.battery)
                json.put("alarm", state.alarm)
            }
            is LumoraMotionSensorState -> {
                json.put("motionDetected", state.motionDetected)
                json.put("lightLevel", state.lightLevel)
                json.put("battery", state.battery)
            }
            is LumoraWaterLeakSensorState -> {
                json.put("leakDetected", state.leakDetected)
                json.put("battery", state.battery)
            }
            is LumoraDoorSensorState -> {
                json.put("open", state.open)
                json.put("battery", state.battery)
            }
            is LumoraRefrigeratorState -> {
                json.put("fridgeTemp", state.fridgeTemp)
                json.put("freezerTemp", state.freezerTemp)
                json.put("energyUsage", state.energyUsage)
                json.put("ecoMode", state.ecoMode)
            }
            is LumoraWaterHeaterState -> {
                json.put("temp", state.temp)
                json.put("targetTemp", state.targetTemp)
                json.put("availableShowers", state.availableShowers)
            }
            is LumoraWashingMachineState -> {
                json.put("mode", state.mode)
                json.put("progress", state.progress)
                json.put("stage", state.stage)
                json.put("timeRemaining", state.timeRemaining)
            }
            is LumoraCoffeeMakerState -> {
                json.put("coffeeType", state.coffeeType)
                json.put("brewing", state.brewing)
                json.put("waterLevel", state.waterLevel)
                json.put("beansLevel", state.beansLevel)
            }
            is LumoraSmartToiletState -> {
                json.put("seatTemp", state.seatTemp)
                json.put("drying", state.drying)
                json.put("deodorizing", state.deodorizing)
                json.put("autoFlush", state.autoFlush)
            }
            is LumoraSmartTVState -> {
                json.put("volume", state.volume)
                json.put("muted", state.muted)
                json.put("inputSource", state.inputSource)
                state.currentApp?.let { json.put("currentApp", it) }
            }
            is LumoraSmartSpeakerState -> {
                json.put("volume", state.volume)
                json.put("playing", state.playing)
                state.currentTrack?.let { json.put("currentTrack", it) }
            }
            is LumoraSmartMirrorState -> {
                json.put("brightness", state.brightness)
                json.put("displayMode", state.displayMode)
                state.healthData?.let {
                    val healthJson = JSONObject()
                    it.forEach { (key, value) ->
                        healthJson.put(key, value)
                    }
                    json.put("healthData", healthJson)
                }
            }
            is LumoraThermostatState -> {
                json.put("currentTemp", state.currentTemp)
                json.put("targetTemp", state.targetTemp)
                json.put("mode", state.mode)
                json.put("humidity", state.humidity)
            }
            is LumoraGarageDoorState -> {
                json.put("position", state.position)
                json.put("moving", state.moving)
            }
            is LumoraSmartPlugState -> {
                json.put("powerUsage", state.powerUsage)
                json.put("energyUsage", state.energyUsage)
            }
            is LumoraRobotVacuumState -> {
                json.put("cleaning", state.cleaning)
                json.put("battery", state.battery)
                json.put("mode", state.mode)
                json.put("area", state.area)
            }
            is LumoraDoorbellState -> {
                json.put("pressed", state.pressed)
                json.put("visitorDetected", state.visitorDetected)
                json.put("battery", state.battery)
            }
            is LumoraFanState -> {
                json.put("speed", state.speed)
                json.put("oscillating", state.oscillating)
                json.put("timer", state.timer)
            }
            is LumoraBlindsState -> {
                json.put("position", state.position)
                json.put("tiltAngle", state.tiltAngle)
            }
            is LumoraWindowActuatorState -> {
                json.put("position", state.position)
            }
            is LumoraAirMonitorState -> {
                json.put("pm25", state.pm25)
                json.put("co2", state.co2)
                json.put("voc", state.voc)
                json.put("temp", state.temp)
                json.put("humidity", state.humidity)
            }
            is LumoraGenericDeviceState -> {
                state.properties.forEach { (key, value) ->
                    json.put(key, value)
                }
            }
        }

        return json.toString()
    }
}
