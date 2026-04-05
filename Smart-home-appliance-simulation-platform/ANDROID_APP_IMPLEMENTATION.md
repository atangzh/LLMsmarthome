# 智能家居Android App 实现文档

## 项目概述

开发一个Android移动应用，通过MQTT协议连接智能家居仿真平台，实现对35+种智能设备的实时监控和控制。

### 技术栈
- **语言**: Kotlin
- **UI框架**: Jetpack Compose
- **架构**: MVVM + Clean Architecture
- **通信**: MQTT (Eclipse Paho) + Retrofit
- **依赖注入**: Hilt
- **异步**: Coroutines + Flow
- **最低SDK**: Android 8.0 (API 26)
- **目标SDK**: Android 14 (API 34)

---

## 一、项目结构

```
SmartHomeApp/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/smarthome/
│   │   │   │   ├── data/
│   │   │   │   │   ├── model/           # 数据模型
│   │   │   │   │   ├── mqtt/            # MQTT客户端
│   │   │   │   │   ├── api/             # REST API
│   │   │   │   │   └── repository/      # 数据仓库
│   │   │   │   ├── domain/
│   │   │   │   │   ├── usecase/         # 业务用例
│   │   │   │   │   └── model/           # 领域模型
│   │   │   │   ├── ui/
│   │   │   │   │   ├── home/            # 首页
│   │   │   │   │   ├── device/          # 设备控制
│   │   │   │   │   ├── settings/        # 设置
│   │   │   │   │   ├── components/      # 通用组件
│   │   │   │   │   └── theme/           # 主题
│   │   │   │   ├── di/                  # 依赖注入
│   │   │   │   └── util/                # 工具类
│   │   │   └── res/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
└── build.gradle.kts
```

---

## 二、依赖配置

### build.gradle.kts (Project)
```kotlin
plugins {
    id("com.android.application") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.20" apply false
    id("com.google.dagger.hilt.android") version "2.48" apply false
}
```

### build.gradle.kts (App)
```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.dagger.hilt.android")
    kotlin("kapt")
}

android {
    namespace = "com.smarthome"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.smarthome"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.4"
    }
}

dependencies {
    // Compose
    implementation(platform("androidx.compose:compose-bom:2023.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.activity:activity-compose:1.8.1")
    implementation("androidx.navigation:navigation-compose:2.7.5")
    
    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.6.2")
    
    // Hilt
    implementation("com.google.dagger:hilt-android:2.48")
    kapt("com.google.dagger:hilt-compiler:2.48")
    implementation("androidx.hilt:hilt-navigation-compose:1.1.0")
    
    // MQTT
    implementation("org.eclipse.paho:org.eclipse.paho.client.mqttv3:1.2.5")
    implementation("org.eclipse.paho:org.eclipse.paho.android.service:1.1.1")
    
    // Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    
    // Gson
    implementation("com.google.code.gson:gson:2.10.1")
}
```

---

## 三、数据模型定义

### Device.kt
```kotlin
package com.smarthome.data.model

import com.google.gson.annotations.SerializedName

data class Device(
    @SerializedName("deviceId")
    val id: String,
    
    @SerializedName("type")
    val type: DeviceType,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("status")
    val status: String, // "on" or "off"
    
    @SerializedName("properties")
    val properties: Map<String, Any>? = null,
    
    @SerializedName("timestamp")
    val timestamp: Long = System.currentTimeMillis()
)

enum class DeviceType(val displayName: String, val icon: String) {
    CEILING_LIGHT("智能顶灯", "💡"),
    LIGHT_STRIP("智能灯带", "🌈"),
    DESK_LAMP("智能台灯", "🔦"),
    CURTAIN("智能窗帘", "🪟"),
    AIR_CONDITIONER("智能空调", "❄️"),
    AIR_PURIFIER("空气净化器", "🌬️"),
    HUMIDIFIER("加湿器", "💧"),
    HEATER("电暖器", "🔥"),
    SMART_LOCK("智能门锁", "🔐"),
    CAMERA("智能摄像头", "📹"),
    SMOKE_DETECTOR("烟雾探测器", "🚨"),
    MOTION_SENSOR("人体感应器", "👁️"),
    REFRIGERATOR("智能冰箱", "🧊"),
    WATER_HEATER("热水器", "🚿"),
    WASHING_MACHINE("洗衣机", "🧺"),
    SMART_TV("智能电视", "📺"),
    SPEAKER("智能音箱", "🔊"),
    // ... 其他设备类型
}

data class DeviceCommand(
    val command: String,
    val params: Map<String, Any>
)

data class DeviceCategory(
    val name: String,
    val icon: String,
    val devices: List<Device>
)
```

