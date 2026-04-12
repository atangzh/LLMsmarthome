package com.company.smarthome.iot.connection

import com.company.smarthome.iot.device.LumoraConnectionStatus
import kotlinx.coroutines.flow.Flow

/**
 * Interface for managing MQTT connection lifecycle and reconnection logic
 *
 * Provides methods for connecting, disconnecting, and observing connection status
 * with automatic reconnection using exponential backoff strategy.
 *
 * **验证需求: 4.5, 15.1, 15.2, 15.3**
 */
interface LumoraConnectionManager {
    /**
     * Observe the current connection status
     *
     * @return Flow of connection status updates
     */
    fun observeConnectionStatus(): Flow<LumoraConnectionStatus>

    /**
     * Connect to the MQTT broker
     *
     * Uses broker URL from preferences and generates a unique client ID.
     * Throws IllegalStateException if broker URL is not configured.
     */
    suspend fun connect()

    /**
     * Disconnect from the MQTT broker
     *
     * Stops any ongoing reconnection attempts and cleanly disconnects.
     */
    suspend fun disconnect()

    /**
     * Check if currently connected to the broker
     *
     * @return true if connected, false otherwise
     */
    fun isConnected(): Boolean

    /**
     * Attempt reconnection with exponential backoff strategy
     *
     * Implements exponential backoff (2^n seconds) with a maximum of 5 attempts.
     * After 5 failed attempts, stops automatic reconnection and requires user action.
     *
     * **验证需求: 15.2, 15.3**
     */
    suspend fun reconnectWithBackoff()

    /**
     * Reset reconnection attempt counter
     *
     * Should be called after successful connection to reset the backoff counter.
     */
    fun resetReconnectionAttempts()
}
