package com.company.smarthome.iot.state

import com.company.smarthome.iot.device.LumoraDeviceState
import kotlinx.coroutines.flow.Flow

/**
 * Interface for managing device state storage and observation
 *
 * Provides methods for observing device states, updating states from MQTT messages,
 * and persisting states to local database.
 *
 * **Validates: Requirements 6.1, 6.2, 6.4**
 */
interface LumoraStateStore {
    /**
     * Observe the state of a specific device
     *
     * @param deviceId The unique identifier of the device
     * @return Flow emitting state updates for the device, or null if device not found
     */
    fun observeDeviceState(deviceId: String): Flow<LumoraDeviceState?>

    /**
     * Observe all device states
     *
     * @return Flow emitting a map of device IDs to their current states
     */
    fun observeAllDeviceStates(): Flow<Map<String, LumoraDeviceState>>

    /**
     * Update the state of a specific device
     *
     * This method updates both the in-memory cache and persists to local database.
     *
     * @param deviceId The unique identifier of the device
     * @param state The new state for the device
     */
    suspend fun updateDeviceState(deviceId: String, state: LumoraDeviceState)

    /**
     * Get the current state of a specific device
     *
     * @param deviceId The unique identifier of the device
     * @return The current state, or null if device not found
     */
    suspend fun getDeviceState(deviceId: String): LumoraDeviceState?

    /**
     * Clear all cached states
     *
     * This method clears the in-memory cache but does not affect persisted data.
     */
    suspend fun clearCache()
}
