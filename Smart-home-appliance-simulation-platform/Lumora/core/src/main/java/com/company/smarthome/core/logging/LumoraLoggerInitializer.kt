package com.company.smarthome.core.logging

import android.app.Application

/**
 * Helper class for initializing Lumora logging system.
 * 
 * Usage in Application class:
 * ```
 * class LumoraApplication : Application() {
 *     override fun onCreate() {
 *         super.onCreate()
 *         LumoraLoggerInitializer.initialize(this, BuildConfig.DEBUG)
 *     }
 * }
 * ```
 */
object LumoraLoggerInitializer {

    /**
     * Initialize the complete logging system.
     * 
     * @param application Application instance
     * @param isDebug Whether the app is in debug mode
     * @param enableCrashReporting Whether to enable crash reporting (default: enabled in release)
     */
    fun initialize(
        application: Application,
        isDebug: Boolean,
        enableCrashReporting: Boolean = !isDebug
    ) {
        // Determine minimum log level based on build type
        val minLogLevel = if (isDebug) {
            LumoraLogLevel.DEBUG
        } else {
            LumoraLogLevel.WARN
        }

        // Initialize logger
        LumoraLogger.initialize(
            isDebug = isDebug,
            minLevel = minLogLevel
        )

        // Initialize crash reporter
        LumoraCrashReporter.initialize(enabled = enableCrashReporting)

        // Log initialization
        LumoraLogger.i(
            "Lumora logging system initialized",
            "debug" to isDebug,
            "minLevel" to minLogLevel.name,
            "crashReporting" to enableCrashReporting
        )
    }

    /**
     * Initialize with custom log level.
     * 
     * @param application Application instance
     * @param isDebug Whether the app is in debug mode
     * @param minLogLevel Minimum log level
     * @param enableCrashReporting Whether to enable crash reporting
     */
    fun initialize(
        application: Application,
        isDebug: Boolean,
        minLogLevel: LumoraLogLevel,
        enableCrashReporting: Boolean = !isDebug
    ) {
        // Initialize logger
        LumoraLogger.initialize(
            isDebug = isDebug,
            minLevel = minLogLevel
        )

        // Initialize crash reporter
        LumoraCrashReporter.initialize(enabled = enableCrashReporting)

        // Log initialization
        LumoraLogger.i(
            "Lumora logging system initialized",
            "debug" to isDebug,
            "minLevel" to minLogLevel.name,
            "crashReporting" to enableCrashReporting
        )
    }
}
