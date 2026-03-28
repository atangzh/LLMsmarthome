package com.company.smarthome.core.network.model

import com.google.gson.annotations.SerializedName

/**
 * 模拟器的设备 REST API
 */
data class LumoraApiDevice(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("type")
    val type: String,
    
    @SerializedName("position")
    val position: Position?,
    
    @SerializedName("properties")
    val properties: Map<String, Any>?,
    
    @SerializedName("running")
    val isRunning: Boolean = false,
    
    @SerializedName("createdAt")
    val createdAt: String?
) {
    /**
     * Position model matching backend Device.Position
     */
    data class Position(
        @SerializedName("x")
        val x: Int,
        
        @SerializedName("y")
        val y: Int
    )
}
