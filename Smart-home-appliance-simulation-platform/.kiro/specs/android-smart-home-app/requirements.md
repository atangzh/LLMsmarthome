# Requirements Document: Android Smart Home Application

## Introduction

This document specifies the requirements for an Android mobile application that connects to and controls a smart home simulation platform. The application will provide real-time monitoring and control of 35+ device types across 5 categories through MQTT and REST API communication with an existing Java Spring Boot backend.

The application serves as a mobile companion to an existing Vue.js web portal, enabling users to manage their smart home devices from Android devices running API 26 (Android 8.0) or higher.

## Glossary

- **System**: The Android Smart Home Application
- **Backend**: The existing Java Spring Boot server providing REST API endpoints on port 8080
- **MQTT_Broker**: The MQTT message broker handling real-time device communication
- **Device**: A smart home device entity with properties, status, and control capabilities
- **Device_Type**: One of 35 predefined device categories (e.g., ceiling_light, air_conditioner, smart_lock)
- **Device_Category**: A grouping of device types (Lighting, Environment, Security, Kitchen/Bath, Entertainment)
- **Device_Command**: A control instruction sent to a device with command name and parameters
- **Device_Status**: The current state of a device including power status and property values
- **Connection_State**: The MQTT connection status (DISCONNECTED, CONNECTING, CONNECTED, ERROR)
- **User**: The person using the Android application to control smart home devices
- **Settings**: User-configurable parameters including server IP and MQTT broker address
- **Real-time_Update**: Device status changes received via MQTT subscription
- **Control_UI**: Device-specific user interface for controlling a particular device type

## Requirements

### Requirement 1: Device List Retrieval

**User Story:** As a user, I want to view all my smart home devices organized by category, so that I can quickly find and access the devices I want to control.

#### Acceptance Criteria

1. WHEN the System starts, THE System SHALL fetch the device list from the Backend REST API
2. WHEN the device list is successfully retrieved, THE System SHALL display devices grouped by Device_Category
3. WHEN the device list fetch fails, THE System SHALL display an error message and provide a retry option
4. THE System SHALL display each device with its Device_Type icon, name, and current Device_Status
5. WHEN a User taps on a device, THE System SHALL navigate to the device-specific Control_UI

### Requirement 2: MQTT Real-time Communication

**User Story:** As a user, I want to see device status updates in real-time, so that I can monitor my smart home devices as they change state.

#### Acceptance Criteria

1. WHEN the System connects to the MQTT_Broker, THE System SHALL subscribe to the device status topic pattern "smarthome/devices/+/status"
2. WHEN a Real-time_Update is received via MQTT, THE System SHALL update the corresponding Device display immediately
3. WHEN the MQTT connection is lost, THE System SHALL attempt automatic reconnection
4. THE System SHALL display the current Connection_State to the User at all times
5. WHEN a User sends a Device_Command, THE System SHALL publish it to the MQTT topic "smarthome/devices/{deviceId}/command"

### Requirement 3: Device Control

**User Story:** As a user, I want to control each device type with appropriate controls, so that I can operate my smart home devices effectively.

#### Acceptance Criteria

1. WHEN a User views a device Control_UI, THE System SHALL display controls appropriate for that Device_Type
2. WHEN a User toggles device power, THE System SHALL send a power command with the new status
3. WHEN a User adjusts a device parameter (brightness, temperature, etc.), THE System SHALL send the corresponding Device_Command with updated parameters
4. THE System SHALL provide Control_UI implementations for all 35 Device_Types
5. WHEN a Device_Command is sent, THE System SHALL use MQTT for real-time communication

### Requirement 4: Lighting Device Control

**User Story:** As a user, I want to control lighting devices with brightness and color temperature settings, so that I can adjust my home lighting to my preferences.

#### Acceptance Criteria

1. WHERE the Device_Type is ceiling_light, light_strip, desk_lamp, sleep_aid_lamp, floor_strip, or ambilight, THE System SHALL provide brightness control from 0-100%
2. WHERE the Device_Type supports color temperature, THE System SHALL provide color temperature options (warm, natural, cold)
3. WHEN a User adjusts brightness, THE System SHALL send a "set_brightness" command with the brightness value
4. WHEN a User changes color temperature, THE System SHALL send a "set_color_temp" command with the selected temperature
5. WHERE the Device_Type is curtain, THE System SHALL provide position control from 0-100%

