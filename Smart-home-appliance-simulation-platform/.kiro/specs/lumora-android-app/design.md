# Design Document: Lumora Android App

## Overview

Lumora is an enterprise-grade Android application for smart home device control, built with a modular architecture that separates concerns across five distinct layers. The application connects to an existing Java Spring Boot backend platform via MQTT and REST APIs, supporting 35+ device types with real-time state synchronization.

### Key Design Principles

1. **Modular Architecture**: Clear separation between app shell, core utilities, IoT communication, data management, and feature modules
2. **Single Direction Dependency**: feature → domain → data → iot → core (no circular dependencies)
3. **Device Abstraction**: Unified interface for all device types with extensible type system
4. **Reactive State Management**: Flow-based state updates for real-time UI synchronization
5. **Offline-First**: Local caching with background synchronization
6. **Command Queue**: Sequential command execution to prevent race conditions

### Technology Stack

- **Language**: Kotlin
- **Minimum SDK**: 24 (Android 7.0)
- **Architecture**: Clean Architecture with MVVM
- **Dependency Injection**: Hilt
- **Networking**: Retrofit + OkHttp
- **Database**: Room
- **Configuration**: DataStore (Preferences)
- **MQTT**: Eclipse Paho Android Service
- **Async**: Kotlin Coroutines + Flow
- **UI**: Jetpack Compose with Material Design 3

## Architecture

### Layer Structure

```
┌─────────────────────────────────────────────────────────┐
│                      App Module                          │
│              (Assembly & Dependency Injection)           │
└─────────────────────────────────────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
┌───────▼────────┐  ┌──────▼──────┐  ┌────────▼────────┐
│ Feature Layer  │  │ Domain Layer │  │  Data Layer     │
│  (UI + VM)     │  │  (Use Cases) │  │ (Repository)    │
└───────┬────────┘  └──────┬──────┘  └────────┬────────┘
        │                   │                   │
        └───────────────────┼───────────────────┘
                            │
                    ┌───────▼────────┐
                    │   IoT Layer    │
                    │ (Device Comm)  │
                    └───────┬────────┘
                            │
                    ┌───────▼────────┐
                    │   Core Layer   │
                    │  (Foundation)  │
                    └────────────────┘
```

### Module Dependencies


```
:app
  ├─> :feature:device-list
  ├─> :feature:device-control
  ├─> :feature:device-add
  ├─> :feature:automation
  ├─> :feature:user
  └─> :core

:feature:*
  ├─> :domain
  ├─> :data
  └─> :core

:domain
  ├─> :data
  └─> :core

:data
  ├─> :iot
  └─> :core

:iot
  └─> :core

:core
  (no dependencies)
```

## Components and Interfaces

### Core Layer

#### LumoraNetworkModule
Provides HTTP networking capabilities using Retrofit and OkHttp.

```kotlin
interface LumoraApiService {
    @GET("/api/devices")
    suspend fun getAllDevices(): Result<List<LumoraDeviceDto>>
    
    @GET("/api/devices/{id}")
    suspend fun getDevice(@Path("id") deviceId: String): Result<LumoraDeviceDto>
    
    @POST("/api/devices")
    suspend fun createDevice(@Body device: LumoraDeviceDto): Result<LumoraDeviceDto>
    
    @POST("/api/devices/{id}/command")
    suspend fun sendCommand(
        @Path("id") deviceId: String,
        @Body command: LumoraCommandDto
    ): Result<Map<String, Any>>
}
```


#### LumoraDatabaseModule
Provides local data persistence using Room.

```kotlin
@Database(
    entities = [
        LumoraDeviceEntity::class,
        LumoraDeviceStateEntity::class,
        LumoraAutomationRuleEntity::class
    ],
    version = 1
)
abstract class LumoraDatabase : RoomDatabase() {
    abstract fun deviceDao(): LumoraDeviceDao
    abstract fun stateDao(): LumoraDeviceStateDao
    abstract fun automationDao(): LumoraAutomationDao
}

@Dao
interface LumoraDeviceDao {
    @Query("SELECT * FROM devices")
    fun getAllDevices(): Flow<List<LumoraDeviceEntity>>
    
    @Query("SELECT * FROM devices WHERE id = :deviceId")
    suspend fun getDevice(deviceId: String): LumoraDeviceEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: LumoraDeviceEntity)
    
    @Delete
    suspend fun deleteDevice(device: LumoraDeviceEntity)
}
```

#### LumoraDataStoreModule
Provides key-value configuration storage.

```kotlin
class LumoraPreferences(private val dataStore: DataStore<Preferences>) {
    val authToken: Flow<String?> = dataStore.data.map { it[AUTH_TOKEN_KEY] }
    val mqttBrokerUrl: Flow<String?> = dataStore.data.map { it[MQTT_BROKER_KEY] }
    
    suspend fun saveAuthToken(token: String) {
        dataStore.edit { it[AUTH_TOKEN_KEY] = token }
    }
    
    suspend fun clearAuthToken() {
        dataStore.edit { it.remove(AUTH_TOKEN_KEY) }
    }
}
```


#### LumoraBaseActivity
Base activity providing common functionality for all screens.

```kotlin
abstract class LumoraBaseActivity : ComponentActivity() {
    protected abstract val viewModel: LumoraBaseViewModel
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupObservers()
    }
    
    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.errorState.collect { error ->
                error?.let { showError(it) }
            }
        }
    }
    
    protected fun showError(message: String) {
        // Show snackbar or dialog
    }
}
```

### IoT Layer

#### Device Abstraction

```kotlin
sealed interface LumoraBaseDevice {
    val deviceId: String
    val deviceName: String
    val deviceType: String
    val connectionStatus: LumoraConnectionStatus
    val state: LumoraDeviceState
}

enum class LumoraConnectionStatus {
    CONNECTED, DISCONNECTED, CONNECTING, ERROR
}

sealed class LumoraDeviceState {
    abstract val status: String  // "on" or "off"
    abstract val timestamp: Long
}

data class LumoraLightState(
    override val status: String,
    override val timestamp: Long,
    val brightness: Int,
    val color: String
) : LumoraDeviceState()

data class LumoraAirConditionerState(
    override val status: String,
    override val timestamp: Long,
    val temp: Int,
    val mode: String,
    val fanSpeed: String,
    val swing: Boolean
) : LumoraDeviceState()
```


