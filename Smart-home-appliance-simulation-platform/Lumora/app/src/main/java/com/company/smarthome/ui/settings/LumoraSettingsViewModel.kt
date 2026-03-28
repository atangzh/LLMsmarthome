package com.company.smarthome.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.smarthome.core.data.preferences.LumoraPreferences
import com.company.smarthome.iot.connection.LumoraConnectionManager
import com.company.smarthome.iot.device.LumoraConnectionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LumoraSettingsViewModel @Inject constructor(
    private val preferences: LumoraPreferences,
    private val connectionManager: LumoraConnectionManager
) : ViewModel() {
    
    val mqttBrokerUrl: StateFlow<String?> = preferences.mqttBrokerUrl
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    
    val apiBaseUrl: StateFlow<String?> = preferences.apiBaseUrl
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    
    val connectionStatus: StateFlow<LumoraConnectionStatus> = connectionManager.observeConnectionStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LumoraConnectionStatus.DISCONNECTED)
    
    fun saveMqttBrokerUrl(url: String) {
        viewModelScope.launch {
            preferences.saveMqttBrokerUrl(url)
        }
    }
    
    fun saveApiBaseUrl(url: String) {
        viewModelScope.launch {
            preferences.saveApiBaseUrl(url)
        }
    }
    
    fun connect() {
        viewModelScope.launch {
            try {
                connectionManager.connect()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
