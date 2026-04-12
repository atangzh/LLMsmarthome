# Lumora State Management

This package contains the state management system for Lumora devices.

## Components

### LumoraStateStore
Interface defining the contract for device state storage and observation.

**Key Features:**
- Reactive state observation using Kotlin Flow
- Support for individual device and all devices state queries
- State update and persistence methods

### LumoraStateStoreImpl
Implementation of `LumoraStateStore` with the following capabilities:

**In-Memory Cache:**
- Uses `MutableStateFlow` for reactive state updates
- Thread-safe operations using `Mutex`
- Immediate state access without database queries

**MQTT Integration:**
- Listens to MQTT messages on topic pattern: `smart/home/state/{deviceId}`
- Automatically parses and updates device states from MQTT payloads
- Supports all 35+ device types defined in the system

**Database Persistence:**
- Persists all state updates to Room database
- Loads cached states on initialization
- Enables offline access to last known device states

**Thread Safety:**
- All state mutations are protected by `Mutex`
- Coroutine-based async operations on IO dispatcher
- Safe concurrent access from multiple threads

### LumoraStateParser
Utility for parsing JSON payloads into typed `LumoraDeviceState` objects.

**Supported Device Types:**
- Lighting: ceiling_light, light_strip, desk_lamp
- Climate: air_conditioner, air_purifier, humidifier, heater
- Security: smart_lock, camera, smoke_detector, motion_sensor, water_leak_sensor, door_sensor
- Kitchen: refrigerator, water_heater, washing_machine, coffee_maker, smart_toilet
- Entertainment: smart_tv, smart_speaker, smart_mirror
- And 15+ more device types

**Error Handling:**
- Returns `null` for invalid JSON or unsupported device types
- Uses `LumoraGenericDeviceState` as fallback for unknown types

### LumoraStateSerializer
Utility for serializing `LumoraDeviceState` objects to JSON strings.

**Use Cases:**
- Database persistence
- MQTT message publishing
- State logging and debugging

## Usage Example

```kotlin
@Inject
lateinit var stateStore: LumoraStateStore

// Observe a specific device state
lifecycleScope.launch {
    stateStore.observeDeviceState("device_123").collect { state ->
        when (state) {
            is LumoraCeilingLightState -> {
                // Update UI with light state
                updateBrightness(state.brightness)
                updateColor(state.color)
            }
            is LumoraAirConditionerState -> {
                // Update UI with AC state
                updateTemperature(state.temp)
                updateMode(state.mode)
            }
        }
    }
}

// Observe all device states
lifecycleScope.launch {
    stateStore.observeAllDeviceStates().collect { states ->
        // Update device list UI
        updateDeviceList(states)
    }
}

// Update a device state
lifecycleScope.launch {
    val newState = LumoraCeilingLightState(
        status = "on",
        timestamp = System.currentTimeMillis(),
        brightness = 80,
        colorTemp = "warm",
        color = "#FFA500"
    )
    stateStore.updateDeviceState("device_123", newState)
}
```

## MQTT Message Format

Expected MQTT topic pattern:
```
smart/home/state/{deviceId}
```

Expected JSON payload format:
```json
{
  "status": "on",
  "timestamp": 1234567890,
  "deviceType": "ceiling_light",
  "brightness": 80,
  "colorTemp": "warm",
  "color": "#FFA500"
}
```

## Requirements Validation

This implementation validates the following requirements:

- **Requirement 6.1**: Maintains current state for all connected devices
- **Requirement 6.2**: Exposes device states as Kotlin Flow
- **Requirement 6.4**: Persists device states to local cache

## Thread Safety

All public methods are thread-safe:
- State cache updates are protected by `Mutex`
- Database operations run on IO dispatcher
- Flow emissions are thread-safe by design

## Performance Considerations

- In-memory cache provides instant state access
- Database queries only on initialization
- MQTT message processing is non-blocking
- Coroutine-based async operations prevent UI blocking