#### Command System

```kotlin
sealed class LumoraDeviceCommand {
    abstract val deviceId: String
    abstract val timestamp: Long
}

data class LumoraTurnOnCommand(
    override val deviceId: String,
    override val timestamp: Long = System.currentTimeMillis()
) : LumoraDeviceCommand()

data class LumoraTurnOffCommand(
    override val deviceId: String,
    override val timestamp: Long = System.currentTimeMillis()
) : LumoraDeviceCommand()

data class LumoraSetValueCommand(
    override val deviceId: String,
    override val timestamp: Long = System.currentTimeMillis(),
    val parameter: String,
    val value: Any
) : LumoraDeviceCommand()

interface LumoraCommandSender {
    suspend fun sendCommand(command: LumoraDeviceCommand): Result<Map<String, Any>>
}

class LumoraCommandSenderImpl(
    private val mqttClient: LumoraMqttClient
) : LumoraCommandSender {
    private val commandQueue = Channel<LumoraDeviceCommand>(Channel.UNLIMITED)
    
    init {
        startCommandProcessor()
    }
    
    private fun startCommandProcessor() {
        CoroutineScope(Dispatchers.IO).launch {
            commandQueue.consumeAsFlow().collect { command ->
                executeCommand(command)
            }
        }
    }
    
    override suspend fun sendCommand(command: LumoraDeviceCommand): Result<Map<String, Any>> {
        commandQueue.send(command)
        return Result.success(mapOf("queued" to true))
    }
    
    private suspend fun executeCommand(command: LumoraDeviceCommand) {
        val topic = "smart/home/control/${command.deviceId}"
        val payload = serializeCommand(command)
        mqttClient.publish(topic, payload)
    }
}
```


#### MQTT Client

```kotlin
interface LumoraMqttClient {
    fun connect(brokerUrl: String, clientId: String)
    fun disconnect()
    fun subscribe(topic: String, qos: Int = 1)
    fun publish(topic: String, payload: String, qos: Int = 1)
    fun observeMessages(): Flow<LumoraMqttMessage>
    fun observeConnectionStatus(): Flow<LumoraConnectionStatus>
}

data class LumoraMqttMessage(
    val topic: String,
    val payload: String,
    val timestamp: Long
)

class LumoraMqttClientImpl(
    private val context: Context
) : LumoraMqttClient {
    private var mqttClient: MqttAndroidClient? = null
    private val messageFlow = MutableSharedFlow<LumoraMqttMessage>()
    private val connectionStatusFlow = MutableStateFlow(LumoraConnectionStatus.DISCONNECTED)
    
    override fun connect(brokerUrl: String, clientId: String) {
        mqttClient = MqttAndroidClient(context, brokerUrl, clientId)
        mqttClient?.setCallback(object : MqttCallback {
            override fun messageArrived(topic: String, message: MqttMessage) {
                CoroutineScope(Dispatchers.IO).launch {
                    messageFlow.emit(LumoraMqttMessage(
                        topic = topic,
                        payload = String(message.payload),
                        timestamp = System.currentTimeMillis()
                    ))
                }
            }
            
            override fun connectionLost(cause: Throwable?) {
                connectionStatusFlow.value = LumoraConnectionStatus.DISCONNECTED
                attemptReconnection()
            }
            
            override fun deliveryComplete(token: IMqttDeliveryToken?) {}
        })
        
        val options = MqttConnectOptions().apply {
            isAutomaticReconnect = true
            isCleanSession = false
            keepAliveInterval = 60
        }
        
        mqttClient?.connect(options, null, object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {
                connectionStatusFlow.value = LumoraConnectionStatus.CONNECTED
            }
            
            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                connectionStatusFlow.value = LumoraConnectionStatus.ERROR
            }
        })
    }
    
    private fun attemptReconnection() {
        // Exponential backoff reconnection logic
    }
    
    override fun observeMessages(): Flow<LumoraMqttMessage> = messageFlow.asSharedFlow()
    override fun observeConnectionStatus(): Flow<LumoraConnectionStatus> = connectionStatusFlow.asStateFlow()
}
```

#### State Store

```kotlin
interface LumoraStateStore {
    fun observeDeviceState(deviceId: String): Flow<LumoraDeviceState?>
    fun observeAllDeviceStates(): Flow<Map<String, LumoraDeviceState>>
    suspend fun updateDeviceState(deviceId: String, state: LumoraDeviceState)
    suspend fun getDeviceState(deviceId: String): LumoraDeviceState?
}

class LumoraStateStoreImpl(
    private val stateDao: LumoraDeviceStateDao,
    private val mqttClient: LumoraMqttClient
) : LumoraStateStore {
    private val stateCache = MutableStateFlow<Map<String, LumoraDeviceState>>(emptyMap())
    
    init {
        observeMqttMessages()
        loadCachedStates()
    }
    
    private fun observeMqttMessages() {
        CoroutineScope(Dispatchers.IO).launch {
            mqttClient.observeMessages().collect { message ->
                if (message.topic.startsWith("smart/home/state/")) {
                    val deviceId = message.topic.substringAfterLast("/")
                    val state = parseStateFromJson(message.payload)
                    updateDeviceState(deviceId, state)
                }
            }
        }
    }
    
    private fun loadCachedStates() {
        CoroutineScope(Dispatchers.IO).launch {
            stateDao.getAllStates().collect { entities ->
                val states = entities.associate { it.deviceId to it.toDeviceState() }
                stateCache.value = states
            }
        }
    }
    
    override fun observeDeviceState(deviceId: String): Flow<LumoraDeviceState?> {
        return stateCache.map { it[deviceId] }
    }
    
    override fun observeAllDeviceStates(): Flow<Map<String, LumoraDeviceState>> {
        return stateCache.asStateFlow()
    }
    
    override suspend fun updateDeviceState(deviceId: String, state: LumoraDeviceState) {
        stateCache.value = stateCache.value + (deviceId to state)
        stateDao.insertState(state.toEntity(deviceId))
    }
}
```

