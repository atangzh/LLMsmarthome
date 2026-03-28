package com.company.smarthome.core.network.model

import com.google.gson.annotations.SerializedName

/**
 * Generic API response wrapper matching backend Result<T> structure
 */
data class LumoraApiResponse<T>(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("data")
    val data: T?
)
