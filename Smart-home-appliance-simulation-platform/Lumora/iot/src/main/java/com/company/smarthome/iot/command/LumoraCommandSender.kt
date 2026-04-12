package com.company.smarthome.iot.command

import kotlinx.coroutines.flow.Flow

/**
 * Interface for sending device commands
 *
 * Provides methods to send commands to devices and observe command execution status.
 * Commands are queued and executed sequentially to prevent race conditions.
 *
 * Requirements: 5.3, 5.4, 5.5, 5.6
 */
interface LumoraCommandSender {
    /**
     * Send a command to a device
     *
     * Commands are queued and executed sequentially. This method returns immediately
     * with a result indicating the command was queued successfully.
     *
     * @param command The device command to send
     * @return Result containing command execution status
     */
    suspend fun sendCommand(command: LumoraDeviceCommand): Result<LumoraCommandStatus>

    /**
     * Observe command execution status
     *
     * @return Flow of command status updates
     */
    fun observeCommandStatus(): Flow<LumoraCommandStatusUpdate>
}

/**
 * Represents the status of a command
 */
enum class LumoraCommandStatus {
    QUEUED,
    EXECUTING,
    SUCCESS,
    FAILED
}

/**
 * Represents a command status update
 */
data class LumoraCommandStatusUpdate(
    val commandId: String,
    val deviceId: String,
    val status: LumoraCommandStatus,
    val message: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
