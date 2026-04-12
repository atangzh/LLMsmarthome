package com.company.smarthome.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class LumoraDeviceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val room: String?,
    val createdAt: Long,
    val updatedAt: Long
)