---

## 四、MQTT客户端实现

### MqttManager.kt
```kotlin
package com.smarthome.data.mqtt

import android.content.Context
import com.google.gson.Gson
import com.smarthome.data.model.Device
import com.smarthome.data.model.DeviceCommand
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import org.eclipse.paho.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MqttManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    private var mqttClient: MqttAndroidClient? = null
    
    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState
    
    private val _deviceUpdates = MutableStateFlow<Device?>(null)
    val deviceUpdates: StateFlow<Device?> = _deviceUpdates
    
    companion object {
        private const val TOPIC_STATUS = "smarthome/devices/+/status"
        private const val TOPIC_COMMAND_PREFIX = "smarthome/devices/"
        private const val TOPIC_COMMAND_SUFFIX = "/command"
        private const val QOS = 1
    }
    
    fun connect(
        serverUri: String,
        clientId: String = "android_${System.currentTimeMillis()}",
        username: String? = null,
        password: String? = null
    ) {
        try {
            mqttClient = MqttAndroidClient(context, serverUri, clientId).apply {
                setCallback(object : MqttCallback {
                    override fun connectionLost(cause: Throwable?) {
                        _connectionState.value = ConnectionState.DISCONNECTED
                    }
                    
                    override fun messageArrived(topic: String?, message: MqttMessage?) {
                        message?.let { handleMessage(topic, it) }
                    }
                    
                    override fun deliveryComplete(token: IMqttDeliveryToken?) {}
                })
            }
            
            val options = MqttConnectOptions().apply {
                isCleanSession = true
                isAutomaticReconnect = true
                connectionTimeout = 10
                keepAliveInterval = 60
                username?.let { userName = it }
                password?.let { setPassword(it.toCharArray()) }
            }
            
            _connectionState.value = ConnectionState.CONNECTING
            
            mqttClient?.connect(options, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    _connectionState.value = ConnectionState.CONNECTED
                    subscribeToDeviceUpdates()
                }
                
                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    _connectionState.value = ConnectionState.ERROR(exception?.message ?: "连接失败")
                }
            })
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.ERROR(e.message ?: "未知错误")
        }
    }
    
    private fun subscribeToDeviceUpdates() {
        mqttClient?.subscribe(TOPIC_STATUS, QOS, null, object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {
                // 订阅成功
            }
            
            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                // 订阅失败
            }
        })
    }
    
    private fun handleMessage(topic: String?, message: MqttMessage) {
        try {
            val payload = String(message.payload)
            val device = gson.fromJson(payload, Device::class.java)
            _deviceUpdates.value = device
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun sendCommand(deviceId: String, command: DeviceCommand) {
        val topic = "$TOPIC_COMMAND_PREFIX$deviceId$TOPIC_COMMAND_SUFFIX"
        val payload = gson.toJson(command)
        val message = MqttMessage(payload.toByteArray()).apply {
            qos = QOS
        }
        
        mqttClient?.publish(topic, message, null, object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {
                // 发送成功
            }
            
            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                // 发送失败
            }
        })
    }
    
    fun disconnect() {
        mqttClient?.disconnect()
        _connectionState.value = ConnectionState.DISCONNECTED
    }
}

sealed class ConnectionState {
    object DISCONNECTED : ConnectionState()
    object CONNECTING : ConnectionState()
    object CONNECTED : ConnectionState()
    data class ERROR(val message: String) : ConnectionState()
}
```

---

## 五、Repository层实现

### DeviceRepository.kt
```kotlin
package com.smarthome.data.repository

import com.smarthome.data.api.SmartHomeApi
import com.smarthome.data.model.Device
import com.smarthome.data.model.DeviceCommand
import com.smarthome.data.mqtt.MqttManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceRepository @Inject constructor(
    private val mqttManager: MqttManager,
    private val api: SmartHomeApi
) {
    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    val devices: StateFlow<List<Device>> = _devices
    
    val connectionState = mqttManager.connectionState
    
    init {
        // 监听MQTT设备更新
        observeDeviceUpdates()
    }
    
    private fun observeDeviceUpdates() {
        // 在ViewModel中通过Flow收集
    }
    
    suspend fun fetchDevices(): Result<List<Device>> {
        return try {
            val deviceList = api.getDevices()
            _devices.value = deviceList
            Result.success(deviceList)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun connectToMqtt(serverUri: String, username: String? = null, password: String? = null) {
        mqttManager.connect(serverUri, username = username, password = password)
    }
    
    fun sendCommand(deviceId: String, command: String, params: Map<String, Any>) {
        val deviceCommand = DeviceCommand(command, params)
        mqttManager.sendCommand(deviceId, deviceCommand)
    }
    
    fun updateDeviceLocally(device: Device) {
        val currentDevices = _devices.value.toMutableList()
        val index = currentDevices.indexOfFirst { it.id == device.id }
        if (index != -1) {
            currentDevices[index] = device
            _devices.value = currentDevices
        }
    }
    
    fun getDeviceById(deviceId: String): Device? {
        return _devices.value.find { it.id == deviceId }
    }
    
    fun getDevicesByCategory(): Map<String, List<Device>> {
        return _devices.value.groupBy { it.type.name }
    }
}
```

