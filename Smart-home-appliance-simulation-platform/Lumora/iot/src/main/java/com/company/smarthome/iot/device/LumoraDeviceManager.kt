package com.company.smarthome.iot.device

import com.company.smarthome.iot.command.LumoraDeviceCommand
import kotlinx.coroutines.flow.Flow

interface LumoraDeviceManager {
    fun observeDevices(): Flow<List<LumoraBaseDevice>>
    fun observeDevice(deviceId: String): Flow<LumoraBaseDevice?>
    suspend fun sendCommand(command: LumoraDeviceCommand): Result<Unit>
    suspend fun refreshDevices()
    suspend fun addDevice(deviceId: String): Result<LumoraBaseDevice>
    suspend fun removeDevice(deviceId: String): Result<Unit>
}
