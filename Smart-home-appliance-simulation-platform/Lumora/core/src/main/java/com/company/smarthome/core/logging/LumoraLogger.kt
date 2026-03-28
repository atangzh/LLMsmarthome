package com.company.smarthome.core.logging

import timber.log.Timber

/**
 * Lumora Logger - Unified logging interface for the application.
 * 
 * This logger wraps Timber and provides:
 * - Log level control
 * - Sensitive information sanitization
 * - Crash reporting integration
 * - Consistent logging format
 * 
 * Usage:
 * ```
 * LumoraLogger.d("Device connected", "deviceId" to deviceId)
 * LumoraLogger.e(exception, "Failed to send command")
 * ```
 */
object LumoraLogger {

    private var minLogLevel: LumoraLogLevel = LumoraLogLevel.DEBUG
    private var isInitialized = false

    /**
     * Initialize the logger with custom configuration.
     * Should be called once in Application.onCreate()
     * 
     * @param isDebug Whether the app is in debug mode
     * @param minLevel Minimum log level to display
     */
    fun initialize(isDebug: Boolean, minLevel: LumoraLogLevel = LumoraLogLevel.DEBUG) {
        if (isInitialized) {
            w("LumoraLogger already initialized")
            return
        }

        minLogLevel = minLevel

        // Clear any existing trees
        Timber.uprootAll()

        // Plant appropriate tree based on build type
        if (isDebug) {
            Timber.plant(LumoraDebugTree(minLevel))
        } else {
            Timber.plant(LumoraReleaseTree(minLevel))
        }

        isInitialized = true
        i("LumoraLogger initialized", "debug" to isDebug, "minLevel" to minLevel.name)
    }

    /**
     * Set minimum log level dynamically
     */
    fun setMinLogLevel(level: LumoraLogLevel) {
        minLogLevel = level
        d("Log level changed", "newLevel" to level.name)
    }

    /**
     * Get current minimum log level
     */
    fun getMinLogLevel(): LumoraLogLevel = minLogLevel

    /**
     * Log verbose message
     */
    fun v(message: String, vararg tags: Pair<String, Any?>) {
        if (shouldLog(LumoraLogLevel.VERBOSE)) {
            Timber.v(formatMessage(message, tags))
        }
    }

    /**
     * Log debug message
     */
    fun d(message: String, vararg tags: Pair<String, Any?>) {
        if (shouldLog(LumoraLogLevel.DEBUG)) {
            Timber.d(formatMessage(message, tags))
        }
    }

    /**
     * Log info message
     */
    fun i(message: String, vararg tags: Pair<String, Any?>) {
        if (shouldLog(LumoraLogLevel.INFO)) {
            Timber.i(formatMessage(message, tags))
        }
    }

    /**
     * Log warning message
     */
    fun w(message: String, vararg tags: Pair<String, Any?>) {
        if (shouldLog(LumoraLogLevel.WARN)) {
            Timber.w(formatMessage(message, tags))
        }
    }

    /**
     * Log warning with throwable
     */
    fun w(throwable: Throwable, message: String, vararg tags: Pair<String, Any?>) {
        if (shouldLog(LumoraLogLevel.WARN)) {
            Timber.w(throwable, formatMessage(message, tags))
        }
    }

    /**
     * Log error message
     */
    fun e(message: String, vararg tags: Pair<String, Any?>) {
        if (shouldLog(LumoraLogLevel.ERROR)) {
            Timber.e(formatMessage(message, tags))
        }
    }

    /**
     * Log error with throwable
     */
    fun e(throwable: Throwable, message: String, vararg tags: Pair<String, Any?>) {
        if (shouldLog(LumoraLogLevel.ERROR)) {
            Timber.e(throwable, formatMessage(message, tags))
        }
    }

    /**
     * Log assert message (critical error)
     */
    fun wtf(message: String, vararg tags: Pair<String, Any?>) {
        if (shouldLog(LumoraLogLevel.ASSERT)) {
            Timber.wtf(formatMessage(message, tags))
        }
    }

    /**
     * Log assert with throwable
     */
    fun wtf(throwable: Throwable, message: String, vararg tags: Pair<String, Any?>) {
        if (shouldLog(LumoraLogLevel.ASSERT)) {
            Timber.wtf(throwable, formatMessage(message, tags))
        }
    }

    /**
     * Check if a log level should be logged
     */
    private fun shouldLog(level: LumoraLogLevel): Boolean {
        return level.priority >= minLogLevel.priority
    }

    /**
     * Format message with tags
     */
    private fun formatMessage(message: String, tags: Array<out Pair<String, Any?>>): String {
        if (tags.isEmpty()) return message

        val tagString = tags.joinToString(", ") { (key, value) ->
            "$key=${sanitizeValue(value)}"
        }
        return "$message [$tagString]"
    }

    /**
     * Sanitize sensitive values before logging
     */
    private fun sanitizeValue(value: Any?): String {
        return when {
            value == null -> "null"
            value is String && isSensitiveKey(value) -> "***"
            else -> value.toString()
        }
    }

    /**
     * Check if a key contains sensitive information
     */
    private fun isSensitiveKey(key: String): Boolean {
        val sensitiveKeywords = listOf(
            "password", "token", "auth", "secret", "key", "credential",
            "api_key", "apikey", "access_token", "refresh_token"
        )
        val lowerKey = key.lowercase()
        return sensitiveKeywords.any { lowerKey.contains(it) }
    }
}
