package com.company.smarthome.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.company.smarthome.core.data.local.dao.LumoraAutomationDao
import com.company.smarthome.core.data.local.dao.LumoraDeviceDao
import com.company.smarthome.core.data.local.dao.LumoraDeviceStateDao
import com.company.smarthome.core.data.local.entity.LumoraAutomationRuleEntity
import com.company.smarthome.core.data.local.entity.LumoraDeviceEntity
import com.company.smarthome.core.data.local.entity.LumoraDeviceStateEntity

@Database(
    entities = [
        LumoraDeviceEntity::class,
        LumoraDeviceStateEntity::class,
        LumoraAutomationRuleEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LumoraDatabase : RoomDatabase() {
    abstract fun deviceDao(): LumoraDeviceDao
    abstract fun stateDao(): LumoraDeviceStateDao
    abstract fun automationDao(): LumoraAutomationDao
}