#### Connection Manager

```kotlin
interface LumoraConnectionManager {
    fun observeConnectionStatus(): Flow<LumoraConnectionStatus>
    suspend fun connect()
    suspend fun disconnect()
    fun isConnected(): Boolean
}

class LumoraConnectionManagerImpl(
    private val mqttClient: LumoraMqttClient,
    private val preferences: LumoraPreferences
) : LumoraConnectionManager {
    private var reconnectionAttempts = 0
    private val maxReconnectionAttempts = 5
    
    override fun observeConnectionStatus(): Flow<LumoraConnectionStatus> {
        return mqttClient.observeConnectionStatus()
    }
    
    override suspend fun connect() {
        val brokerUrl = preferences.mqttBrokerUrl.first() ?: throw IllegalStateException("MQTT broker URL not configured")
        val clientId = "lumora_${UUID.randomUUID()}"
        mqttClient.connect(brokerUrl, clientId)
    }
    
    override suspend fun disconnect() {
        mqttClient.disconnect()
    }
    
    override fun isConnected(): Boolean {
        return mqttClient.observeConnectionStatus().value == LumoraConnectionStatus.CONNECTED
    }
    
    suspend fun reconnectWithBackoff() {
        if (reconnectionAttempts >= maxReconnectionAttempts) {
            return
        }
        
        val delayMs = (2.0.pow(reconnectionAttempts) * 1000).toLong()
        delay(delayMs)
        
        try {
            connect()
            reconnectionAttempts = 0
        } catch (e: Exception) {
            reconnectionAttempts++
            reconnectWithBackoff()
        }
    }
}
```

#### Device Manager

```kotlin
interface LumoraDeviceManager {
    fun observeDevices(): Flow<List<LumoraBaseDevice>>
    fun observeDevice(deviceId: String): Flow<LumoraBaseDevice?>
    suspend fun sendCommand(command: LumoraDeviceCommand): Result<Unit>
    suspend fun refreshDevices()
    suspend fun addDevice(deviceId: String): Result<LumoraBaseDevice>
    suspend fun removeDevice(deviceId: String): Result<Unit>
}

class LumoraDeviceManagerImpl(
    private val repository: LumoraDeviceRepository,
    private val commandSender: LumoraCommandSender,
    private val stateStore: LumoraStateStore,
    private val connectionManager: LumoraConnectionManager
) : LumoraDeviceManager {
    
    override fun observeDevices(): Flow<List<LumoraBaseDevice>> {
        return combine(
            repository.observeDevices(),
            stateStore.observeAllDeviceStates(),
            connectionManager.observeConnectionStatus()
        ) { devices, states, connectionStatus ->
            devices.map { device ->
                device.copy(
                    state = states[device.deviceId] ?: device.state,
                    connectionStatus = connectionStatus
                )
            }
        }
    }
    
    override fun observeDevice(deviceId: String): Flow<LumoraBaseDevice?> {
        return combine(
            repository.observeDevice(deviceId),
            stateStore.observeDeviceState(deviceId)
        ) { device, state ->
            device?.copy(state = state ?: device.state)
        }
    }
    
    override suspend fun sendCommand(command: LumoraDeviceCommand): Result<Unit> {
        return commandSender.sendCommand(command).map { }
    }
    
    override suspend fun refreshDevices() {
        repository.refreshDevices()
    }
    
    override suspend fun addDevice(deviceId: String): Result<LumoraBaseDevice> {
        return repository.addDevice(deviceId)
    }
    
    override suspend fun removeDevice(deviceId: String): Result<Unit> {
        return repository.removeDevice(deviceId)
    }
}
```

### Data Layer

#### Repository

```kotlin
interface LumoraDeviceRepository {
    fun observeDevices(): Flow<List<LumoraBaseDevice>>
    fun observeDevice(deviceId: String): Flow<LumoraBaseDevice?>
    suspend fun refreshDevices()
    suspend fun addDevice(deviceId: String): Result<LumoraBaseDevice>
    suspend fun removeDevice(deviceId: String): Result<Unit>
}

class LumoraDeviceRepositoryImpl(
    private val remoteDataSource: LumoraRemoteDataSource,
    private val localDataSource: LumoraLocalDataSource
) : LumoraDeviceRepository {
    
    override fun observeDevices(): Flow<List<LumoraBaseDevice>> {
        return localDataSource.observeDevices()
    }
    
    override fun observeDevice(deviceId: String): Flow<LumoraBaseDevice?> {
        return localDataSource.observeDevice(deviceId)
    }
    
    override suspend fun refreshDevices() {
        try {
            val remoteDevices = remoteDataSource.getAllDevices().getOrThrow()
            localDataSource.saveDevices(remoteDevices)
        } catch (e: Exception) {
            // Use cached data on error
        }
    }
    
    override suspend fun addDevice(deviceId: String): Result<LumoraBaseDevice> {
        return try {
            val device = remoteDataSource.getDevice(deviceId).getOrThrow()
            localDataSource.saveDevice(device)
            Result.success(device)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun removeDevice(deviceId: String): Result<Unit> {
        return try {
            localDataSource.deleteDevice(deviceId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

#### Data Sources

```kotlin
interface LumoraRemoteDataSource {
    suspend fun getAllDevices(): Result<List<LumoraBaseDevice>>
    suspend fun getDevice(deviceId: String): Result<LumoraBaseDevice>
    suspend fun createDevice(device: LumoraBaseDevice): Result<LumoraBaseDevice>
}

class LumoraRemoteDataSourceImpl(
    private val apiService: LumoraApiService
) : LumoraRemoteDataSource {
    override suspend fun getAllDevices(): Result<List<LumoraBaseDevice>> {
        return apiService.getAllDevices().map { dtos ->
            dtos.map { it.toDomain() }
        }
    }
    
    override suspend fun getDevice(deviceId: String): Result<LumoraBaseDevice> {
        return apiService.getDevice(deviceId).map { it.toDomain() }
    }
}

