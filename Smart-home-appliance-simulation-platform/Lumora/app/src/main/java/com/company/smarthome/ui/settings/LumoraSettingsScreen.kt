package com.company.smarthome.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LumoraSettingsScreen(
    onNavigateToDeviceList: () -> Unit,
    viewModel: LumoraSettingsViewModel = hiltViewModel()
) {
    val mqttBrokerUrl by viewModel.mqttBrokerUrl.collectAsState()
    val apiBaseUrl by viewModel.apiBaseUrl.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    
    // Extracted IP safely
    val defaultLoadedIp = remember(apiBaseUrl, mqttBrokerUrl) {
        val raw = apiBaseUrl ?: mqttBrokerUrl ?: "10.0.2.2"
        raw.replace("http://", "")
           .replace("https://", "")
           .replace("tcp://", "")
           .substringBefore(":")
    }
    
    var serverIpInput by remember(defaultLoadedIp) { mutableStateOf(defaultLoadedIp) }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("服务器配置") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "请输入你的电脑IP地址",
                style = MaterialTheme.typography.titleMedium
            )
            
            Text(
                text = "提示：在电脑上运行 ipconfig 查看IP地址",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            OutlinedTextField(
                value = serverIpInput,
                onValueChange = { serverIpInput = it.trim() },
                label = { Text("智能家居控制 IP 地址") },
                placeholder = { Text("192.168.x.x") },
                modifier = Modifier.fillMaxWidth(),
                supportingText = { Text("格式: 仅输入局域网 IPv4 地址即可，如 192.168.0.101") }
            )
            
            Text(
                text = "连接状态: ${connectionStatus.name}",
                style = MaterialTheme.typography.bodyMedium
            )
            
            Button(
                onClick = {
                    val formattedApi = "http://$serverIpInput:8080/"
                    val formattedMqtt = "tcp://$serverIpInput:1883"
                    viewModel.saveApiBaseUrl(formattedApi)
                    viewModel.saveMqttBrokerUrl(formattedMqtt)
                    viewModel.connect()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("保存并连接")
            }
            
            Button(
                onClick = onNavigateToDeviceList,
                modifier = Modifier.fillMaxWidth(),
                enabled = connectionStatus.name == "CONNECTED"
            ) {
                Text("进入设备列表")
            }
        }
    }
}
