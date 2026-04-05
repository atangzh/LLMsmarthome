package com.company.smarthome.ui.devicediscovery

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * Device Discovery Screen
 * 
 * Shows available devices from the simulator platform
 * and allows users to add them to their device list.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LumoraDeviceDiscoveryScreen(
    onNavigateBack: () -> Unit,
    viewModel: LumoraDeviceDiscoveryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("发现设备") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.discoverDevices() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "刷新")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is DeviceDiscoveryUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                
                is DeviceDiscoveryUiState.Success -> {
                    if (state.devices.isEmpty()) {
                        EmptyDeviceList(
                            onRefresh = { viewModel.discoverDevices() },
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        DeviceList(
                            devices = state.devices,
                            onAddDevice = { device -> viewModel.addDevice(device) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                
                is DeviceDiscoveryUiState.Error -> {
                    ErrorView(
                        message = state.message,
                        onRetry = { viewModel.discoverDevices() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceList(
    devices: List<DiscoverableDevice>,
    onAddDevice: (DiscoverableDevice) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(devices) { device ->
            DeviceCard(
                device = device,
                onAddDevice = { onAddDevice(device) }
            )
        }
    }
}

@Composable
private fun DeviceCard(
    device: DiscoverableDevice,
    onAddDevice: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Device name
            Text(
                text = device.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Device type
            Text(
                text = "类型: ${getDeviceTypeDisplayName(device.type)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            // Device position
            device.position?.let { position ->
                Text(
                    text = "位置: $position",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Device ID
            Text(
                text = "设备ID: ${device.id}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            // Running status
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                val statusColor = if (device.isRunning) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                val statusText = if (device.isRunning) "运行中" else "未运行"
                
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = statusColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Add button
            Button(
                onClick = onAddDevice,
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("添加设备")
            }
        }
    }
}

@Composable
private fun EmptyDeviceList(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "未发现可用设备",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "请确保仿真平台正在运行",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(onClick = onRefresh) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text("刷新")
        }
    }
}

@Composable
private fun ErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "加载失败",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(onClick = onRetry) {
            Text("重试")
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
