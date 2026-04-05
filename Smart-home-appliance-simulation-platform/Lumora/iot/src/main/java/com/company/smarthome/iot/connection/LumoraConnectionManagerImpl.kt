package com.company.smarthome.iot.connection

import com.company.smarthome.core.data.preferences.LumoraPreferences
import com.company.smarthome.core.logging.LumoraLogger
import com.company.smarthome.iot.device.LumoraConnectionStatus
import com.company.smarthome.iot.protocol.mqtt.LumoraMqttClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow

/**
 * Implementation of LumoraConnectionManager
 *
 * Manages MQTT connection lifecycle with automatic reconnection using exponential backoff.
 * Implements requirements 4.5, 15.1, 15.2, and 15.3.
 *
 * @property mqttClient The MQTT client for broker communication
 * @property preferences DataStore preferences for configuration
 * @property logger Logger instance for debugging
 */
@Singleton
class LumoraConnectionManagerImpl @Inject constructor(
    private val mqttClient: LumoraMqttClient,
    private val preferences: LumoraPreferences,
    private val logger: LumoraLogger
) : LumoraConnectionManager {

    // Reconnection state
    private var reconnectionAttempts = 0
    private val maxReconnectionAttempts = 5

    // Synchronization lock
    private val lock = Any()

    override fun observeConnectionStatus(): Flow<LumoraConnectionStatus> {
        return mqttClient.observeConnectionStatus()
    }

    override suspend fun connect() {
        // Get broker URL from preferences (outside synchronized block)
        val brokerUrl = preferences.mqttBrokerUrl.first()
            ?: throw IllegalStateException("MQTT broker URL not configured")

        synchronized(lock) {
            try {
                logger.d("Initiating connection to MQTT broker")

                // Generate unique client ID
                val clientId = "lumora_${UUID.randomUUID()}"

                logger.i("Connecting with clientId: $clientId to broker: $brokerUrl")

                // Connect to broker
                mqttClient.connect(
                    brokerUrl = brokerUrl,
                    clientId = clientId,
                    username = "lumora",
                    password = "123456"
                )

                // Reset reconnection attempts on successful connection
                resetReconnectionAttempts()

            } catch (e: Exception) {
                logger.e(e, "Failed to connect to MQTT broker")
                throw e
            }
        }
    }

    override suspend fun disconnect() {
        synchronized(lock) {
            try {
                logger.d("Disconnecting from MQTT broker")

                // Reset reconnection attempts to stop any ongoing reconnection
                resetReconnectionAttempts()

                // Disconnect from broker
                mqttClient.disconnect()

                logger.i("Successfully disconnected from MQTT broker")

            } catch (e: Exception) {
                logger.e(e, "Failed to disconnect from MQTT broker")
                throw e
            }
        }
    }

    override fun isConnected(): Boolean {
        return mqttClient.isConnected()
    }

    override suspend fun reconnectWithBackoff() {
        // Check if we've exceeded max reconnection attempts
        val currentAttempts = synchronized(lock) { reconnectionAttempts }
        
        if (currentAttempts >= maxReconnectionAttempts) {
            logger.w(
                "Maximum reconnection attempts ($maxReconnectionAttempts) reached. " +
                        "User action required."
            )
            return
        }

        // Calculate exponential backoff delay: 2^n seconds
        val delaySeconds = 2.0.pow(currentAttempts).toLong()
        val delayMs = delaySeconds * 1000

        logger.i(
            "Reconnection attempt ${currentAttempts + 1}/$maxReconnectionAttempts " +
                    "after ${delaySeconds}s delay"
        )

        try {
            // Wait for exponential backoff delay
            delay(delayMs)

            // Increment attempt counter before trying
            synchronized(lock) { reconnectionAttempts++ }

            // Attempt to reconnect
            connect()

            logger.i("Reconnection successful")

        } catch (e: Exception) {
            val attempts = synchronized(lock) { reconnectionAttempts }
            logger.e(
                e,
                "Reconnection attempt $attempts/$maxReconnectionAttempts failed"
            )

            // If we haven't reached max attempts, try again
            if (attempts < maxReconnectionAttempts) {
                reconnectWithBackoff()
            } else {
                logger.e(
                    "All reconnection attempts exhausted. User action required."
                )
            }
        }
    }

    override fun resetReconnectionAttempts() {
        synchronized(lock) {
            logger.d("Resetting reconnection attempts counter")
            reconnectionAttempts = 0
        }
    }

    companion object {
        private const val TAG = "LumoraConnectionManager"
    }
}
