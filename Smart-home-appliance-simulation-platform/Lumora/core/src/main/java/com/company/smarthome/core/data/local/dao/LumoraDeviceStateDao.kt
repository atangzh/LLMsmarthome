package com.company.smarthome.core.data.local.dao

import androidx.room.*
import com.company.smarthome.core.data.local.entity.LumoraDeviceStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LumoraDeviceStateDao {
    @Query("SELECT * FROM device_states")
    fun getAllStates(): Flow<List<LumoraDeviceStateEntity>>

    @Query("SELECT * FROM device_states WHERE deviceId = :deviceId")
    suspend fun getState(deviceId: String): LumoraDeviceStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertState(state: LumoraDeviceStateEntity)

    @Delete
    suspend fun deleteState(state: LumoraDeviceStateEntity)

    @Query("DELETE FROM device_states WHERE deviceId = :deviceId")
    suspend fun deleteStateById(deviceId: String)
}
