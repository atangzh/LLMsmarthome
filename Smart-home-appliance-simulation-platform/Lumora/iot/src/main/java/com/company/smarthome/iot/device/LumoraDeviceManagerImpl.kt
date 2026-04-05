package com.company.smarthome.iot.device

import com.company.smarthome.iot.command.LumoraCommandSender
import com.company.smarthome.iot.command.LumoraDeviceCommand
import com.company.smarthome.iot.connection.LumoraConnectionManager
import com.company.smarthome.iot.state.LumoraStateStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LumoraDeviceManagerImpl @Inject constructor(
    private val commandSender: LumoraCommandSender,
    private val stateStore: LumoraStateStore,
    private val connectionManager: LumoraConnectionManager
) : LumoraDeviceManager {
    
    // 临时模拟设备列表
    private val mockDevices = listOf(
        LumoraLightDevice(
            deviceId = "light_001",
            deviceName = "客厅灯",
            connectionStatus = LumoraConnectionStatus.CONNECTED,
            state = LumoraLightState(
                status = "off",
                timestamp = System.currentTimeMillis(),
                brightness = 50,
                color = "#FFFFFF"
            )
        ),
        LumoraAirConditionerDevice(
            deviceId = "ac_001",
            deviceName = "卧室空调",
            connectionStatus = LumoraConnectionStatus.CONNECTED,
            state = LumoraAirConditionerState(
                status = "off",
                timestamp = System.currentTimeMillis(),
                temp = 25,
                mode = "cool",
                fanSpeed = "medium",
                swing = false
            )
        )
    )
    
    override fun observeDevices(): Flow<List<LumoraBaseDevice>> {
        return combine(
            flowOf(mockDevices),
            stateStore.observeAllDeviceStates(),
            connectionManager.observeConnectionStatus()
        ) { devices, states, connectionStatus ->
            devices.map { device ->
                val updatedState = states[device.deviceId] ?: device.state
                when (device) {
                    is LumoraLightDevice -> device.copy(
                        state = updatedState as? LumoraLightState ?: device.state,
                        connectionStatus = connectionStatus
                    )
                    is LumoraAirConditionerDevice -> device.copy(
                        state = updatedState as? LumoraAirConditionerState ?: device.state,
                        connectionStatus = connectionStatus
                    )
                    else -> device
                }
            }
        }
    }
    
    override fun observeDevice(deviceId: String): Flow<LumoraBaseDevice?> {
        return combine(
            flowOf(mockDevices.find { it.deviceId == deviceId }),
            stateStore.observeDeviceState(deviceId)
        ) { device, state ->
            device?.let {
                val updatedState = state ?: it.state
                when (it) {
                    is LumoraLightDevice -> it.copy(state = updatedState as? LumoraLightState ?: it.state)
                    is LumoraAirConditionerDevice -> it.copy(state = updatedState as? LumoraAirConditionerState ?: it.state)
                    else -> it
                }
            }
        }
    }
    
    override suspend fun sendCommand(command: LumoraDeviceCommand): Result<Unit> {
        return commandSender.sendCommand(command).map { }
    }
    
    override suspend fun refreshDevices() {
        // 在实际实现中,这里会从后端获取设备列表
    }
    
    override suspend fun addDevice(deviceId: String): Result<LumoraBaseDevice> {
        return Result.failure(NotImplementedError("Add device not implemented"))
    }
    
    override suspend fun removeDevice(deviceId: String): Result<Unit> {
        return Result.failure(NotImplementedError("Remove device not implemented"))
    }
}
