# Requirements Document

## Introduction

Lumora 是一个企业级 Android 智能家居控制应用，用于连接和管理现有的智能家居仿真平台。该应用采用模块化架构设计，支持 35+ 种智能设备类型，通过 MQTT 协议实现实时设备通信，并提供直观的用户界面进行设备控制和自动化场景管理。

## Glossary

- **Lumora**: Android 应用主程序
- **LumoraDeviceManager**: 设备统一管理器，负责设备生命周期管理
- **LumoraMqttClient**: MQTT 通信客户端，用于设备消息传输
- **LumoraCommandSender**: 指令发送器，负责将用户操作转换为设备指令
- **LumoraStateStore**: 状态存储器，管理设备状态数据
- **LumoraRepository**: 数据仓库，统一数据访问入口
- **LumoraIoTLayer**: IoT 核心层，处理设备通信协议
- **LumoraFeatureModule**: 业务功能模块
- **Backend_Platform**: 现有的 Java Spring Boot 智能家居仿真平台
- **Device_Simulator**: 后端设备模拟器
- **LumoraConnectionManager**: 连接管理器，处理网络连接状态

## Requirements

### Requirement 1: 项目初始化与基础架构

**User Story:** 作为开发者，我希望建立标准的 Android 项目结构，以便后续开发能够遵循企业级架构规范。

#### Acceptance Criteria

1. THE Lumora SHALL use package name "com.company.smarthome"
2. THE Lumora SHALL prefix all file names with "Lumora" only, without additional suffixes
3. THE Lumora SHALL implement modular architecture with five core layers: app, core, iot, data, and feature
4. THE Lumora SHALL enforce single-direction dependency: feature → domain → data → iot → core
5. THE Lumora SHALL use Kotlin as the primary programming language
6. THE Lumora SHALL support minimum Android SDK version 24 (Android 7.0)

### Requirement 2: Core 层基础能力

**User Story:** 作为开发者，我希望建立统一的基础能力层，以便所有模块能够复用通用功能。

#### Acceptance Criteria

1. THE LumoraCoreLayer SHALL provide network module with Retrofit and OkHttp integration
2. THE LumoraCoreLayer SHALL provide database module with Room implementation
3. THE LumoraCoreLayer SHALL provide datastore module for configuration persistence
4. THE LumoraCoreLayer SHALL provide base UI components including LumoraBaseActivity and common widgets
5. THE LumoraCoreLayer SHALL provide utility classes for common operations
6. THE LumoraCoreLayer SHALL provide logging and analytics capabilities

### Requirement 3: IoT 层设备抽象

**User Story:** 作为开发者，我希望建立统一的设备抽象模型，以便支持多种设备类型的统一管理。

#### Acceptance Criteria

1. THE LumoraIoTLayer SHALL define LumoraBaseDevice interface with common device properties
2. THE LumoraIoTLayer SHALL implement device type classes for Light, AirConditioner, Curtain, and Sensor devices
3. THE LumoraIoTLayer SHALL support extensibility for 35+ device types from Backend_Platform
4. WHEN a new device type is added, THE LumoraIoTLayer SHALL allow implementation without modifying existing device classes
5. THE LumoraBaseDevice SHALL include properties: deviceId, deviceName, deviceType, connectionStatus, and state

### Requirement 4: IoT 层通信协议

**User Story:** 作为开发者，我希望实现标准的设备通信协议，以便应用能够与后端平台进行可靠的数据交换。

#### Acceptance Criteria

1. THE LumoraIoTLayer SHALL implement MQTT protocol support as primary communication method
2. THE LumoraIoTLayer SHALL provide MQTT client with connection, subscription, and publishing capabilities
3. THE LumoraIoTLayer SHALL implement message parsing for device state updates
4. THE LumoraIoTLayer SHALL reserve interfaces for BLE and HTTP protocols for future expansion
5. WHEN MQTT connection is lost, THE LumoraConnectionManager SHALL attempt automatic reconnection
6. THE LumoraMqttClient SHALL implement heartbeat mechanism to detect connection health

### Requirement 5: 指令系统设计

**User Story:** 作为开发者，我希望建立统一的指令系统，以便将用户操作标准化为设备可执行的指令。

#### Acceptance Criteria

1. THE LumoraIoTLayer SHALL define LumoraDeviceCommand sealed class as command abstraction
2. THE LumoraIoTLayer SHALL implement concrete command classes: LumoraTurnOnCommand, LumoraTurnOffCommand, LumoraSetValueCommand
3. THE LumoraCommandSender SHALL serialize commands to MQTT message format
4. THE LumoraCommandSender SHALL implement command queue to prevent duplicate operations
5. WHEN multiple commands are sent rapidly, THE LumoraCommandSender SHALL execute them sequentially
6. THE LumoraCommandSender SHALL provide command execution status feedback

### Requirement 6: 设备状态管理

**User Story:** 作为开发者，我希望实现响应式状态管理，以便 UI 能够实时反映设备状态变化。