### Requirement 5: Environment Device Control

**User Story:** As a user, I want to control environmental devices like air conditioners and purifiers, so that I can maintain comfortable indoor conditions.

#### Acceptance Criteria

1. WHERE the Device_Type is air_conditioner, THE System SHALL provide temperature control, mode selection (cool/heat/fan/dry), and fan speed control
2. WHERE the Device_Type is air_purifier, THE System SHALL provide mode selection and fan speed control
3. WHERE the Device_Type is humidifier, THE System SHALL provide humidity level control and mist intensity settings
4. WHERE the Device_Type is heater, THE System SHALL provide temperature control and heating mode selection
5. WHERE the Device_Type is air_monitor, THE System SHALL display air quality readings (PM2.5, temperature, humidity, CO2)
6. WHERE the Device_Type is window_tint, THE System SHALL provide opacity control from 0-100%

### Requirement 6: Security Device Control

**User Story:** As a user, I want to monitor and control security devices, so that I can keep my home secure.

#### Acceptance Criteria

1. WHERE the Device_Type is smart_lock, THE System SHALL provide lock/unlock controls and display lock status
2. WHERE the Device_Type is camera, THE System SHALL display camera status, recording state, and provide snapshot/recording controls
3. WHERE the Device_Type is smoke_detector, motion_sensor, water_leak_sensor, door_sensor, or vibration_sensor, THE System SHALL display sensor status and alert state
4. WHERE the Device_Type is smart_doorbell, THE System SHALL display visitor detection status and provide notification controls
5. WHERE the Device_Type is smart_safe, THE System SHALL display lock status and provide unlock controls

### Requirement 7: Kitchen and Bath Device Control

**User Story:** As a user, I want to control kitchen and bathroom appliances, so that I can manage these devices remotely.

#### Acceptance Criteria

1. WHERE the Device_Type is refrigerator, THE System SHALL display temperature settings for freezer and fridge compartments and provide temperature control
2. WHERE the Device_Type is water_heater, THE System SHALL provide temperature control and heating mode selection
3. WHERE the Device_Type is washing_machine, THE System SHALL display wash cycle status and provide cycle selection controls
4. WHERE the Device_Type is coffee_maker, THE System SHALL provide brew strength selection and start/stop controls
5. WHERE the Device_Type is smart_toilet, THE System SHALL provide seat heating, bidet controls, and auto-flush settings
6. WHERE the Device_Type is smart_oven, THE System SHALL provide temperature control, cooking mode selection, and timer settings
7. WHERE the Device_Type is smart_bathtub, THE System SHALL provide water temperature control, fill level control, and jet settings
8. WHERE the Device_Type is laundry_center, THE System SHALL display wash and dry cycle status and provide cycle controls
9. WHERE the Device_Type is towel_heater, THE System SHALL provide temperature control and timer settings

### Requirement 8: Entertainment Device Control

**User Story:** As a user, I want to control entertainment devices, so that I can manage my home entertainment system.

#### Acceptance Criteria

1. WHERE the Device_Type is smart_tv, THE System SHALL provide power control, volume control, channel selection, and input source selection
2. WHERE the Device_Type is smart_speaker, THE System SHALL provide volume control, playback controls, and audio source selection
3. WHERE the Device_Type is smart_mirror, THE System SHALL provide display mode selection and brightness control
4. WHERE the Device_Type is projector_screen, THE System SHALL provide position control (up/down) and position percentage display

### Requirement 9: Settings Configuration

**User Story:** As a user, I want to configure server connection settings, so that I can connect the app to my smart home backend.

#### Acceptance Criteria

1. THE System SHALL provide a Settings screen accessible from the home screen
2. WHEN a User opens Settings, THE System SHALL display current server IP address and MQTT broker address
3. WHEN a User modifies the server IP address, THE System SHALL validate the IP format before saving
4. WHEN a User modifies the MQTT broker address, THE System SHALL validate the address format before saving
5. WHEN Settings are saved, THE System SHALL persist them locally using SharedPreferences
6. WHEN the System starts, THE System SHALL load Settings from local storage
7. WHEN Settings are changed, THE System SHALL reconnect to the Backend and MQTT_Broker with new settings