---

## 六、ViewModel实现

### HomeViewModel.kt
```kotlin
package com.smarthome.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smarthome.data.model.Device
import com.smarthome.data.mqtt.ConnectionState
import com.smarthome.data.repository.DeviceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: DeviceRepository
) : ViewModel() {
    
    val devices: StateFlow<List<Device>> = repository.devices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val connectionState: StateFlow<ConnectionState> = repository.connectionState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConnectionState.DISCONNECTED)
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        loadDevices()
        observeMqttUpdates()
    }
    
    private fun loadDevices() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.fetchDevices()
                .onSuccess {
                    _uiState.update { state -> state.copy(isLoading = false, error = null) }
                }
                .onFailure { error ->
                    _uiState.update { state -> 
                        state.copy(isLoading = false, error = error.message)
                    }
                }
        }
    }
    
    private fun observeMqttUpdates() {
        // 在实际实现中，通过repository的Flow收集MQTT更新
    }
    
    fun connectToMqtt(serverUri: String) {
        repository.connectToMqtt(serverUri)
    }
    
    fun refreshDevices() {
        loadDevices()
    }
    
    fun getDevicesByCategory(): Map<String, List<Device>> {
        return repository.getDevicesByCategory()
    }
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)
```

### DeviceControlViewModel.kt
```kotlin
package com.smarthome.ui.device

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smarthome.data.model.Device
import com.smarthome.data.repository.DeviceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeviceControlViewModel @Inject constructor(
    private val repository: DeviceRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val deviceId: String = checkNotNull(savedStateHandle["deviceId"])
    
    val device: StateFlow<Device?> = repository.devices
        .map { devices -> devices.find { it.id == deviceId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    
    fun sendCommand(command: String, params: Map<String, Any>) {
        repository.sendCommand(deviceId, command, params)
    }
    
    // 设备特定控制方法
    fun togglePower() {
        device.value?.let { currentDevice ->
            val newStatus = if (currentDevice.status == "on") "off" else "on"
            sendCommand("power", mapOf("status" to (newStatus == "on")))
        }
    }
    
    fun setBrightness(brightness: Int) {
        sendCommand("set_brightness", mapOf("brightness" to brightness))
    }
    
    fun setTemperature(temp: Int) {
        sendCommand("set_temp", mapOf("temp" to temp))
    }
    
    fun setColorTemp(colorTemp: String) {
        sendCommand("set_color_temp", mapOf("colorTemp" to colorTemp))
    }
}
```

---

## 七、Compose UI实现

### HomeScreen.kt
```kotlin
package com.smarthome.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smarthome.data.model.Device
import com.smarthome.data.mqtt.ConnectionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onDeviceClick: (String) -> Unit,
    onSettingsClick: () -> Unit
) {
    val devices by viewModel.devices.collectAsState()
    val connectionState by viewModel.connectionState.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("智能家居") },
                actions = {
                    ConnectionStatusIndicator(connectionState)
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, "设置")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.refreshDevices() }) {
                Icon(Icons.Default.Refresh, "刷新")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.error != null -> {
                    ErrorView(
                        message = uiState.error!!,
                        onRetry = { viewModel.refreshDevices() }
                    )
                }
                devices.isEmpty() -> {
                    EmptyDeviceView()
                }
                else -> {
                    DeviceList(
                        devices = devices,
                        onDeviceClick = onDeviceClick
                    )
                }
            }
        }
    }
}

@Composable
fun ConnectionStatusIndicator(state: ConnectionState) {
    val (icon, color, text) = when (state) {
        ConnectionState.CONNECTED -> Triple(Icons.Default.CheckCircle, MaterialTheme.colorScheme.primary, "已连接")
        ConnectionState.CONNECTING -> Triple(Icons.Default.Refresh, MaterialTheme.colorScheme.secondary, "连接中")
        ConnectionState.DISCONNECTED -> Triple(Icons.Default.Cancel, MaterialTheme.colorScheme.error, "未连接")
        is ConnectionState.ERROR -> Triple(Icons.Default.Warning, MaterialTheme.colorScheme.error, "错误")
    }
    
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun DeviceList(
    devices: List<Device>,
    onDeviceClick: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 按类别分组显示
        val groupedDevices = devices.groupBy { it.type }
        
        groupedDevices.forEach { (type, deviceList) ->
            item {
                Text(
                    text = "${type.icon} ${type.displayName}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            
            items(deviceList) { device ->
                DeviceCard(
                    device = device,
                    onClick = { onDeviceClick(device.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceCard(
    device: Device,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = device.type.icon,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = device.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (device.status == "on") "开启" else "关闭",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (device.status == "on") 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "查看详情"
            )
        }
    }
}
```

