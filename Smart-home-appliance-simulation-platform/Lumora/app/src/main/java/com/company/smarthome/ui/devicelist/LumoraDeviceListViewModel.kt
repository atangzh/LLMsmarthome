package com.company.smarthome.ui.devicelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.smarthome.core.data.local.dao.LumoraDeviceDao
import com.company.smarthome.core.data.local.entity.LumoraDeviceEntity
import com.company.smarthome.iot.device.LumoraBaseDevice
import com.company.smarthome.iot.device.LumoraDeviceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LumoraDeviceListViewModel @Inject constructor(
    private val deviceManager: LumoraDeviceManager,
    private val deviceDao: LumoraDeviceDao
) : ViewModel() {
    
    // Read devices from local database
    val devices: StateFlow<List<LumoraDeviceEntity>> = deviceDao.getAllDevices()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val isLoading = MutableStateFlow(false)
    
    init {
        refreshDevices()
    }
    
    private fun refreshDevices() {
        viewModelScope.launch {
            isLoading.value = true
            try {
                // Refresh from database - devices are added via discovery screen
                // No need to call deviceManager.refreshDevices() here
            } finally {
                isLoading.value = false
            }
        }
    }
}
