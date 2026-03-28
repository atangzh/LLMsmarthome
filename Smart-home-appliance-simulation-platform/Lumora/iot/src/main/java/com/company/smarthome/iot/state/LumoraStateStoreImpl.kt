package com.company.smarthome.iot.state

import com.company.smarthome.core.data.local.dao.LumoraDeviceStateDao
import com.company.smarthome.core.data.local.entity.LumoraDeviceStateEntity
import com.company.smarthome.core.logging.LumoraLogger
import com.company.smarthome.iot.device.LumoraDeviceState
import com.company.smarthome.iot.protocol.mqtt.LumoraMqttClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of LumoraStateStore
 *
 * Manages device state storage with:
 * - In-memory cache using MutableStateFlow for reactive updates
 * - MQTT message listening for real-time state updates
 * - Local database persistence for offline access
 * - Thread-safe operations using Mutex
 *
 * **Validates: Requirements 6.1, 6.2, 6.4**
 */
@Singleton
class LumoraStateStoreImpl @Inject constructor(
    private val stateDao: LumoraDeviceStateDao,
    private val mqttClient: LumoraMqttClient
) : LumoraStateStore {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()

    // In-memory cache of device states
    private val stateCache = MutableStateFlow<Map<String, LumoraDeviceState>>(emptyMap())

    // Map to track device types for parsing
    private val deviceTypeMap = MutableStateFlow<Map<String, String>>(emptyMap())

    init {
        observeMqttMessages()
        loadCachedStates()
    }

    /**
     * Observe MQTT messages and update states accordingly
     */
    private fun observeMqttMessages() {
        scope.launch {
            mqttClient.observeMessages().collect { message ->
                try {
                    // Expected topic format: smart/home/state/{deviceId}
                    if (message.topic.startsWith("smart/home/state/")) {
                        val deviceId = message.topic.substringAfterLast("/")
                        
                        // Get device type from cache
                        val deviceType = deviceTypeMap.value[deviceId]
                        
                        if (deviceType != null) {
                            val state = LumoraStateParser.parseState(deviceType, message.payload)
                            if (state != null) {
                                updateDeviceState(deviceId, state)
                                LumoraLogger.d("Updated state for device $deviceId from MQTT")
                            } else {
                                LumoraLogger.w("Failed to parse state for device $deviceId")
                            }
                        } else {
                            LumoraLogger.w("Unknown device type for device $deviceId")
                        }
                    }
                } catch (e: Exception) {
                    LumoraLogger.e(e, "Error processing MQTT message")
                }
            }
        }
    }

    /**
     * Load cached states from database on initialization
     */
    private fun loadCachedStates() {
        scope.launch {
            try {
                stateDao.getAllStates().collect { entities ->
                    val states = mutableMapOf<String, LumoraDeviceState>()
                    val types = mutableMapOf<String, String>()
                    
                    entities.forEach { entity ->
                        // Extract device type from stateJson to determine how to parse
                        val deviceType = extractDeviceTypeFromJson(entity.stateJson)
                        if (deviceType != null) {
                            types[entity.deviceId] = deviceType
                            val state = LumoraStateParser.parseState(deviceType, entity.stateJson)
                            if (state != null) {
                                states[entity.deviceId] = state
                            }
                        }
                    }
                    
                    mutex.withLock {
                        stateCache.value = states
                        deviceTypeMap.value = types
                    }
                    
                    LumoraLogger.d("Loaded ${states.size} cached states from database")
                }
            } catch (e: Exception) {
                LumoraLogger.e(e, "Error loading cached states")
            }
        }
    }

    /**
     * Extract device type from JSON payload
     * This is a helper method to determine device type from stored JSON
     */
    private fun extractDeviceTypeFromJson(json: String): String? {
        return try {
            val jsonObj = org.json.JSONObject(json)
            jsonObj.optString("deviceType", null)
        } catch (e: Exception) {
            null
        }
    }

    override fun observeDeviceState(deviceId: String): Flow<LumoraDeviceState?> {
        return stateCache.map { it[deviceId] }
    }

    override fun observeAllDeviceStates(): Flow<Map<String, LumoraDeviceState>> {
        return stateCache.asStateFlow()
    }

    override suspend fun updateDeviceState(deviceId: String, state: LumoraDeviceState) {
        try {
            // Update in-memory cache
            mutex.withLock {
                stateCache.value = stateCache.value + (deviceId to state)
            }

            // Persist to database
            val stateJson = LumoraStateSerializer.serializeState(state)
            val entity = LumoraDeviceStateEntity(
                deviceId = deviceId,
                status = state.status,
                stateJson = stateJson,
                timestamp = state.timestamp
            )
            stateDao.insertState(entity)

            LumoraLogger.d("Updated and persisted state for device $deviceId")
        } catch (e: Exception) {
            LumoraLogger.e(e, "Error updating device state for $deviceId")
            throw e
        }
    }

    override suspend fun getDeviceState(deviceId: String): LumoraDeviceState? {
        return stateCache.value[deviceId]
    }

    override suspend fun clearCache() {
        mutex.withLock {
            stateCache.value = emptyMap()
            deviceTypeMap.value = emptyMap()
        }
        LumoraLogger.d("Cleared state cache")
    }

    /**
     * Register a device type for state parsing
     * This should be called when a device is added to the system
     *
     * @param deviceId The unique identifier of the device
     * @param deviceType The type of device (e.g., "ceiling_light", "air_conditioner")
     */
    fun registerDeviceType(deviceId: String, deviceType: String) {
        scope.launch {
            mutex.withLock {
                deviceTypeMap.value = deviceTypeMap.value + (deviceId to deviceType)
            }
            LumoraLogger.d("Registered device type $deviceType for device $deviceId")
        }
    }

    /**
     * Unregister a device type
     * This should be called when a device is removed from the system
     *
     * @param deviceId The unique identifier of the device
     */
    fun unregisterDeviceType(deviceId: String) {
        scope.launch {
            mutex.withLock {
                deviceTypeMap.value = deviceTypeMap.value - deviceId
                stateCache.value = stateCache.value - deviceId
            }
            
            // Also remove from database
            try {
                stateDao.deleteStateById(deviceId)
                LumoraLogger.d("Unregistered device $deviceId")
            } catch (e: Exception) {
                LumoraLogger.e(e, "Error unregistering device $deviceId")
            }
        }
    }
}
