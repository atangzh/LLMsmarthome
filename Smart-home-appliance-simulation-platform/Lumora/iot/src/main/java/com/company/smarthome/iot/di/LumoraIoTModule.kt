package com.company.smarthome.iot.di

import android.content.Context
import com.company.smarthome.core.data.preferences.LumoraPreferences
import com.company.smarthome.iot.command.LumoraCommandSender
import com.company.smarthome.iot.command.LumoraCommandSenderImpl
import com.company.smarthome.iot.connection.LumoraConnectionManager
import com.company.smarthome.iot.connection.LumoraConnectionManagerImpl
import com.company.smarthome.iot.device.LumoraDeviceManager
import com.company.smarthome.iot.device.LumoraDeviceManagerImpl
import com.company.smarthome.iot.protocol.mqtt.LumoraMqttClient
import com.company.smarthome.iot.protocol.mqtt.LumoraMqttClientImpl
import com.company.smarthome.iot.state.LumoraStateStore
import com.company.smarthome.iot.state.LumoraStateStoreImpl
import com.company.smarthome.core.data.local.dao.LumoraDeviceStateDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LumoraIoTModule {
    
    @Provides
    @Singleton
    fun provideMqttClient(
        @ApplicationContext context: Context,
        logger: com.company.smarthome.core.logging.LumoraLogger
    ): LumoraMqttClient {
        return LumoraMqttClientImpl(context, logger)
    }
    
    @Provides
    @Singleton
    fun provideConnectionManager(
        mqttClient: LumoraMqttClient,
        preferences: LumoraPreferences,
        logger: com.company.smarthome.core.logging.LumoraLogger
    ): LumoraConnectionManager {
        return LumoraConnectionManagerImpl(mqttClient, preferences, logger)
    }
    
    @Provides
    @Singleton
    fun provideCommandSender(
        mqttClient: LumoraMqttClient,
        simulatorAdapter: com.company.smarthome.iot.protocol.LumoraSimulatorAdapter,
        logger: com.company.smarthome.core.logging.LumoraLogger
    ): LumoraCommandSender {
        return LumoraCommandSenderImpl(mqttClient, simulatorAdapter, logger)
    }
    
    @Provides
    @Singleton
    fun provideStateStore(
        stateDao: LumoraDeviceStateDao,
        mqttClient: LumoraMqttClient
    ): LumoraStateStore {
        return LumoraStateStoreImpl(stateDao, mqttClient)
    }
    
    @Provides
    @Singleton
    fun provideDeviceManager(
        commandSender: LumoraCommandSender,
        stateStore: LumoraStateStore,
        connectionManager: LumoraConnectionManager
    ): LumoraDeviceManager {
        return LumoraDeviceManagerImpl(commandSender, stateStore, connectionManager)
    }
}
