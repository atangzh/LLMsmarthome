package com.company.smarthome.core.network.dto

import com.google.gson.JsonElement

/**
 * Data transfer object for device commands
 * Matches backend CommandDTO structure
 */
data class LumoraCommandDto(
    val cmd: String,
    val params: Map<String, JsonElement>
)
