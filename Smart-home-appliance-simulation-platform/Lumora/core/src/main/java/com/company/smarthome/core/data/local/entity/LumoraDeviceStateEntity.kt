package com.company.smarthome.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "device_states")
data class LumoraDeviceStateEntity(
    @PrimaryKey val deviceId: String,
    val status: String,
    val stateJson: String,
    val timestamp: Long
)
