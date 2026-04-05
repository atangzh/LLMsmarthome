package com.company.smarthome.core.network

import com.company.smarthome.core.network.dto.LumoraCommandDto
import com.company.smarthome.core.network.dto.LumoraDeviceDto
import com.company.smarthome.core.network.model.LumoraApiDevice
import com.company.smarthome.core.network.model.LumoraApiResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Retrofit API service interface for Lumora backend
 */
interface LumoraApiService {
    
    /**
     * Get all devices from the backend
     */
    @GET("/api/devices")
    suspend fun getAllDevices(): List<LumoraDeviceDto>
    
    /**
     * Get discoverable devices from simulator platform
     */
    @GET("/api/devices/discoverable")
    suspend fun getDiscoverableDevices(): LumoraApiResponse<List<LumoraApiDevice>>
    
    /**
     * Get a specific device by ID
     */
    @GET("/api/devices/{id}")
    suspend fun getDevice(@Path("id") deviceId: String): LumoraApiResponse<LumoraApiDevice>
    
    /**
     * Get device status (state) from simulator
     */
    @GET("/api/devices/{id}/status")
    suspend fun getDeviceStatus(@Path("id") deviceId: String): LumoraApiResponse<@JvmSuppressWildcards Map<String, Any>>
    
    /**
     * Create a new device
     */
    @POST("/api/devices")
    suspend fun createDevice(@Body device: LumoraDeviceDto): LumoraDeviceDto
    
    /**
     * Add device to user's device list
     */
    @POST("/api/devices/{id}/add")
    suspend fun addDeviceToUser(@Path("id") deviceId: String): LumoraApiResponse<LumoraApiDevice>
    
    /**
     * Start device simulator
     */
    @POST("/api/devices/{id}/start")
    suspend fun startSimulator(@Path("id") deviceId: String): LumoraApiResponse<Unit>
    
    /**
     * Send a command to a device
     */
    @POST("/api/devices/{id}/command")
    suspend fun sendCommand(
        @Path("id") deviceId: String,
        @Body command: LumoraCommandDto
    ): LumoraApiResponse<@JvmSuppressWildcards Map<String, Any>>
}