#### Acceptance Criteria

1. THE LumoraStateStore SHALL maintain current state for all connected devices
2. THE LumoraStateStore SHALL expose device states as Kotlin Flow or LiveData
3. WHEN device state changes via MQTT, THE LumoraStateStore SHALL update immediately
4. THE LumoraStateStore SHALL persist device states to local cache
5. WHEN app restarts, THE LumoraStateStore SHALL restore last known device states
6. THE LumoraStateStore SHALL support state observers for reactive UI updates

### Requirement 7: Device Manager 统一入口

**User Story:** 作为开发者，我希望通过统一的管理器访问所有设备功能，以便简化上层业务逻辑。

#### Acceptance Criteria

1. THE LumoraDeviceManager SHALL provide single entry point for all device operations
2. THE LumoraDeviceManager SHALL coordinate between LumoraCommandSender, LumoraStateStore, and LumoraConnectionManager
3. THE LumoraDeviceManager SHALL expose methods: getDevices(), sendCommand(), observeDeviceState()
4. WHEN device list is requested, THE LumoraDeviceManager SHALL return cached data if available
5. THE LumoraDeviceManager SHALL handle device lifecycle: discovery, connection, disconnection, removal

### Requirement 8: Data 层统一数据访问

**User Story:** 作为开发者，我希望建立统一的数据访问层，以便协调本地和远程数据源。

#### Acceptance Criteria

1. THE LumoraDataLayer SHALL implement Repository pattern for data access
2. THE LumoraRepository SHALL coordinate between remote and local data sources
3. THE LumoraDataLayer SHALL define data models for devices, users, and automation rules
4. WHEN network is unavailable, THE LumoraRepository SHALL return cached local data
5. WHEN network is restored, THE LumoraRepository SHALL sync local changes to remote
6. THE LumoraRepository SHALL implement offline-first strategy for device list

### Requirement 9: 设备列表功能模块

**User Story:** 作为用户，我希望查看所有已连接的智能设备列表，以便了解家中设备状态。

#### Acceptance Criteria

1. WHEN user opens device list, THE Lumora SHALL display all connected devices
2. THE device list SHALL show device name, type, connection status, and current state
3. WHEN device state changes, THE device list SHALL update automatically
4. THE device list SHALL support pull-to-refresh to fetch latest device data
5. WHEN user taps a device, THE Lumora SHALL navigate to device control screen
6. THE device list SHALL group devices by room or type
7. WHEN no devices are connected, THE Lumora SHALL display empty state with add device prompt

### Requirement 10: 设备控制功能模块

**User Story:** 作为用户，我希望控制单个设备的状态和参数，以便根据需求调整设备行为。

#### Acceptance Criteria

1. WHEN user opens device control screen, THE Lumora SHALL display device-specific controls
2. FOR light devices, THE Lumora SHALL provide on/off toggle, brightness slider, and color picker
3. FOR air conditioner devices, THE Lumora SHALL provide on/off toggle, temperature control, and mode selection
4. FOR curtain devices, THE Lumora SHALL provide open/close/stop controls and position slider
5. WHEN user changes device setting, THE LumoraCommandSender SHALL send command immediately
6. WHEN command is sent, THE Lumora SHALL show loading indicator until state confirmation
7. WHEN command fails, THE Lumora SHALL display error message and revert UI state

### Requirement 11: 添加设备功能模块

**User Story:** 作为用户，我希望添加新设备到应用中，以便扩展智能家居系统。

#### Acceptance Criteria

1. WHEN user initiates add device flow, THE Lumora SHALL display device type selection
2. THE Lumora SHALL support adding devices via device ID input
3. WHEN device ID is entered, THE Lumora SHALL validate device existence with Backend_Platform
4. WHEN device is validated, THE Lumora SHALL add device to local device list
5. WHEN device addition succeeds, THE Lumora SHALL navigate to device control screen
6. WHEN device addition fails, THE Lumora SHALL display error message with retry option

### Requirement 12: 自动化场景功能模块

**User Story:** 作为用户，我希望创建自动化场景，以便设备能够根据条件自动执行操作。

#### Acceptance Criteria

1. THE Lumora SHALL allow users to create automation rules with triggers and actions
2. THE automation rule SHALL support time-based triggers (schedule)
3. THE automation rule SHALL support device-state-based triggers (e.g., temperature threshold)
4. THE automation rule SHALL support multiple actions on different devices
5. WHEN automation rule is created, THE Lumora SHALL persist it locally
6. WHEN trigger condition is met, THE Lumora SHALL execute associated actions
7. THE Lumora SHALL allow users to enable/disable automation rules

### Requirement 13: 用户管理功能模块

**User Story:** 作为用户，我希望管理个人账户信息，以便保护隐私和个性化设置。

#### Acceptance Criteria

