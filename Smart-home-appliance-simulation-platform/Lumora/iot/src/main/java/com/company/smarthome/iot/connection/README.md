# Connection Module

## Overview

The Connection module manages MQTT connection lifecycle with automatic reconnection using exponential backoff strategy. It provides a high-level interface for connecting, disconnecting, and monitoring connection status.

## Components

### LumoraConnectionManager

Interface for managing MQTT connection lifecycle.

**Key Features:**
- Connection and disconnection management
- Connection status observation via Flow
- Automatic reconnection with exponential backoff
- Reconnection attempt limiting (max 5 attempts)

### LumoraConnectionManagerImpl

Implementation of `LumoraConnectionManager` that:
- Uses `LumoraMqttClient` for actual MQTT operations
- Retrieves broker URL from `LumoraPreferences`
- Generates unique client IDs using UUID
- Implements exponential backoff: 2^n seconds (1s, 2s, 4s, 8s, 16s)
- Limits reconnection attempts to 5 before requiring user action

## Usage

```kotlin
@Inject
lateinit var connectionManager: LumoraConnectionManager

// Connect to broker
lifecycleScope.launch {
    try {
        connectionManager.connect()
    } catch (e: IllegalStateException) {
        // Broker URL not configured
    }
}

// Observe connection status
lifecycleScope.launch {
    connectionManager.observeConnectionStatus().collect { status ->
        when (status) {
            LumoraConnectionStatus.CONNECTED -> {
                // Handle connected state
            }
            LumoraConnectionStatus.DISCONNECTED -> {
                // Handle disconnected state
                // Optionally trigger reconnection
                connectionManager.reconnectWithBackoff()
            }
            LumoraConnectionStatus.CONNECTING -> {
                // Show connecting indicator
            }
            LumoraConnectionStatus.ERROR -> {
                // Handle error state
            }
        }
    }
}

// Disconnect
lifecycleScope.launch {
    connectionManager.disconnect()
}
```

## Reconnection Strategy

The reconnection strategy implements exponential backoff with the following characteristics:

1. **Exponential Backoff**: Delay between attempts grows exponentially (2^n seconds)
   - Attempt 1: 1 second delay
   - Attempt 2: 2 seconds delay
   - Attempt 3: 4 seconds delay
   - Attempt 4: 8 seconds delay
   - Attempt 5: 16 seconds delay

2. **Maximum Attempts**: Limited to 5 reconnection attempts
   - After 5 failed attempts, automatic reconnection stops
   - User action is required to retry

3. **Reset on Success**: Reconnection counter resets to 0 on successful connection

## Requirements Validation

- **Requirement 4.5**: MQTT connection lost triggers automatic reconnection
- **Requirement 15.1**: Connection status indicator displayed via Flow
- **Requirement 15.2**: Exponential backoff reconnection strategy
- **Requirement 15.3**: Maximum 5 reconnection attempts before user action

## Thread Safety

All public methods are synchronized to ensure thread-safe operation in concurrent environments.

## Error Handling

- **IllegalStateException**: Thrown when broker URL is not configured
- **Exception**: Logged and propagated for connection/disconnection failures
- Reconnection failures are logged but don't throw exceptions (graceful degradation)
