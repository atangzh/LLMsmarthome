package com.company.smarthome.ui.devicelist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LumoraDeviceListScreen(
    onDeviceClick: (String) -> Unit,
    onNavigateToDiscovery: () -> Unit,
    viewModel: LumoraDeviceListViewModel = hiltViewModel()
) {
    val devices by viewModel.devices.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("设备列表") })
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToDiscovery
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加设备")
            }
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
                devices.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "暂无设备")
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onNavigateToDiscovery) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("添加设备")
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(devices) { device ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onDeviceClick(device.id) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = device.name,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "类型: ${getDeviceTypeDisplayName(device.type)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (device.room != null) {
                                        Text(
                                            text = "位置: ${device.room}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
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
