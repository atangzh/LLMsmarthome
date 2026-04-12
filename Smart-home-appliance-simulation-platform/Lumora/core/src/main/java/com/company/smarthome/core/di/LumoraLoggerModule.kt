package com.company.smarthome.core.di

import com.company.smarthome.core.logging.LumoraCrashReporter
import com.company.smarthome.core.logging.LumoraLogLevel
import com.company.smarthome.core.logging.LumoraLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing logging dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object LumoraLoggerModule {

    /**
     * Provide logger instance.
     * Note: Logger is initialized in Application class.
     */
    @Provides
    @Singleton
    fun provideLumoraLogger(): LumoraLogger {
        return LumoraLogger
    }

    /**
     * Provide crash reporter instance.
     * Note: Crash reporter is initialized in Application class.
     */
    @Provides
    @Singleton
    fun provideLumoraCrashReporter(): LumoraCrashReporter {
        return LumoraCrashReporter
    }
}
