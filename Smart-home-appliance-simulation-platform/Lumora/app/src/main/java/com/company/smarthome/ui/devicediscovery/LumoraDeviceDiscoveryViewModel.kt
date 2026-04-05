package com.company.smarthome.ui.devicediscovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.smarthome.core.data.local.dao.LumoraDeviceDao
import com.company.smarthome.core.data.local.entity.LumoraDeviceEntity
import com.company.smarthome.core.logging.LumoraLogger
import com.company.smarthome.core.network.LumoraApiService
import com.company.smarthome.iot.device.LumoraDeviceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for device discovery screen
 * 
 * Handles discovering available devices from the simulator platform
 * and adding them to the user's device list.
 */
@HiltViewModel
class LumoraDeviceDiscoveryViewModel @Inject constructor(
    private val apiService: LumoraApiService,
    private val deviceManager: LumoraDeviceManager,
    private val deviceDao: LumoraDeviceDao,
    private val logger: LumoraLogger
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<DeviceDiscoveryUiState>(DeviceDiscoveryUiState.Loading)
    val uiState: StateFlow<DeviceDiscoveryUiState> = _uiState.asStateFlow()
    
    init {
        discoverDevices()
    }
    
    /**
     * Discover available devices from the simulator platform
     */
    fun discoverDevices() {
        viewModelScope.launch {
            try {
                _uiState.value = DeviceDiscoveryUiState.Loading
                logger.d("Starting device discovery...")
                
                // Call REST API to get discoverable devices
                val response = apiService.getDiscoverableDevices()
                
                // Extract data to local variable for smart cast
                val responseData = response.data
                
                if (response.code == 200 && responseData != null) {
                    val devices = responseData.map { apiDevice ->
                        DiscoverableDevice(
                            id = apiDevice.id,
                            name = apiDevice.name,
                            type = apiDevice.type,
                            position = apiDevice.position?.let { "${it.x},${it.y}" },
                            properties = apiDevice.properties,
                            isRunning = apiDevice.isRunning
                        )
                    }
                    
                    _uiState.value = DeviceDiscoveryUiState.Success(devices)
                    logger.i("Device discovery completed, found ${devices.size} devices")
                } else {
                    _uiState.value = DeviceDiscoveryUiState.Error(
                        response.message ?: "Failed to get devices"
                    )
                    logger.w("Device discovery failed: ${response.message}")
                }
            } catch (e: Exception) {
                logger.e(e, "Device discovery failed")
                _uiState.value = DeviceDiscoveryUiState.Error(
                    e.message ?: "Network error"
                )
            }
        }
    }
    
    /**
     * Add a discovered device to the user's device list
     */
    fun addDevice(device: DiscoverableDevice) {
        viewModelScope.launch {
            try {
                logger.d("Adding device: ${device.id}")
                
                // Call REST API to add device
                val response = apiService.addDeviceToUser(device.id)
                
                if (response.code == 200) {
                    logger.i("Device added successfully: ${device.id}")
                    
                    // Save device to local database
                    val deviceEntity = LumoraDeviceEntity(
                        id = device.id,
                        name = device.name,
                        type = device.type,
                        room = device.position,
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                    deviceDao.insertDevice(deviceEntity)
                    logger.i("Device saved to database: ${device.id}")
                    
                    // Start device simulator
                    try {
                        apiService.startSimulator(device.id)
                        logger.i("Device simulator started: ${device.id}")
                    } catch (e: Exception) {
                        logger.w(e, "Failed to start simulator for: ${device.id}")
                    }
                    
                    // Subscribe to device MQTT topics
                    // TODO: Implement MQTT subscription
                    
                    // Refresh device list to remove added device
                    discoverDevices()
                } else {
                    logger.w("Failed to add device: ${response.message}")
                }
            } catch (e: Exception) {
                logger.e(e, "Failed to add device: ${device.id}")
            }
        }
    }
}

/**
 * UI state for device discovery screen
 */
sealed class DeviceDiscoveryUiState {
    object Loading : DeviceDiscoveryUiState()
    data class Success(val devices: List<DiscoverableDevice>) : DeviceDiscoveryUiState()
    data class Error(val message: String) : DeviceDiscoveryUiState()
}

/**
 * Represents a discoverable device from the simulator platform
 */
data class DiscoverableDevice(
    val id: String,
    val name: String,
    val type: String,
    val position: String?,
    val properties: Map<String, Any>?,
    val isRunning: Boolean
)