interface LumoraLocalDataSource {
    fun observeDevices(): Flow<List<LumoraBaseDevice>>
    fun observeDevice(deviceId: String): Flow<LumoraBaseDevice?>
    suspend fun saveDevices(devices: List<LumoraBaseDevice>)
    suspend fun saveDevice(device: LumoraBaseDevice)
    suspend fun deleteDevice(deviceId: String)
}

class LumoraLocalDataSourceImpl(
    private val deviceDao: LumoraDeviceDao
) : LumoraLocalDataSource {
    override fun observeDevices(): Flow<List<LumoraBaseDevice>> {
        return deviceDao.getAllDevices().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun observeDevice(deviceId: String): Flow<LumoraBaseDevice?> {
        return flow {
            emit(deviceDao.getDevice(deviceId)?.toDomain())
        }
    }
    
    override suspend fun saveDevices(devices: List<LumoraBaseDevice>) {
        devices.forEach { deviceDao.insertDevice(it.toEntity()) }
    }
    
    override suspend fun saveDevice(device: LumoraBaseDevice) {
        deviceDao.insertDevice(device.toEntity())
    }
    
    override suspend fun deleteDevice(deviceId: String) {
        deviceDao.getDevice(deviceId)?.let { deviceDao.deleteDevice(it) }
    }
}
```

### Domain Layer

#### Use Cases

```kotlin
class LumoraGetDevicesUseCase(
    private val deviceManager: LumoraDeviceManager
) {
    operator fun invoke(): Flow<List<LumoraBaseDevice>> {
        return deviceManager.observeDevices()
    }
}

class LumoraSendCommandUseCase(
    private val deviceManager: LumoraDeviceManager
) {
    suspend operator fun invoke(command: LumoraDeviceCommand): Result<Unit> {
        return deviceManager.sendCommand(command)
    }
}

class LumoraAddDeviceUseCase(
    private val deviceManager: LumoraDeviceManager
) {
    suspend operator fun invoke(deviceId: String): Result<LumoraBaseDevice> {
        return deviceManager.addDevice(deviceId)
    }
}

class LumoraObserveDeviceStateUseCase(
    private val stateStore: LumoraStateStore
) {
    operator fun invoke(deviceId: String): Flow<LumoraDeviceState?> {
        return stateStore.observeDeviceState(deviceId)
    }
}
```

### Feature Layer

#### Device List Feature

```kotlin
@HiltViewModel
class LumoraDeviceListViewModel @Inject constructor(
    private val getDevicesUseCase: LumoraGetDevicesUseCase,
    private val deviceManager: LumoraDeviceManager
) : ViewModel() {
    
    val devices: StateFlow<List<LumoraBaseDevice>> = getDevicesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val isLoading = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)
    
    fun refreshDevices() {
        viewModelScope.launch {
            isLoading.value = true
            try {
                deviceManager.refreshDevices()
            } catch (e: Exception) {
                error.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }
}

@Composable
fun LumoraDeviceListScreen(
    viewModel: LumoraDeviceListViewModel = hiltViewModel(),
    onDeviceClick: (String) -> Unit
) {
    val devices by viewModel.devices.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("设备列表") })
        }
    ) { padding ->
        if (isLoading) {
            CircularProgressIndicator()
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(devices) { device ->
                    LumoraDeviceListItem(
                        device = device,
                        onClick = { onDeviceClick(device.deviceId) }
                    )
                }
            }
        }
    }
}
```

#### Device Control Feature

```kotlin
@HiltViewModel
class LumoraDeviceControlViewModel @Inject constructor(
    private val sendCommandUseCase: LumoraSendCommandUseCase,
    private val observeDeviceStateUseCase: LumoraObserveDeviceStateUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val deviceId: String = savedStateHandle["deviceId"] ?: ""
    
    val deviceState: StateFlow<LumoraDeviceState?> = observeDeviceStateUseCase(deviceId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    
    fun turnOn() {
        viewModelScope.launch {
            sendCommandUseCase(LumoraTurnOnCommand(deviceId))
        }
    }
    
    fun turnOff() {
        viewModelScope.launch {
            sendCommandUseCase(LumoraTurnOffCommand(deviceId))
        }
    }
    
    fun setValue(parameter: String, value: Any) {
        viewModelScope.launch {
            sendCommandUseCase(LumoraSetValueCommand(deviceId, parameter = parameter, value = value))
        }
    }
}

@Composable
fun LumoraDeviceControlScreen(
    deviceId: String,
    viewModel: LumoraDeviceControlViewModel = hiltViewModel()
) {
    val deviceState by viewModel.deviceState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("设备控制") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            when (deviceState) {
                is LumoraLightState -> {
                    LumoraLightControl(
                        state = deviceState as LumoraLightState,
                        onTurnOn = viewModel::turnOn,
                        onTurnOff = viewModel::turnOff,
                        onBrightnessChange = { viewModel.setValue("brightness", it) }
                    )
                }
                is LumoraAirConditionerState -> {
                    LumoraAirConditionerControl(
                        state = deviceState as LumoraAirConditionerState,
                        onTurnOn = viewModel::turnOn,
                        onTurnOff = viewModel::turnOff,
                        onTemperatureChange = { viewModel.setValue("temp", it) }
                    )
                }
            }
        }
    }
}
```

## Data Models

### Device Entities

```kotlin
@Entity(tableName = "devices")
data class LumoraDeviceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val room: String?,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "device_states")
data class LumoraDeviceStateEntity(
    @PrimaryKey val deviceId: String,
    val status: String,
    val stateJson: String,
    val timestamp: Long
)

@Entity(tableName = "automation_rules")
data class LumoraAutomationRuleEntity(
    @PrimaryKey val id: String,
    val name: String,
    val triggerType: String,
    val triggerCondition: String,
    val actions: String,
    val enabled: Boolean,
    val createdAt: Long
)
```

### DTOs

```kotlin
@Serializable
data class LumoraDeviceDto(
    val id: String,
    val name: String,
    val type: String,
    val room: String?,
    val state: JsonObject
)

@Serializable
data class LumoraCommandDto(
    val command: String,
    val parameters: Map<String, JsonElement>
)
```

### Domain Models

```kotlin
data class LumoraLightDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "light",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraLightState
) : LumoraBaseDevice

data class LumoraAirConditionerDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "air_conditioner",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraAirConditionerState
) : LumoraBaseDevice