### DeviceControlScreen.kt (示例：智能灯控制)
```kotlin
package com.smarthome.ui.device

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceControlScreen(
    deviceId: String,
    onBackClick: () -> Unit,
    viewModel: DeviceControlViewModel = hiltViewModel()
) {
    val device by viewModel.device.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(device?.name ?: "设备控制") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                }
            )
        }
    ) { padding ->
        device?.let { currentDevice ->
            when (currentDevice.type) {
                DeviceType.CEILING_LIGHT, 
                DeviceType.DESK_LAMP -> LightControl(currentDevice, viewModel)
                DeviceType.AIR_CONDITIONER -> AirConditionerControl(currentDevice, viewModel)
                DeviceType.CURTAIN -> CurtainControl(currentDevice, viewModel)
                DeviceType.CAMERA -> CameraControl(currentDevice, viewModel)
                // ... 其他设备类型
                else -> GenericDeviceControl(currentDevice, viewModel)
            }
        } ?: Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

@Composable
fun LightControl(
    device: Device,
    viewModel: DeviceControlViewModel
) {
    var brightness by remember { mutableStateOf(device.properties?.get("brightness") as? Int ?: 100) }
    var colorTemp by remember { mutableStateOf(device.properties?.get("colorTemp") as? String ?: "warm") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 电源开关
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("电源", style = MaterialTheme.typography.titleMedium)
                Switch(
                    checked = device.status == "on",
                    onCheckedChange = { viewModel.togglePower() }
                )
            }
        }
        
        // 亮度控制
        if (device.status == "on") {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("亮度: $brightness%", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = brightness.toFloat(),
                        onValueChange = { brightness = it.toInt() },
                        onValueChangeFinished = {
                            viewModel.setBrightness(brightness)
                        },
                        valueRange = 0f..100f
                    )
                }
            }
            
            // 色温控制
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("色温", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = colorTemp == "warm",
                            onClick = {
                                colorTemp = "warm"
                                viewModel.setColorTemp("warm")
                            },
                            label = { Text("暖光") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = colorTemp == "natural",
                            onClick = {
                                colorTemp = "natural"
                                viewModel.setColorTemp("natural")
                            },
                            label = { Text("自然光") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = colorTemp == "cold",
                            onClick = {
                                colorTemp = "cold"
                                viewModel.setColorTemp("cold")
                            },
                            label = { Text("冷光") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
```

---

## 八、导航配置

### Navigation.kt
```kotlin
package com.smarthome.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smarthome.ui.device.DeviceControlScreen
import com.smarthome.ui.home.HomeScreen
import com.smarthome.ui.settings.SettingsScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object DeviceControl : Screen("device/{deviceId}") {
        fun createRoute(deviceId: String) = "device/$deviceId"
    }
    object Settings : Screen("settings")
}

@Composable
fun SmartHomeNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onDeviceClick = { deviceId ->
                    navController.navigate(Screen.DeviceControl.createRoute(deviceId))
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
        
        composable(
            route = Screen.DeviceControl.route,
            arguments = listOf(navArgument("deviceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getString("deviceId") ?: return@composable
            DeviceControlScreen(
                deviceId = deviceId,
                onBackClick = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
```

---

## 九、依赖注入配置

### AppModule.kt
```kotlin
package com.smarthome.di

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.smarthome.data.api.SmartHomeApi
import com.smarthome.data.mqtt.MqttManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }
    
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
    
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl("http://192.168.1.100:8080/") // 替换为实际后端地址
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }
    
    @Provides
    @Singleton
    fun provideSmartHomeApi(retrofit: Retrofit): SmartHomeApi {
        return retrofit.create(SmartHomeApi::class.java)
    }
    
    @Provides
    @Singleton
    fun provideMqttManager(
        @ApplicationContext context: Context,
        gson: Gson
    ): MqttManager {
        return MqttManager(context, gson)
    }
}
```

---

## 十、REST API接口定义

### SmartHomeApi.kt