### Requirement 10: Connection Status Display

**User Story:** As a user, I want to see the connection status clearly, so that I know if my app is connected to the smart home system.

#### Acceptance Criteria

1. THE System SHALL display the Connection_State in the app toolbar at all times
2. WHEN the Connection_State is CONNECTED, THE System SHALL display a green checkmark icon with "已连接" text
3. WHEN the Connection_State is CONNECTING, THE System SHALL display a rotating icon with "连接中" text
4. WHEN the Connection_State is DISCONNECTED, THE System SHALL display a red cancel icon with "未连接" text
5. WHEN the Connection_State is ERROR, THE System SHALL display a warning icon with "错误" text

### Requirement 11: Error Handling

**User Story:** As a user, I want clear error messages when something goes wrong, so that I can understand and resolve issues.

#### Acceptance Criteria

1. WHEN a network request fails, THE System SHALL display a user-friendly error message
2. WHEN the MQTT connection fails, THE System SHALL display the connection error reason
3. WHEN a Device_Command fails to send, THE System SHALL notify the User of the failure
4. WHEN the Backend is unreachable, THE System SHALL provide a retry option
5. WHEN invalid Settings are entered, THE System SHALL display validation error messages

### Requirement 12: Data Persistence

**User Story:** As a user, I want my settings to be remembered, so that I don't have to reconfigure the app every time I open it.

#### Acceptance Criteria

1. WHEN Settings are modified, THE System SHALL save them to local storage immediately
2. WHEN the System starts, THE System SHALL load Settings from local storage
3. WHERE no Settings exist, THE System SHALL use default values (localhost for server, default MQTT broker address)
4. THE System SHALL persist server IP address, MQTT broker address, and MQTT credentials

### Requirement 13: Material Design Compliance

**User Story:** As a user, I want the app to follow modern Android design guidelines, so that it feels familiar and intuitive.

#### Acceptance Criteria

1. THE System SHALL implement Material Design 3 components throughout the UI
2. THE System SHALL use Material Design color schemes and typography
3. THE System SHALL provide smooth animations and transitions between screens
4. THE System SHALL follow Android accessibility guidelines for touch targets and contrast ratios
5. THE System SHALL support both light and dark themes based on system settings

### Requirement 14: Architecture and Code Quality

**User Story:** As a developer, I want the codebase to follow clean architecture principles, so that the app is maintainable and testable.

#### Acceptance Criteria

1. THE System SHALL implement MVVM architecture pattern with clear separation of concerns
2. THE System SHALL use Hilt for dependency injection throughout the application
3. THE System SHALL use Kotlin Coroutines and Flow for asynchronous operations
4. THE System SHALL separate data layer (repositories, API, MQTT) from presentation layer (ViewModels, UI)
5. THE System SHALL use Jetpack Compose for all UI implementations

### Requirement 15: Performance and Responsiveness

**User Story:** As a user, I want the app to respond quickly to my actions, so that controlling devices feels immediate.

#### Acceptance Criteria

1. WHEN a User sends a Device_Command, THE System SHALL publish it to MQTT within 100 milliseconds
2. WHEN a Real-time_Update is received, THE System SHALL update the UI within 50 milliseconds
3. THE System SHALL maintain smooth 60fps UI rendering during normal operation
4. THE System SHALL handle MQTT message processing on background threads to avoid blocking the UI
5. THE System SHALL cache device list locally to enable instant display on app launch

### Requirement 16: Android Platform Integration

**User Story:** As a user, I want the app to integrate properly with Android, so that it works reliably on my device.

#### Acceptance Criteria

1. THE System SHALL request INTERNET permission in AndroidManifest.xml
2. THE System SHALL request WAKE_LOCK permission for MQTT service
3. THE System SHALL request ACCESS_NETWORK_STATE permission to monitor connectivity
4. THE System SHALL support Android API 26 (Android 8.0) as minimum SDK version
5. THE System SHALL target Android API 34 (Android 14)
6. THE System SHALL handle app lifecycle events properly (pause, resume, stop)
7. WHEN the app is backgrounded, THE System SHALL maintain MQTT connection
8. WHEN the app is killed, THE System SHALL clean up MQTT resources properly
