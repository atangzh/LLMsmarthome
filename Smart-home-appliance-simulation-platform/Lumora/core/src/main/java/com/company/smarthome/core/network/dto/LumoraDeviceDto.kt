package com.company.smarthome.core.network.dto

import com.google.gson.JsonObject

/**
 * Data transfer object for device information
 */
data class LumoraDeviceDto(
    val id: String,
    val name: String,
    val type: String,
    val room: String?,
    val state: JsonObject
)
