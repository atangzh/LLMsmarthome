package com.company.smarthome.iot.command

import com.company.smarthome.core.logging.LumoraLogger
import com.company.smarthome.iot.protocol.LumoraSimulatorAdapter
import com.company.smarthome.iot.protocol.mqtt.LumoraMqttClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of LumoraCommandSender
 *
 * Uses a Channel-based queue to ensure sequential command execution.
 * Commands are serialized to JSON and published via MQTT to the control topic.
 *
 * Requirements: 5.3, 5.4, 5.5, 5.6
 */
@Singleton
class LumoraCommandSenderImpl @Inject constructor(
    private val mqttClient: LumoraMqttClient,
    private val simulatorAdapter: LumoraSimulatorAdapter,
    private val logger: LumoraLogger
) : LumoraCommandSender {

    private val commandQueue = Channel<QueuedCommand>(Channel.UNLIMITED)
    private val statusFlow = MutableSharedFlow<LumoraCommandStatusUpdate>(replay = 10)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        startCommandProcessor()
    }

    /**
     * Start the command processor coroutine
     * Processes commands from the queue sequentially
     */
    private fun startCommandProcessor() {
        scope.launch {
            commandQueue.consumeAsFlow().collect { queuedCommand ->
                processCommand(queuedCommand)
            }
        }
    }

    override suspend fun sendCommand(command: LumoraDeviceCommand): Result<LumoraCommandStatus> {
        return try {
            val commandId = UUID.randomUUID().toString()
            val queuedCommand = QueuedCommand(commandId, command)
            
            // Add to queue
            commandQueue.send(queuedCommand)
            
            // Emit queued status
            emitStatus(
                commandId = commandId,
                deviceId = command.deviceId,
                status = LumoraCommandStatus.QUEUED,
                message = "Command queued for execution"
            )
            
            logger.d("Command queued: $commandId for device ${command.deviceId}")
            Result.success(LumoraCommandStatus.QUEUED)
        } catch (e: Exception) {
            logger.e(e, "Failed to queue command")
            Result.failure(e)
        }
    }

    override fun observeCommandStatus(): Flow<LumoraCommandStatusUpdate> {
        return statusFlow.asSharedFlow()
    }

    /**
     * Process a single command from the queue
     */
    private suspend fun processCommand(queuedCommand: QueuedCommand) {
        val (commandId, command) = queuedCommand
        
        try {
            // Emit executing status
            emitStatus(
                commandId = commandId,
                deviceId = command.deviceId,
                status = LumoraCommandStatus.EXECUTING,
                message = "Executing command"
            )
            
            // Serialize command to JSON
            val payload = serializeCommand(command)
            
            // Publish to MQTT
            val topic = "smart/home/control/${command.deviceId}"
            mqttClient.publish(topic, payload, qos = 1)
            
            // Emit success status
            emitStatus(
                commandId = commandId,
                deviceId = command.deviceId,
                status = LumoraCommandStatus.SUCCESS,
                message = "Command executed successfully"
            )
            
            logger.i("Command executed: $commandId for device ${command.deviceId}")
        } catch (e: Exception) {
            // Emit failed status
            emitStatus(
                commandId = commandId,
                deviceId = command.deviceId,
                status = LumoraCommandStatus.FAILED,
                message = "Command execution failed: ${e.message}"
            )
            
            logger.e(e, "Command execution failed: $commandId")
        }
    }

    /**
     * Serialize a command to JSON format
     *
     * Converts the command object to a JSON string that matches the backend platform's
     * expected format.
     */
    private fun serializeCommand(command: LumoraDeviceCommand): String {
        return simulatorAdapter.convertToSimulatorFormat(command)
    }

    /**
     * Emit a command status update
     */
    private suspend fun emitStatus(
        commandId: String,
        deviceId: String,
        status: LumoraCommandStatus,
        message: String? = null
    ) {
        statusFlow.emit(
            LumoraCommandStatusUpdate(
                commandId = commandId,
                deviceId = deviceId,
                status = status,
                message = message
            )
        )
    }

    /**
     * Internal data class to hold queued commands with their IDs
     */
    private data class QueuedCommand(
        val commandId: String,
        val command: LumoraDeviceCommand
    )
}