data class LumoraCurtainDevice(
    override val deviceId: String,
    override val deviceName: String,
    override val deviceType: String = "curtain",
    override val connectionStatus: LumoraConnectionStatus,
    override val state: LumoraCurtainState
) : LumoraBaseDevice

data class LumoraCurtainState(
    override val status: String,
    override val timestamp: Long,
    val position: Int
) : LumoraDeviceState()
```


## Correctness Properties

*属性（Property）是指在系统所有有效执行过程中都应该保持为真的特征或行为——本质上是关于系统应该做什么的形式化陈述。属性作为人类可读规范和机器可验证正确性保证之间的桥梁。*

### Property 1: 配置持久化往返一致性
*对于任何*配置数据，将其保存到 DataStore 然后读取回来，应该得到等价的值
**验证需求: 2.3**

### Property 2: MQTT 消息发送与接收
*对于任何*有效的设备指令，当通过 MQTT 发送时，应该能够被正确序列化并发送到对应的主题
**验证需求: 4.1**

### Property 3: 设备状态消息解析往返一致性
*对于任何*有效的设备状态对象，序列化为 JSON 然后解析回来，应该得到等价的对象
**验证需求: 4.3, 14.6**

### Property 4: MQTT 连接丢失时自动重连
*对于任何*MQTT 连接丢失事件，ConnectionManager 应该尝试重新连接
**验证需求: 4.5, 15.2**

### Property 5: 心跳机制定期发送
*对于任何*已建立的 MQTT 连接，心跳消息应该按照配置的间隔定期发送
**验证需求: 4.6**

### Property 6: 指令序列化往返一致性
*对于任何*设备指令对象，序列化为 MQTT 消息格式然后反序列化，应该得到等价的指令
**验证需求: 5.3**

### Property 7: 指令队列顺序执行
*对于任何*快速发送的多个指令序列，它们应该按照发送顺序依次执行，不会并发执行
**验证需求: 5.4, 5.5**

### Property 8: 指令执行状态反馈
*对于任何*发送的设备指令，应该提供执行状态反馈（成功、失败或排队中）
**验证需求: 5.6**

### Property 9: 设备状态维护一致性
*对于任何*设备，StateStore 中维护的状态应该与最后一次更新的状态一致
**验证需求: 6.1**

### Property 10: 设备状态通过 Flow 响应式更新
*对于任何*设备状态变化，订阅该设备状态 Flow 的观察者应该收到更新通知
**验证需求: 6.2, 6.6**

### Property 11: MQTT 状态更新立即反映
*对于任何*通过 MQTT 接收的设备状态更新，StateStore 应该在合理时间内（< 500ms）更新本地状态
**验证需求: 6.3, 17.5**

### Property 12: 设备状态本地缓存往返一致性
*对于任何*设备状态，保存到本地数据库然后读取回来，应该得到等价的状态
**验证需求: 6.4**

### Property 13: 应用重启后状态恢复
*对于任何*在应用关闭前存在的设备状态，应用重启后应该能够从缓存中恢复
**验证需求: 6.5**

### Property 14: DeviceManager 缓存优先返回
*对于任何*设备列表请求，如果本地缓存可用，应该优先返回缓存数据
**验证需求: 7.4**

### Property 15: 设备生命周期管理完整性
*对于任何*设备，应该能够完成完整的生命周期：添加 → 连接 → 使用 → 断开 → 移除
**验证需求: 7.5**

### Property 16: Repository 离线时返回缓存数据
*对于任何*数据请求，当网络不可用时，Repository 应该返回本地缓存的数据
**验证需求: 8.4, 15.4**

### Property 17: 网络恢复后数据同步
*对于任何*在离线期间修改的本地数据，当网络恢复时应该同步到远程服务器
**验证需求: 8.5, 15.6**

### Property 18: 离线优先策略
*对于任何*设备列表请求，应该先显示本地数据，然后在后台获取最新数据
**验证需求: 8.6, 16.3, 16.4**

### Property 19: 设备列表显示完整性
*对于任何*已连接的设备，设备列表界面应该显示其名称、类型、连接状态和当前状态
**验证需求: 9.1, 9.2**

### Property 20: 设备状态变化自动更新 UI
*对于任何*设备状态变化，设备列表 UI 应该自动更新以反映新状态
**验证需求: 9.3**

### Property 21: 设备分组正确性
*对于任何*设备列表，设备应该按照房间或类型正确分组，同一组内的设备具有相同的分组属性
**验证需求: 9.6**

### Property 22: 设备控制界面类型匹配
*对于任何*设备类型，打开设备控制界面时应该显示该类型特定的控制组件
**验证需求: 10.1**

### Property 23: 设备设置变更立即发送指令
*对于任何*设备设置的用户变更，应该立即生成并发送相应的设备指令
**验证需求: 10.5**

### Property 24: 指令发送时显示加载状态
*对于任何*发送的设备指令，UI 应该显示加载指示器直到收到状态确认
**验证需求: 10.6**

### Property 25: 指令失败时 UI 状态回滚
*对于任何*失败的设备指令，UI 应该显示错误消息并将界面状态恢复到指令发送前的状态
**验证需求: 10.7**

### Property 26: 设备 ID 添加验证
*对于任何*输入的设备 ID，应该通过后端平台验证其存在性，只有验证通过的设备才能被添加
**验证需求: 11.2, 11.3**

### Property 27: 验证成功的设备添加到列表
*对于任何*通过验证的设备，应该被添加到本地设备列表中
**验证需求: 11.4**

### Property 28: 自动化规则持久化往返一致性
*对于任何*自动化规则，保存到本地存储然后读取回来，应该得到等价的规则
**验证需求: 12.5**

### Property 29: 触发条件满足时执行动作
*对于任何*启用的自动化规则，当其触发条件满足时，应该执行关联的所有动作
**验证需求: 12.6**

### Property 30: 自动化规则可启用禁用
*对于任何*自动化规则，应该能够在启用和禁用状态之间切换
**验证需求: 12.7**

### Property 31: 认证令牌安全存储往返一致性
*对于任何*认证令牌，保存到 DataStore 然后读取回来，应该得到相同的令牌值
**验证需求: 13.2**

### Property 32: 登出时清除本地数据
*对于任何*用户登出操作，应该清除所有本地存储的用户数据和认证信息
**验证需求: 13.6**

### Property 33: 支持所有后端平台设备类型
*对于任何*后端平台定义的 35+ 种设备类型，应用应该能够正确处理和显示
**验证需求: 14.3**

### Property 34: 接收并处理后端状态更新
*对于任何*后端平台发布的设备状态更新消息，应用应该接收并正确处理
**验证需求: 14.4**

### Property 35: MQTT 主题结构一致性
*对于任何*设备通信，使用的 MQTT 主题应该符合后端平台定义的主题结构
**验证需求: 14.5**

### Property 36: 连接丢失时显示状态指示器
*对于任何*MQTT 连接丢失事件，UI 应该显示连接状态指示器
**验证需求: 15.1**

### Property 37: 指数退避重连策略
*对于任何*连接重试序列，重试间隔应该按指数增长（2^n 秒）
**验证需求: 15.2**

### Property 38: 重连次数限制
*对于任何*连接重试序列，应该在达到 5 次尝试后停止自动重连
**验证需求: 15.3**

### Property 39: 离线时指令队列化
*对于任何*在网络不可用时发送的指令，应该被加入队列等待网络恢复后执行
**验证需求: 15.5**

### Property 40: 设备列表本地缓存
*对于任何*获取的设备列表，应该被缓存到本地 Room 数据库
**验证需求: 16.1**

### Property 41: 设备状态本地缓存
*对于任何*设备的最新状态，应该被缓存到本地数据库
**验证需求: 16.2**

### Property 42: 缓存过期策略
*对于任何*缓存的数据，如果超过 24 小时未更新，应该被标记为过期
**验证需求: 16.5**

### Property 43: 过期缓存视觉指示
*对于任何*过期的缓存数据，UI 应该显示视觉指示器提示用户数据可能不是最新的
**验证需求: 16.6**

### Property 44: 状态广播更新本地状态
*对于任何*通过 MQTT 接收的状态更新广播，本地 StateStore 应该更新对应设备的状态
**验证需求: 17.2**

### Property 45: 多用户状态冲突解决
*对于任何*状态冲突情况，应用应该接受服务器状态作为真实来源
**验证需求: 17.3, 17.4**

### Property 46: 网络错误显示友好消息
*对于任何*网络错误，应用应该显示用户友好的错误消息而不是技术性错误代码
**验证需求: 18.1**

### Property 47: 指令失败显示具体原因
*对于任何*失败的设备指令，应用应该显示具体的失败原因
**验证需求: 18.2**

### Property 48: 错误日志记录
*对于任何*发生的错误，应该被记录到日志系统以便调试
**验证需求: 18.4**

### Property 49: UI 响应时间限制
*对于任何*用户点击设备控制操作，UI 应该在 100ms 内响应
**验证需求: 19.1**

### Property 50: 设备列表加载时间限制
*对于任何*设备列表加载操作，应该在 500ms 内显示内容（缓存或新数据）
**验证需求: 19.2**

### Property 51: 网络操作后台执行
*对于任何*网络操作，应该在后台线程执行，不阻塞主线程
**验证需求: 19.3**

### Property 52: 大列表分页加载
*对于任何*超过 50 个设备的列表，应该实现分页加载
**验证需求: 19.4**

### Property 53: 内存使用限制
*对于任何*正常操作场景，应用的内存使用应该保持在 100MB 以下
**验证需求: 19.5**

### Property 54: 重要操作触发触觉反馈
*对于任何*重要的用户操作（如开关设备），应该触发触觉反馈
**验证需求: 20.4**

### Property 55: 交互元素最小触摸目标
*对于任何*可交互的 UI 元素，其触摸目标尺寸应该至少为 48dp
**验证需求: 20.6**



## Error Handling

### Network Errors

**策略**: 优雅降级与用户友好提示

- **连接超时**: 显示"网络连接超时，请检查网络设置"，提供重试按钮
- **无网络连接**: 自动切换到离线模式，显示缓存数据，顶部显示离线指示器
- **服务器错误 (5xx)**: 显示"服务器暂时不可用，请稍后重试"，自动重试 3 次
- **客户端错误 (4xx)**: 根据具体错误码显示相应消息（如 401 提示重新登录）

**实现**:
```kotlin
sealed class LumoraNetworkError : Exception() {
    data class Timeout(override val message: String) : LumoraNetworkError()
    data class NoConnection(override val message: String) : LumoraNetworkError()
    data class ServerError(val code: Int, override val message: String) : LumoraNetworkError()
    data class ClientError(val code: Int, override val message: String) : LumoraNetworkError()
}

