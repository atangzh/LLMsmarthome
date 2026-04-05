package com.company.smarthome.iot.protocol.mqtt

/**
 * Represents an MQTT message received from the broker
 *
 * @property topic The MQTT topic the message was received on
 * @property payload The message payload as a string
 * @property timestamp The timestamp when the message was received
 */
data class LumoraMqttMessage(
    val topic: String,
    val payload: String,
    val timestamp: Long = System.currentTimeMillis()
)
