# MQTT Protocol Package

This package contains the MQTT client implementation for Lumora smart home device communication.

## Components

### LumoraMqttClient (Interface)
The main interface defining MQTT operations:
- `connect()` - Connect to MQTT broker with authentication
- `disconnect()` - Disconnect from broker
- `subscribe()` - Subscribe to topics with QoS support
- `unsubscribe()` - Unsubscribe from topics
- `publish()` - Publish messages with QoS and retained flag support
- `observeMessages()` - Flow of incoming messages
- `observeConnectionStatus()` - Flow of connection status updates
- `isConnected()` - Check current connection state

### LumoraMqttClientImpl
Thread-safe implementation using Eclipse Paho Android Service:
- Automatic reconnection on connection loss
- Message buffering with SharedFlow (capacity: 100)
- Topic resubscription after reconnection
- Comprehensive logging for debugging
- QoS level validation (0, 1, 2)

### LumoraMqttMessage
Data class representing received MQTT messages:
- `topic` - The MQTT topic
- `payload` - Message content as string
- `timestamp` - Reception timestamp

## Usage Example

```kotlin
@Inject
lateinit var mqttClient: LumoraMqttClient

// Connect to broker
mqttClient.connect(
    brokerUrl = "tcp://broker.example.com:1883",
    clientId = "lumora_${UUID.randomUUID()}",
    username = "user",
    password = "pass"
)

// Observe connection status
lifecycleScope.launch {
    mqttClient.observeConnectionStatus().collect { status ->
        when (status) {
            LumoraConnectionStatus.CONNECTED -> {
                // Subscribe to topics
                mqttClient.subscribe("smart/home/state/#", qos = 1)
            }
            LumoraConnectionStatus.DISCONNECTED -> {
                // Handle disconnection
            }
            else -> {}
        }
    }
}

// Observe incoming messages
lifecycleScope.launch {
    mqttClient.observeMessages().collect { message ->
        logger.d("Received: ${message.topic} - ${message.payload}")
    }
}

// Publish a message
mqttClient.publish(
    topic = "smart/home/control/device123",
    payload = """{"command":"turn_on"}""",
    qos = 1,
    retained = false
)

// Disconnect when done
mqttClient.disconnect()
```

## Thread Safety

All public methods are thread-safe and can be called from any thread. Internal operations use synchronized blocks to ensure consistency.

## QoS Levels

- **QoS 0**: At most once delivery (fire and forget)
- **QoS 1**: At least once delivery (acknowledged)
- **QoS 2**: Exactly once delivery (assured)

## Automatic Reconnection

The client automatically attempts to reconnect when connection is lost. Subscribed topics are automatically resubscribed after successful reconnection.

## Requirements Validation

This implementation validates:
- **Requirement 4.1**: MQTT protocol support as primary communication method
- **Requirement 4.2**: MQTT client with connection, subscription, and publishing capabilities
- **Requirement 4.5**: Automatic reconnection on connection loss
- **Requirement 4.6**: Heartbeat mechanism (via keepAliveInterval = 60s)
