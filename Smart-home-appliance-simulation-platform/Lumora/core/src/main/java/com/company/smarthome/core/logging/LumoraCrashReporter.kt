package com.company.smarthome.core.logging

/**
 * Lumora Crash Reporter - Placeholder for crash reporting integration.
 * 
 * TODO: Integrate with Firebase Crashlytics when google-services.json is configured
 * 
 * Features (when Firebase is configured):
 * - Automatic crash reporting
 * - Custom exception logging
 * - User identification (hashed for privacy)
 * - Custom key-value logging
 * - Sensitive information sanitization
 */
object LumoraCrashReporter {

    private var isEnabled = false

    /**
     * Initialize crash reporter.
     * Should be called once in Application.onCreate()
     * 
     * @param enabled Whether crash reporting is enabled
     */
    fun initialize(enabled: Boolean = true) {
        isEnabled = enabled
        
        if (enabled) {
            LumoraLogger.i("LumoraCrashReporter initialized (Firebase not configured)")
        }
    }

    /**
     * Set user identifier for crash reports.
     * User ID is hashed for privacy.
     * 
     * @param userId User identifier
     */
    fun setUserId(userId: String) {
        if (!isEnabled) return
        LumoraLogger.d("Crash reporter user ID set: ${userId.hashCode()}")
    }

    /**
     * Set custom key-value pair for crash reports.
     * Sensitive values are automatically sanitized.
     * 
     * @param key Custom key
     * @param value Custom value
     */
    fun setCustomKey(key: String, value: String) {
        if (!isEnabled) return
        val sanitizedValue = sanitizeValue(key, value)
        LumoraLogger.d("Crash reporter custom key: $key = $sanitizedValue")
    }

    /**
     * Set custom key-value pair (boolean)
     */
    fun setCustomKey(key: String, value: Boolean) {
        if (!isEnabled) return
        LumoraLogger.d("Crash reporter custom key: $key = $value")
    }

    /**
     * Set custom key-value pair (int)
     */
    fun setCustomKey(key: String, value: Int) {
        if (!isEnabled) return
        LumoraLogger.d("Crash reporter custom key: $key = $value")
    }

    /**
     * Set custom key-value pair (long)
     */
    fun setCustomKey(key: String, value: Long) {
        if (!isEnabled) return
        LumoraLogger.d("Crash reporter custom key: $key = $value")
    }

    /**
     * Set custom key-value pair (float)
     */
    fun setCustomKey(key: String, value: Float) {
        if (!isEnabled) return
        LumoraLogger.d("Crash reporter custom key: $key = $value")
    }

    /**
     * Set custom key-value pair (double)
     */
    fun setCustomKey(key: String, value: Double) {
        if (!isEnabled) return
        LumoraLogger.d("Crash reporter custom key: $key = $value")
    }

    /**
     * Set multiple custom keys at once
     */
    fun setCustomKeys(keys: Map<String, Any>) {
        if (!isEnabled) return

        keys.forEach { (key, value) ->
            when (value) {
                is String -> setCustomKey(key, value)
                is Boolean -> setCustomKey(key, value)
                is Int -> setCustomKey(key, value)
                is Long -> setCustomKey(key, value)
                is Float -> setCustomKey(key, value)
                is Double -> setCustomKey(key, value)
                else -> setCustomKey(key, value.toString())
            }
        }
    }

    /**
     * Log a custom message to crash reports
     */
    fun log(message: String) {
        if (!isEnabled) return
        // Note: We don't use LumoraLogger here to avoid circular dependency
        // In production with Firebase Crashlytics, this would send to Firebase
    }

    /**
     * Record a non-fatal exception
     * 
     * @param throwable Exception to record
     * @param message Optional context message
     */
    fun recordException(throwable: Throwable, message: String? = null) {
        if (!isEnabled) return

        // Note: We don't use LumoraLogger here to avoid circular dependency
        // (LumoraReleaseTree calls this method when logging errors)
        // In production with Firebase Crashlytics, this would send to Firebase
        // For now, we just silently record (no-op without Firebase)
    }

    /**
     * Send any unsent crash reports immediately
     */
    fun sendUnsentReports() {
        if (!isEnabled) return
        LumoraLogger.d("Unsent crash reports sent (no-op without Firebase)")
    }

    /**
     * Check if crash reporting is enabled
     */
    fun isEnabled(): Boolean = isEnabled

    /**
     * Sanitize value by removing sensitive information
     */
    private fun sanitizeValue(key: String, value: String): String {
        val sensitiveKeywords = listOf(
            "password", "token", "auth", "secret", "key", "credential",
            "api_key", "apikey", "access_token", "refresh_token"
        )
        
        val lowerKey = key.lowercase()
        return if (sensitiveKeywords.any { lowerKey.contains(it) }) {
            "***"
        } else {
            value
        }
    }

    /**
     * Sanitize message by removing sensitive patterns
     */
    private fun sanitizeMessage(message: String): String {
        val sensitivePatterns = listOf(
            Regex("(password|token|auth|secret|key|credential)\\s*[=:]\\s*[^\\s,\\]]+", RegexOption.IGNORE_CASE),
            Regex("(api[_-]?key|apikey|access[_-]?token|refresh[_-]?token)\\s*[=:]\\s*[^\\s,\\]]+", RegexOption.IGNORE_CASE),
            Regex("Bearer\\s+[A-Za-z0-9\\-._~+/]+=*", RegexOption.IGNORE_CASE)
        )

        var sanitized = message
        sensitivePatterns.forEach { pattern ->
            sanitized = pattern.replace(sanitized) { matchResult ->
                val key = matchResult.groupValues.getOrNull(1) ?: "sensitive"
                "$key=***"
            }
        }

        return sanitized
    }
}
