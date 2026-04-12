package com.company.smarthome.core.di

import android.content.Context
import androidx.room.Room
import com.company.smarthome.core.data.local.LumoraDatabase
import com.company.smarthome.core.data.local.dao.LumoraAutomationDao
import com.company.smarthome.core.data.local.dao.LumoraDeviceDao
import com.company.smarthome.core.data.local.dao.LumoraDeviceStateDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LumoraDatabaseModule {

    @Provides
    @Singleton
    fun provideLumoraDatabase(
        @ApplicationContext context: Context
    ): LumoraDatabase {
        return Room.databaseBuilder(
            context,
            LumoraDatabase::class.java,
            "lumora_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideLumoraDeviceDao(database: LumoraDatabase): LumoraDeviceDao {
        return database.deviceDao()
    }

    @Provides
    @Singleton
    fun provideLumoraDeviceStateDao(database: LumoraDatabase): LumoraDeviceStateDao {
        return database.stateDao()
    }

    @Provides
    @Singleton
    fun provideLumoraAutomationDao(database: LumoraDatabase): LumoraAutomationDao {
        return database.automationDao()
    }
}
