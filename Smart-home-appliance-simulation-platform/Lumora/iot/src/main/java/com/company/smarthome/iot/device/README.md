# Lumora Device Abstraction Layer

## Overview

This package contains the device abstraction layer for the Lumora Android smart home application. It provides a unified interface for managing 35+ different device types with type-safe state management and extensible architecture.

## Architecture

### Core Components

1. **LumoraBaseDevice** - Base interface for all devices
2. **LumoraDeviceState** - Sealed class hierarchy for device states
3. **LumoraConnectionStatus** - Enum for device connection states
4. **LumoraDeviceTypes** - Concrete device type implementations
5. **LumoraDeviceTypeRegistry** - Device type registry and utilities

### Design Principles

- **Type Safety**: Each device type has its own strongly-typed state class
- **Extensibility**: New device types can be added without modifying existing code
- **Sealed Classes**: State hierarchy uses sealed classes for exhaustive when expressions
- **Immutability**: All device and state classes are immutable data classes
- **Single Responsibility**: Each device type focuses on its specific functionality

## Supported Device Types (35+)

### Lighting & Ambiance (4 types)
- Ceiling Light - Brightness, color temperature, RGB control
- Light Strip - RGB colors, dynamic effects
- Desk Lamp - Brightness, color temperature
- Curtain - Position control

### Environment & Climate (7 types)
- Air Conditioner - Temperature, mode, fan speed, swing
- Air Purifier - PM2.5 monitoring, filter life
- Humidifier - Humidity control, water level
- Heater - Temperature control, timer
- Thermostat - Heating/cooling with scheduling
- Fan - Speed and oscillation control
- Air Monitor - Multi-parameter air quality monitoring

### Security & Safety (8 types)
- Smart Lock - Lock/unlock, battery monitoring
- Camera - PTZ control, recording, night vision
- Smoke Detector - Smoke level, alarm, battery
- Motion Sensor - Motion detection, light level
- Water Leak Sensor - Leak detection, battery
- Door Sensor - Open/close detection, battery
- Doorbell - Visitor detection, button press
- Garage Door - Position control, movement status

### Kitchen & Bathroom (5 types)
- Refrigerator - Dual temperature zones, energy monitoring
- Water Heater - Temperature control, shower estimation
- Washing Machine - Cycle control, progress tracking
- Coffee Maker - Brew control, resource monitoring
- Smart Toilet - Seat heating, various functions

### Entertainment (3 types)
- Smart TV - Input control, volume, app launching
- Smart Speaker - Playback control, volume
- Smart Mirror - Display modes, health data

### Other (8 types)
- Smart Plug - Power monitoring
- Robot Vacuum - Cleaning control, battery
- Blinds - Position and tilt control
- Window Actuator - Window position control
- Generic Device - Flexible support for custom types

## Usage Examples

### Creating a Device

```kotlin
val light = LumoraCeilingLightDevice(
    deviceId = "light_001",
    deviceName = "Living Room Light",
    deviceType = "ceiling_light",
    connectionStatus = LumoraConnectionStatus.CONNECTED,
    state = LumoraCeilingLightState(
        status = "on",
        timestamp = System.currentTimeMillis(),
        brightness = 80,
        colorTemp = "warm",
        color = "#FFFFFF"
    ),
    room = "Living Room"
)
```

### Pattern Matching on Device Types

```kotlin
fun handleDevice(device: LumoraBaseDevice) {
    when (device) {
        is LumoraCeilingLightDevice -> {
            // Handle ceiling light specific logic
            println("Brightness: ${device.state.brightness}")
        }
        is LumoraAirConditionerDevice -> {
            // Handle air conditioner specific logic
            println("Temperature: ${device.state.temp}°C")
        }
        // ... other device types
    }
}
```

### Pattern Matching on Device States

```kotlin
fun handleState(state: LumoraDeviceState) {
    when (state) {
        is LumoraCeilingLightState -> {
            println("Light brightness: ${state.brightness}%")
        }
        is LumoraAirConditionerState -> {
            println("AC temperature: ${state.temp}°C, mode: ${state.mode}")
        }
        // ... other state types
    }
}
```

### Using the Device Type Registry

```kotlin
// Check if a device type is supported
val isSupported = LumoraDeviceTypeRegistry.isSupported("ceiling_light") // true

// Get human-readable name
val name = LumoraDeviceTypeRegistry.getDeviceTypeName("ceiling_light") // "Ceiling Light"

// Get device category
val category = LumoraDeviceTypeRegistry.getDeviceCategory("ceiling_light") // LIGHTING

// Get all devices in a category
val lightingDevices = LumoraDeviceTypeRegistry.getDeviceTypesByCategory(
    LumoraDeviceTypeRegistry.DeviceCategory.LIGHTING
)
```

## Extensibility

### Adding a New Device Type

To add a new device type, follow these steps:

1. **Define the State Class** in `LumoraDeviceState.kt`:
```kotlin
data class LumoraNewDeviceState(
    override val status: String,
    override val timestamp: Long,
    val customProperty: String
) : LumoraDeviceState()
```

2. **Define the Device Class** in `LumoraDeviceTypes.kt`:
```kotlin
data class LumoraNewDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "new_device",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraNewDeviceState,
    override val room: String? = null
) : LumoraBaseDevice
```

3. **Register the Device Type** in `LumoraDeviceTypeRegistry.kt`:
```kotlin
// Add to deviceTypeNames map
"new_device" to "New Device"

// Add to deviceCategories map
"new_device" to DeviceCategory.OTHER
```

That's it! No changes to existing code are required.

## Requirements Validation

This implementation satisfies the following requirements:

- **Requirement 3.1**: ✅ LumoraBaseDevice interface defines common device properties
- **Requirement 3.2**: ✅ Device type classes implemented for all major categories
- **Requirement 3.3**: ✅ Supports extensibility for 35+ device types
- **Requirement 3.4**: ✅ New device types can be added without modifying existing classes
- **Requirement 3.5**: ✅ LumoraBaseDevice includes all required properties

## File Structure

```
iot/device/
├── LumoraBaseDevice.kt           # Base device interface
├── LumoraConnectionStatus.kt     # Connection status enum
├── LumoraDeviceState.kt          # State sealed class hierarchy
├── LumoraDeviceTypes.kt          # Concrete device implementations
├── LumoraDeviceTypeRegistry.kt   # Device type registry
└── README.md                     # This file
```

## Best Practices

1. **Always use sealed classes** for state hierarchies to enable exhaustive when expressions
2. **Keep device classes immutable** using data classes with val properties
3. **Use the registry** for device type validation and metadata
4. **Provide default values** for optional properties like room
5. **Document device-specific properties** in state class comments
6. **Follow naming conventions**: Lumora prefix for all classes

## Testing

Device types and states should be tested for:
- Correct property initialization
- Immutability (data class copy works correctly)
- Type safety (sealed class exhaustiveness)
- Registry lookups and validations

See the test directory for examples.
