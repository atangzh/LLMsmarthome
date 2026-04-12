package com.company.smarthome.ui.devicecontrol

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.smarthome.core.data.local.dao.LumoraDeviceDao
import com.company.smarthome.core.data.local.entity.LumoraDeviceEntity
import com.company.smarthome.core.logging.LumoraLogger
import com.company.smarthome.core.network.LumoraApiService
import com.company.smarthome.iot.command.LumoraDeviceCommand
import com.company.smarthome.iot.device.LumoraDeviceManager
import com.company.smarthome.iot.protocol.LumoraSimulatorAdapter
import com.google.gson.Gson
import com.google.gson.JsonObject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LumoraDeviceControlViewModel @Inject constructor(
    private val deviceManager: LumoraDeviceManager,
    private val deviceDao: LumoraDeviceDao,
    private val apiService: LumoraApiService,
    private val simulatorAdapter: LumoraSimulatorAdapter,
    private val logger: LumoraLogger,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val deviceId: String = savedStateHandle.get<String>("deviceId") ?: ""
    
    private val _deviceEntity = MutableStateFlow<LumoraDeviceEntity?>(null)
    val deviceEntity: StateFlow<LumoraDeviceEntity?> = _deviceEntity.asStateFlow()
    
    private val _deviceState = MutableStateFlow<Map<String, Any>>(emptyMap())
    val deviceState: StateFlow<Map<String, Any>> = _deviceState.asStateFlow()
    
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    fun clearError() {
        _errorMessage.value = null
    }
    
    init {
        loadDevice()
    }
    
    private fun loadDevice() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                logger.d("Loading device: $deviceId")
                
                // Load device from database
                val entity = deviceDao.getDevice(deviceId)
                if (entity != null) {
                    _deviceEntity.value = entity
                    logger.i("Device loaded from database: ${entity.name}")
                    
                    // Try to get device state from API
                    try {
                        val response = apiService.getDeviceStatus(deviceId)
                        if (response.code == 200 && response.data != null) {
                            @Suppress("UNCHECKED_CAST")
                            val dataMap = response.data as Map<String, Any>
                            
                            // If the simulator is not running on the backend
                            if (dataMap.containsKey("error")) {
                                logger.w("Simulator not running: ${dataMap["error"]}, attempting to start...")
                                try {
                                    apiService.startSimulator(deviceId)
                                    // Retry getting status after starting
                                    kotlinx.coroutines.delay(1000)
                                    val retryResponse = apiService.getDeviceStatus(deviceId)
                                    if (retryResponse.code == 200 && retryResponse.data != null) {
                                        _deviceState.value = retryResponse.data as Map<String, Any>
                                    } else {
                                        _deviceState.value = mapOf("status" to "off")
                                    }
                                } catch (e: Exception) {
                                    logger.e(e, "Failed to auto-start simulator")
                                    _deviceState.value = mapOf("status" to "off")
                                }
                            } else {
                                _deviceState.value = dataMap
                                logger.i("Device state loaded from API: ${response.data}")
                            }
                        } else {
                            logger.w("Failed to load device state: ${response.message}")
                            _deviceState.value = mapOf("status" to "off")
                        }
                    } catch (e: Throwable) {
                        logger.w(e, "Failed to load device state from API")
                        // Use default state
                        _deviceState.value = mapOf("status" to "off")
                    }
                } else {
                    logger.w("Device not found in database: $deviceId")
                }
            } catch (e: Throwable) {
                logger.e(e, "Failed to load device")
                _errorMessage.value = "无法加载设备信息: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun sendCommand(command: LumoraDeviceCommand) {
        viewModelScope.launch {
            try {
                logger.d("Sending command via API: $command to device: $deviceId")
                
                // Use adapter to format command
                val jsonString = simulatorAdapter.convertToSimulatorFormat(command)
                val jsonObject = Gson().fromJson(jsonString, JsonObject::class.java)
                
                val cmd = jsonObject.get("cmd").asString
                val paramsObj = jsonObject.getAsJsonObject("params")
                
                // Convert to DTO expected by API
                val paramsMap = mutableMapOf<String, com.google.gson.JsonElement>()
                paramsObj.entrySet().forEach { (key, value) ->
                    paramsMap[key] = value
                }
                
                val commandDto = com.company.smarthome.core.network.dto.LumoraCommandDto(
                    cmd = cmd,
                    params = paramsMap
                )
                
                logger.d("Sending command DTO: $commandDto")
                val response = apiService.sendCommand(deviceId, commandDto)
                
                if (response.code == 200 && response.data != null) {
                    @Suppress("UNCHECKED_CAST")
                    val resultData = response.data as Map<String, Any>
                    
                    // Backend returns internal code/msg if command fails at simulator level (e.g. simulator not running)
                    if (resultData.containsKey("code") && (resultData["code"] as? Number)?.toInt() != 200) {
                        logger.w("Command failed internally at backend: ${resultData["msg"]}")
                        
                        // Let's try to ensure simulator is running if it reports it's not
                        if (resultData["msg"]?.toString()?.contains("未运行") == true) {
                            logger.i("Attempting to auto-start simulator before retrying")
                            apiService.startSimulator(deviceId)
                            // We don't retry the command automatically to avoid loops, let the next loadDevice show the active state
                        }
                    } else {
                        logger.i("Command sent successfully, result: ${response.data}")
                        _deviceState.value = resultData
                    }
                } else {
                    logger.w("Command HTTP request failed: ${response.message}")
                }
                
                // Reload device state after a short delay
                kotlinx.coroutines.delay(500)
                loadDevice()
            } catch (e: Throwable) {
                logger.e(e, "Failed to send command: ${e.message}")
                _errorMessage.value = "指令发送失败: ${e.message ?: "网络或驱动错误"}\n请检查 Settings 内是否已配置正确的 IP！"
            }
        }
    }
    
    fun turnOn() {
        sendCommand(LumoraDeviceCommand.TurnOn(deviceId))
    }
    
    fun turnOff() {
        sendCommand(LumoraDeviceCommand.TurnOff(deviceId))
    }
    
    fun setBrightness(brightness: Int) {
        sendCommand(LumoraDeviceCommand.SetBrightness(deviceId, brightness))
    }
    
    fun setTemperature(temp: Int) {
        // Find current temp to calculate delta
        val currentState = _deviceState.value
        val currentTemp = (currentState["temp"] as? Number)?.toInt() ?: 25
        val delta = temp - currentTemp
        
        sendCommand(LumoraDeviceCommand.CustomCommand(
            deviceId = deviceId,
            command = "adjust_temp",
            parameters = mapOf("delta" to delta)
        ))
    }
}