class LumoraErrorHandler {
    fun handleNetworkError(error: LumoraNetworkError): String {
        return when (error) {
            is LumoraNetworkError.Timeout -> "网络连接超时，请检查网络设置"
            is LumoraNetworkError.NoConnection -> "无法连接到网络，已切换到离线模式"
            is LumoraNetworkError.ServerError -> "服务器暂时不可用（错误码: ${error.code}），请稍后重试"
            is LumoraNetworkError.ClientError -> when (error.code) {
                401 -> "登录已过期，请重新登录"
                403 -> "没有权限执行此操作"
                404 -> "请求的资源不存在"
                else -> "请求失败（错误码: ${error.code}）"
            }
        }
    }
}
```

### MQTT Connection Errors

**策略**: 自动重连与状态透明化

- **连接失败**: 使用指数退避策略自动重连（最多 5 次）
- **认证失败**: 提示用户检查 MQTT 凭据配置
- **订阅失败**: 记录错误并在连接恢复后重新订阅
- **发布失败**: 将消息加入队列，连接恢复后重新发送

**实现**:
```kotlin
sealed class LumoraMqttError : Exception() {
    object ConnectionFailed : LumoraMqttError()
    object AuthenticationFailed : LumoraMqttError()
    data class SubscriptionFailed(val topic: String) : LumoraMqttError()
    data class PublishFailed(val topic: String, val payload: String) : LumoraMqttError()
}

