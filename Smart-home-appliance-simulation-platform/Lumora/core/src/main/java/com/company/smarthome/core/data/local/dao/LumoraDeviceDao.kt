package com.company.smarthome.core.data.local.dao

import androidx.room.*
import com.company.smarthome.core.data.local.entity.LumoraDeviceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LumoraDeviceDao {
    @Query("SELECT * FROM devices")
    fun getAllDevices(): Flow<List<LumoraDeviceEntity>>

    @Query("SELECT * FROM devices WHERE id = :deviceId")
    suspend fun getDevice(deviceId: String): LumoraDeviceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: LumoraDeviceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevices(devices: List<LumoraDeviceEntity>)

    @Delete
    suspend fun deleteDevice(device: LumoraDeviceEntity)

    @Query("DELETE FROM devices WHERE id = :deviceId")
    suspend fun deleteDeviceById(deviceId: String)
}
