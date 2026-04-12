# IoT Command System

## Overview

The command system provides a unified interface for sending control commands to smart home devices. Commands are queued and executed sequentially to prevent race conditions and ensure reliable device control.

## Architecture

```
┌─────────────────┐
│  Feature Layer  │
│   (ViewModel)   │
└────────┬────────┘
         │ sendCommand()
         ▼
┌─────────────────────┐
│ LumoraCommandSender │
│    (Interface)      │
└────────┬────────────┘
         │
         ▼
┌──────────────────────────┐
│ LumoraCommandSenderImpl  │
│  - Command Queue         │
│  - Serialization         │
│  - MQTT Publishing       │
└────────┬─────────────────┘
         │
         ▼
┌─────────────────┐
│ LumoraMqttClient│
└─────────────────┘
```

## Components

### LumoraDeviceCommand

Sealed class representing all possible device commands:

- **TurnOn**: Turn on a device
- **TurnOff**: Turn off a device
- **SetBrightness**: Set brightness for light devices (0-100)
- **SetTemperature**: Set temperature for AC/heater devices
- **SetPosition**: Set position for curtain/blind devices (0-100)
- **SetMode**: Set mode for devices (e.g., "cool", "heat", "fan")
- **CustomCommand**: Flexible command with arbitrary parameters

### LumoraCommandSender

Interface for sending commands with the following features:

- **Sequential Execution**: Commands are queued and executed one at a time
- **Status Feedback**: Provides real-time status updates (QUEUED, EXECUTING, SUCCESS, FAILED)
- **Thread-Safe**: Uses Kotlin Channels for safe concurrent access
- **MQTT Integration**: Publishes commands to `smart/home/control/{deviceId}` topic

### LumoraCommandSenderImpl

Implementation details:

- Uses `Channel<QueuedCommand>` for command queue
- Processes commands in a dedicated coroutine
- Serializes commands to JSON format
- Publishes via MQTT with QoS 1
- Emits status updates via SharedFlow

## Usage

### Sending Commands

```kotlin
@Inject
lateinit var commandSender: LumoraCommandSender

// Turn on a light
val command = LumoraDeviceCommand.TurnOn(deviceId = "light_001")
val result = commandSender.sendCommand(command)

// Set brightness
val brightnessCommand = LumoraDeviceCommand.SetBrightness(
    deviceId = "light_001",
    brightness = 75
)
commandSender.sendCommand(brightnessCommand)

// Set AC temperature
val tempCommand = LumoraDeviceCommand.SetTemperature(
    deviceId = "ac_001",
    temperature = 24
)
commandSender.sendCommand(tempCommand)

// Custom command
val customCommand = LumoraDeviceCommand.CustomCommand(
    deviceId = "device_001",
    command = "set_color",
    parameters = mapOf(
        "color" to "#FF5733",
        "transition" to 500
    )
)
commandSender.sendCommand(customCommand)
```

### Observing Command Status

```kotlin
viewModelScope.launch {
    commandSender.observeCommandStatus().collect { statusUpdate ->
        when (statusUpdate.status) {
            LumoraCommandStatus.QUEUED -> {
                // Show queued indicator
            }
            LumoraCommandStatus.EXECUTING -> {
                // Show loading indicator
            }
            LumoraCommandStatus.SUCCESS -> {
                // Hide loading, show success
            }
            LumoraCommandStatus.FAILED -> {
                // Show error message
                showError(statusUpdate.message ?: "Command failed")
            }
        }
    }
}
```

## Command Serialization Format

Commands are serialized to JSON matching the backend platform format:

### Turn On/Off

```json
{
  "command": "turn_on",
  "deviceId": "light_001",
  "timestamp": 1234567890
}
```

### Set Value Commands

```json
{
  "command": "set_value",
  "deviceId": "light_001",
  "timestamp": 1234567890,
  "parameters": {
    "brightness": 75
  }
}
```

### Custom Commands

```json
{
  "command": "set_color",
  "deviceId": "light_001",
  "timestamp": 1234567890,
  "parameters": {
    "color": "#FF5733",
    "transition": 500
  }
}
```

## MQTT Topics

Commands are published to:
```
smart/home/control/{deviceId}
```

For example:
- `smart/home/control/light_001`
- `smart/home/control/ac_001`
- `smart/home/control/curtain_001`

## Thread Safety

The command sender is thread-safe and can be called from multiple coroutines simultaneously. Commands are automatically queued and executed sequentially to prevent race conditions.

## Error Handling

Errors during command execution are:
1. Logged via LumoraLogger
2. Emitted as FAILED status updates
3. Returned as Result.failure() from sendCommand()

Common errors:
- MQTT connection lost
- Serialization failure
- Device offline
- Invalid command parameters

## Testing

See `LumoraCommandSenderTest` for unit tests and property-based tests:
- Property 6: Command serialization round-trip consistency
- Property 7: Command queue sequential execution
- Property 8: Command execution status feedback

## Requirements Traceability

- **Requirement 5.1**: LumoraDeviceCommand sealed class
- **Requirement 5.2**: Concrete command classes
- **Requirement 5.3**: Command serialization to MQTT format
- **Requirement 5.4**: Command queue implementation
- **Requirement 5.5**: Sequential command execution
- **Requirement 5.6**: Command execution status feedback