class LumoraMqttErrorHandler(
    private val connectionManager: LumoraConnectionManager
) {
    suspend fun handleMqttError(error: LumoraMqttError) {
        when (error) {
            is LumoraMqttError.ConnectionFailed -> {
                connectionManager.reconnectWithBackoff()
            }
            is LumoraMqttError.AuthenticationFailed -> {
                // Notify user to check credentials
            }
            is LumoraMqttError.SubscriptionFailed -> {
                // Log and retry on reconnection
            }
            is LumoraMqttError.PublishFailed -> {
                // Queue message for retry
            }
        }
    }
}
```

### Device Command Errors

**策略**: 即时反馈与状态回滚

- **设备离线**: 显示"设备当前离线，无法执行操作"
- **指令超时**: 显示"设备响应超时，请重试"，UI 状态回滚
- **指令被拒绝**: 显示具体拒绝原因（如"设备正忙"、"参数无效"）
- **状态不一致**: 从服务器重新获取设备状态并更新 UI

**实现**:
```kotlin
sealed class LumoraCommandError : Exception() {
    data class DeviceOffline(val deviceId: String) : LumoraCommandError()
    data class CommandTimeout(val deviceId: String) : LumoraCommandError()
    data class CommandRejected(val deviceId: String, val reason: String) : LumoraCommandError()
    data class StateInconsistent(val deviceId: String) : LumoraCommandError()
}

class LumoraCommandErrorHandler(
    private val stateStore: LumoraStateStore
) {
    suspend fun handleCommandError(error: LumoraCommandError): String {
        return when (error) {
            is LumoraCommandError.DeviceOffline -> {
                "设备 ${error.deviceId} 当前离线，无法执行操作"
            }
            is LumoraCommandError.CommandTimeout -> {
                "设备 ${error.deviceId} 响应超时，请重试"
            }
            is LumoraCommandError.CommandRejected -> {
                "操作被拒绝: ${error.reason}"
            }
            is LumoraCommandError.StateInconsistent -> {
                // Refresh state from server
                "设备状态已更新，请重试"
            }
        }
    }
}
```

### Data Persistence Errors

**策略**: 数据完整性保护

- **数据库写入失败**: 重试 3 次，失败后通知用户
- **数据库读取失败**: 返回空数据或默认值，记录错误
- **数据迁移失败**: 清除旧数据，使用新架构
- **缓存损坏**: 清除缓存，从服务器重新获取

**实现**:
```kotlin
sealed class LumoraPersistenceError : Exception() {
    data class WriteFailed(val entity: String) : LumoraPersistenceError()
    data class ReadFailed(val entity: String) : LumoraPersistenceError()
    object MigrationFailed : LumoraPersistenceError()
    object CacheCorrupted : LumoraPersistenceError()
}

class LumoraPersistenceErrorHandler(
    private val database: LumoraDatabase
) {
    suspend fun handlePersistenceError(error: LumoraPersistenceError) {
        when (error) {
            is LumoraPersistenceError.WriteFailed -> {
                // Retry with exponential backoff
            }
            is LumoraPersistenceError.ReadFailed -> {
                // Return empty data and log error
            }
            is LumoraPersistenceError.MigrationFailed -> {
                // Clear old data and use new schema
                database.clearAllTables()
            }
            is LumoraPersistenceError.CacheCorrupted -> {
                // Clear cache and refetch from server
                database.clearAllTables()
            }
        }
    }
}
```

### Crash Reporting

**策略**: 自动收集与用户反馈

- 集成 Firebase Crashlytics 或类似服务
- 自动收集崩溃堆栈和设备信息
- 提供用户反馈入口，允许附加问题描述
- 敏感信息（如认证令牌）在上报前脱敏

**实现**:
```kotlin
class LumoraCrashReporter {
    fun reportCrash(throwable: Throwable, context: Map<String, String>) {
        // Remove sensitive information
        val sanitizedContext = context.filterKeys { 
            it !in listOf("auth_token", "password", "api_key") 
        }
        
        // Report to crash reporting service
        FirebaseCrashlytics.getInstance().apply {
            setCustomKeys(sanitizedContext)
            recordException(throwable)
        }
    }
    
