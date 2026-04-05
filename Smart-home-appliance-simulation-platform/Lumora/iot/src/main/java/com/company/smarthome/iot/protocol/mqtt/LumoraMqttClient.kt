package com.company.smarthome.iot.protocol.mqtt

import com.company.smarthome.iot.device.LumoraConnectionStatus
import kotlinx.coroutines.flow.Flow

/**
 * Interface for MQTT client operations
 *
 * Provides methods for connecting to MQTT broker, subscribing to topics,
 * publishing messages, and observing connection status and incoming messages.
 */
interface LumoraMqttClient {
    /**
     * Connect to the MQTT broker
     *
     * @param brokerUrl The MQTT broker URL (e.g., "tcp://broker.example.com:1883")
     * @param clientId The unique client identifier
     * @param username Optional username for authentication
     * @param password Optional password for authentication
     */
    fun connect(
        brokerUrl: String,
        clientId: String,
        username: String? = null,
        password: String? = null
    )

    /**
     * Disconnect from the MQTT broker
     */
    fun disconnect()

    /**
     * Subscribe to an MQTT topic
     *
     * @param topic The topic to subscribe to
     * @param qos Quality of Service level (0, 1, or 2)
     */
    fun subscribe(topic: String, qos: Int = 1)

    /**
     * Unsubscribe from an MQTT topic
     *
     * @param topic The topic to unsubscribe from
     */
    fun unsubscribe(topic: String)

    /**
     * Publish a message to an MQTT topic
     *
     * @param topic The topic to publish to
     * @param payload The message payload
     * @param qos Quality of Service level (0, 1, or 2)
     * @param retained Whether the message should be retained by the broker
     */
    fun publish(
        topic: String,
        payload: String,
        qos: Int = 1,
        retained: Boolean = false
    )

    /**
     * Observe incoming MQTT messages
     *
     * @return Flow of incoming messages
     */
    fun observeMessages(): Flow<LumoraMqttMessage>

    /**
     * Observe MQTT connection status
     *
     * @return Flow of connection status updates
     */
    fun observeConnectionStatus(): Flow<LumoraConnectionStatus>

    /**
     * Check if currently connected to the broker
     *
     * @return true if connected, false otherwise
     */
    fun isConnected(): Boolean
}
