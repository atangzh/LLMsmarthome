package com.company.smarthome

import android.app.Application
import com.company.smarthome.core.logging.LumoraLoggerInitializer
import dagger.hilt.android.HiltAndroidApp
import info.mqtt.android.service.BuildConfig

@HiltAndroidApp
class LumoraApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize logging system
        LumoraLoggerInitializer.initialize(
            application = this,
            isDebug = BuildConfig.DEBUG
        )
    }
}
