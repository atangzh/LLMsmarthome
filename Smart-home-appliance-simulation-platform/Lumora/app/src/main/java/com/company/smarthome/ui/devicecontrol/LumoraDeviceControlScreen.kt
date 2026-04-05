package com.company.smarthome.ui.devicecontrol

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LumoraDeviceControlScreen(
    deviceId: String,
    onNavigateBack: () -> Unit,
    viewModel: LumoraDeviceControlViewModel = hiltViewModel()
) {
    val deviceEntity by viewModel.deviceEntity.collectAsState()
    val deviceState by viewModel.deviceState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    
    LaunchedEffect(errorMessage) {
        errorMessage?.let { msg ->
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    message = msg,
                    duration = SnackbarDuration.Short
                )
                viewModel.clearError()
            }
        }
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(deviceEntity?.name ?: "设备控制") },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text("返回")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                deviceEntity != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "设备名称: ${deviceEntity?.name}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        
                        Text(
                            text = "设备类型: ${deviceEntity?.type?.let { getDeviceTypeDisplayName(it) } ?: "未知"}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        deviceEntity?.room?.let { room ->
                            Text(
                                text = "位置: $room",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        
                        Divider()
                        
                        Text(
                            text = "设备状态",
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        // Display device state with Chinese translation
                        val translatedState = DeviceStateTranslator.translateState(deviceState)
                        if (translatedState.isEmpty()) {
                            Text(
                                text = "暂无状态信息",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            translatedState.forEach { (key, value) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        
                        Divider()
                        
                        Text(
                            text = "设备控制",
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.turnOn() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("开启")
                            }
                            
                            Button(
                                onClick = { viewModel.turnOff() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("关闭")
                            }
                        }
                        
                        // Type-specific controls
                        when (deviceEntity?.type) {
                            "ceiling_light", "desk_lamp", "light_strip", "floor_strip", "sleep_aid_lamp" -> {
                                Text("亮度控制")
                                var brightness by remember { mutableStateOf(50f) }
                                Slider(
                                    value = brightness,
                                    onValueChange = { brightness = it },
                                    onValueChangeFinished = { 
                                        viewModel.setBrightness(brightness.toInt()) 
                                    },
                                    valueRange = 0f..100f
                                )
                                Text("${brightness.toInt()}%")
                            }
                            "air_conditioner" -> {
                                Text("温度控制")
                                var temp by remember { mutableStateOf(25) }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(onClick = { 
                                        temp = (temp - 1).coerceIn(16, 30)
                                        viewModel.setTemperature(temp)
                                    }) {
                                        Text("-")
                                    }
                                    Text(
                                        text = "${temp}°C",
                                        style = MaterialTheme.typography.headlineMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(onClick = { 
                                        temp = (temp + 1).coerceIn(16, 30)
                                        viewModel.setTemperature(temp)
                                    }) {
                                        Text("+")
                                    }
                                }
                            }
                            else -> {
                                Text(
                                    text = "该设备类型暂不支持更多控制",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                else -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("设备未找到")
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onNavigateBack) {
                            Text("返回")
                        }
                    }
                }
            }
        }
    }
}

/**
 * Get display name for device type
 */
private fun getDeviceTypeDisplayName(type: String): String {
    return when (type) {
        // 照明设备
        "air_conditioner" -> "空调"
        "ceiling_light" -> "吊灯"
        "desk_lamp" -> "台灯"
        "light_strip" -> "灯带"
        "floor_strip" -> "地脚灯带"
        "sleep_aid_lamp" -> "助眠灯"
        "ambilight" -> "氛围灯"
        
        // 窗帘和遮阳
        "curtain" -> "窗帘"
        "window_tint" -> "智能调光玻璃"
        "window_actuator" -> "窗户执行器"
        
        // 环境控制
        "air_purifier" -> "空气净化器"
        "humidifier" -> "加湿器"
        "heater" -> "加热器"
        "air_monitor" -> "空气监测器"
        
        // 安防设备
        "smart_lock" -> "智能锁"
        "camera" -> "摄像头"
        "smoke_detector" -> "烟雾探测器"
        "motion_sensor" -> "运动传感器"
        "door_sensor" -> "门窗传感器"
        "water_leak_sensor" -> "漏水传感器"
        "vibration_sensor" -> "震动传感器"
        "smart_doorbell" -> "智能门铃"
        "smart_safe" -> "智能保险箱"
        
        // 娱乐设备
        "smart_tv" -> "智能电视"
        "smart_speaker" -> "智能音箱"
        "projector_screen" -> "投影幕布"
        "smart_mirror" -> "智能镜子"
        
        // 厨房设备
        "refrigerator" -> "冰箱"
        "coffee_maker" -> "咖啡机"
        "smart_oven" -> "智能烤箱"
        
        // 浴室设备
        "water_heater" -> "热水器"
        "smart_toilet" -> "智能马桶"
        "towel_heater" -> "毛巾加热器"
        "smart_bathtub" -> "智能浴缸"
        
        // 洗衣设备
        "washing_machine" -> "洗衣机"
        "laundry_center" -> "洗衣中心"
        
        // 其他
        "smart_bike" -> "智能单车"
        
        else -> type
    }
}