1. THE Lumora SHALL provide user login with username and password
2. THE Lumora SHALL store authentication token securely using DataStore
3. WHEN user logs in successfully, THE Lumora SHALL navigate to device list
4. WHEN authentication token expires, THE Lumora SHALL prompt user to re-login
5. THE Lumora SHALL allow users to view and edit profile information
6. THE Lumora SHALL allow users to logout and clear local data

### Requirement 14: 后端平台集成

**User Story:** 作为开发者，我希望应用能够与现有的 Java Spring Boot 后端平台无缝集成，以便复用现有的设备模拟器和业务逻辑。

#### Acceptance Criteria

1. THE Lumora SHALL connect to Backend_Platform MQTT broker for device communication
2. THE Lumora SHALL use Backend_Platform REST API for device management operations
3. THE Lumora SHALL support all 35+ device types defined in Backend_Platform
4. WHEN Backend_Platform publishes device state update, THE Lumora SHALL receive and process it
5. THE Lumora SHALL use same MQTT topic structure as Backend_Platform
6. THE Lumora SHALL parse device state messages in Backend_Platform JSON format

### Requirement 15: 连接管理与可靠性

**User Story:** 作为用户，我希望应用能够处理网络异常情况，以便在不稳定网络环境下仍能正常使用。

#### Acceptance Criteria

1. WHEN MQTT connection is lost, THE LumoraConnectionManager SHALL display connection status indicator
2. WHEN MQTT connection is lost, THE LumoraConnectionManager SHALL attempt reconnection with exponential backoff
3. THE LumoraConnectionManager SHALL implement maximum 5 reconnection attempts before requiring user action
4. WHEN network is unavailable, THE Lumora SHALL allow viewing cached device data
5. WHEN network is unavailable, THE Lumora SHALL queue commands for later execution
6. WHEN connection is restored, THE LumoraConnectionManager SHALL sync queued commands and refresh device states

### Requirement 16: 本地缓存策略

**User Story:** 作为用户，我希望应用能够快速启动并显示设备信息，即使在离线状态下也能查看上次的设备状态。

#### Acceptance Criteria

1. THE Lumora SHALL cache device list in local Room database
2. THE Lumora SHALL cache last known device states in local database
3. WHEN app starts, THE Lumora SHALL display cached data immediately
4. WHEN network is available, THE Lumora SHALL fetch latest data in background
5. THE Lumora SHALL implement cache expiration policy of 24 hours
6. WHEN cache is stale, THE Lumora SHALL show visual indicator

### Requirement 17: 多设备状态同步

**User Story:** 作为用户，我希望在多个设备上使用应用时，设备状态能够实时同步，以便获得一致的用户体验。

#### Acceptance Criteria

1. WHEN device state changes on one client, THE Backend_Platform SHALL broadcast update via MQTT
2. WHEN Lumora receives state update broadcast, THE LumoraStateStore SHALL update local state
3. WHEN multiple users control same device, THE Lumora SHALL reflect latest state from last command
4. THE Lumora SHALL handle state conflicts by accepting server state as source of truth
5. WHEN state update is received, THE Lumora SHALL update UI within 500ms

### Requirement 18: 错误处理与用户反馈

**User Story:** 作为用户，我希望应用能够清晰地告知错误情况，以便我了解问题并采取相应措施。

#### Acceptance Criteria

1. WHEN network error occurs, THE Lumora SHALL display user-friendly error message
2. WHEN device command fails, THE Lumora SHALL show specific error reason
3. WHEN MQTT connection fails, THE Lumora SHALL display connection troubleshooting tips
4. THE Lumora SHALL log all errors for debugging purposes
5. WHEN critical error occurs, THE Lumora SHALL allow user to report issue
6. THE Lumora SHALL implement crash reporting mechanism

### Requirement 19: 性能与响应性

**User Story:** 作为用户，我希望应用响应迅速流畅，以便获得良好的使用体验。

#### Acceptance Criteria

1. WHEN user taps device control, THE Lumora SHALL respond within 100ms
2. WHEN device list is loaded, THE Lumora SHALL display within 500ms
3. THE Lumora SHALL perform network operations on background threads
4. THE Lumora SHALL implement pagination for device lists exceeding 50 items
5. THE Lumora SHALL limit memory usage to under 100MB for normal operation
6. THE Lumora SHALL maintain 60 FPS UI rendering during animations

### Requirement 20: UI/UX 设计规范

**User Story:** 作为用户，我希望应用界面美观易用，符合 Material Design 规范，以便快速上手使用。

#### Acceptance Criteria

1. THE Lumora SHALL follow Material Design 3 guidelines
2. THE Lumora SHALL support light and dark themes
3. THE Lumora SHALL use consistent color scheme across all screens
4. THE Lumora SHALL provide haptic feedback for important user actions
5. THE Lumora SHALL implement smooth transitions between screens
6. THE Lumora SHALL ensure all interactive elements have minimum 48dp touch target
7. THE Lumora SHALL support accessibility features including TalkBack and large text