    fun setUserIdentifier(userId: String) {
        // Use hashed user ID for privacy
        val hashedUserId = userId.hashCode().toString()
        FirebaseCrashlytics.getInstance().setUserId(hashedUserId)
    }
}
```

## Testing Strategy

### 双重测试方法

本项目采用**单元测试**和**属性测试**相结合的策略，确保全面的代码覆盖和正确性验证。

**单元测试**:
- 验证特定示例、边界情况和错误条件
- 测试组件之间的集成点
- 快速执行，提供即时反馈

**属性测试**:
- 验证跨所有输入的通用属性
- 通过随机化实现全面的输入覆盖
- 发现边界情况和意外行为

两者互补：单元测试捕获具体错误，属性测试验证通用正确性。

### 属性测试配置

**测试库选择**: 使用 [Kotest Property Testing](https://kotest.io/docs/proptest/property-based-testing.html) 框架

**配置要求**:
- 每个属性测试最少运行 **100 次迭代**（由于随机化）
- 每个测试必须引用设计文档中的属性
- 标签格式: `@Tag("Feature: lumora-android-app, Property N: [property_text]")`

**示例**:
```kotlin
class LumoraStateStorePropertyTest : StringSpec({
    "Property 12: 设备状态本地缓存往返一致性" {
        checkAll(100, Arb.deviceState()) { state ->
            val stateStore = LumoraStateStoreImpl(stateDao, mqttClient)
            val deviceId = "test_device_${UUID.randomUUID()}"
            
            // Save state
            stateStore.updateDeviceState(deviceId, state)
            
            // Retrieve state
            val retrievedState = stateStore.getDeviceState(deviceId)
            
            // Verify equivalence
            retrievedState shouldBe state
        }
    }
})
```

### 测试层次结构

#### 1. Core Layer Tests

**单元测试**:
- `LumoraNetworkModuleTest`: 测试 Retrofit 配置和 API 调用
- `LumoraDatabaseModuleTest`: 测试 Room DAO 操作
- `LumoraDataStoreModuleTest`: 测试配置读写

**属性测试**:
- **Property 1**: 配置持久化往返一致性
- **Property 31**: 认证令牌安全存储往返一致性

#### 2. IoT Layer Tests

**单元测试**:
- `LumoraMqttClientTest`: 测试 MQTT 连接、订阅、发布
- `LumoraCommandSenderTest`: 测试指令序列化和发送
- `LumoraStateStoreTest`: 测试状态存储和检索
- `LumoraConnectionManagerTest`: 测试连接管理和重连逻辑

**属性测试**:
- **Property 3**: 设备状态消息解析往返一致性
- **Property 4**: MQTT 连接丢失时自动重连
- **Property 5**: 心跳机制定期发送
- **Property 6**: 指令序列化往返一致性
- **Property 7**: 指令队列顺序执行
- **Property 8**: 指令执行状态反馈
- **Property 9-13**: StateStore 相关属性
- **Property 37-38**: 重连策略属性

#### 3. Data Layer Tests

**单元测试**:
- `LumoraDeviceRepositoryTest`: 测试 Repository 协调逻辑
- `LumoraRemoteDataSourceTest`: 测试远程 API 调用（使用 MockWebServer）
- `LumoraLocalDataSourceTest`: 测试本地数据库操作

**属性测试**:
- **Property 16**: Repository 离线时返回缓存数据
- **Property 17**: 网络恢复后数据同步
- **Property 18**: 离线优先策略
- **Property 40-43**: 缓存相关属性

#### 4. Domain Layer Tests

**单元测试**:
- `LumoraGetDevicesUseCaseTest`: 测试获取设备列表用例
- `LumoraSendCommandUseCaseTest`: 测试发送指令用例
- `LumoraAddDeviceUseCaseTest`: 测试添加设备用例

**属性测试**:
- 用例层主要通过集成测试验证，确保与 Repository 和 DeviceManager 的正确交互

#### 5. Feature Layer Tests

**单元测试**:
- `LumoraDeviceListViewModelTest`: 测试设备列表 ViewModel 逻辑
- `LumoraDeviceControlViewModelTest`: 测试设备控制 ViewModel 逻辑
- UI 测试使用 Compose Testing 框架

**属性测试**:
- **Property 19-21**: 设备列表显示属性
- **Property 22-25**: 设备控制属性
- **Property 49-50**: UI 响应时间属性

### 集成测试

**端到端流程测试**:
- 用户登录 → 查看设备列表 → 控制设备 → 查看状态更新
- 添加设备 → 验证 → 添加到列表 → 控制新设备
- 创建自动化规则 → 触发条件 → 验证动作执行
- 离线操作 → 网络恢复 → 数据同步

**MQTT 集成测试**:
- 使用嵌入式 MQTT Broker（如 Moquette）进行测试
- 验证消息发送、接收、订阅、取消订阅
- 测试连接丢失和重连场景

**数据库集成测试**:
- 使用内存数据库进行测试
- 验证数据迁移逻辑
- 测试并发访问场景

### 性能测试

**响应时间测试**:
- 使用 JMH (Java Microbenchmark Harness) 测试关键路径性能
- 验证 Property 49-50（UI 响应时间限制）

**内存测试**:
- 使用 LeakCanary 检测内存泄漏
- 使用 Android Profiler 监控内存使用
- 验证 Property 53（内存使用限制）

**网络测试**:
- 使用 MockWebServer 模拟慢速网络
- 测试超时和重试逻辑

### 测试覆盖率目标

- **代码覆盖率**: 最低 80%
- **分支覆盖率**: 最低 70%
- **关键路径覆盖率**: 100%（设备控制、状态同步、错误处理）

### 持续集成

**CI 流程**:
1. 代码提交触发 CI 构建
2. 运行所有单元测试和属性测试
3. 生成测试覆盖率报告
4. 运行静态代码分析（Detekt, Lint）
5. 构建 APK 并运行 UI 测试
6. 失败时阻止合并，成功时允许合并

**工具**:
- GitHub Actions 或 GitLab CI
- JaCoCo 用于覆盖率报告
- Detekt 用于 Kotlin 代码质量检查
- Android Lint 用于 Android 特定问题检查

### 测试数据生成

**Arbitrary 生成器**:
```kotlin
// Device state generators
fun Arb.Companion.deviceState(): Arb<LumoraDeviceState> = arbitrary {
    when (it.random.nextInt(3)) {
        0 -> LumoraLightState(
            status = Arb.string().bind(),
            timestamp = Arb.long().bind(),
            brightness = Arb.int(0..100).bind(),
            color = Arb.string().bind()
        )
        1 -> LumoraAirConditionerState(
            status = Arb.string().bind(),
            timestamp = Arb.long().bind(),
            temp = Arb.int(16..30).bind(),
            mode = Arb.element(listOf("cool", "heat", "fan")).bind(),
            fanSpeed = Arb.element(listOf("low", "medium", "high")).bind(),
            swing = Arb.bool().bind()
        )
        else -> LumoraCurtainState(
            status = Arb.string().bind(),
            timestamp = Arb.long().bind(),
            position = Arb.int(0..100).bind()
        )
    }
}

// Device command generators
fun Arb.Companion.deviceCommand(): Arb<LumoraDeviceCommand> = arbitrary {
    val deviceId = Arb.uuid().bind().toString()
    when (it.random.nextInt(3)) {
        0 -> LumoraTurnOnCommand(deviceId)
        1 -> LumoraTurnOffCommand(deviceId)
        else -> LumoraSetValueCommand(
            deviceId = deviceId,
            parameter = Arb.string().bind(),
            value = Arb.int().bind()
        )
    }
}
```

### 测试最佳实践

1. **隔离性**: 每个测试应该独立，不依赖其他测试的执行顺序
2. **可重复性**: 测试结果应该可重复，不受外部因素影响
3. **快速执行**: 单元测试应该在秒级完成，集成测试在分钟级完成
4. **清晰命名**: 测试名称应该清楚描述测试内容和预期结果
5. **最小化 Mock**: 优先使用真实实现，只在必要时使用 Mock
6. **测试金字塔**: 大量单元测试，适量集成测试，少量 UI 测试

