package com.company.smarthome.core.logging

import android.util.Log
import timber.log.Timber

/**
 * Release tree for Timber - used in release builds.
 * 
 * Features:
 * - Only logs WARN, ERROR, and ASSERT levels
 * - Sanitizes sensitive information
 * - Reports errors to crash reporting service
 * - Simplified tag format
 */
class LumoraReleaseTree(
    private val minLevel: LumoraLogLevel = LumoraLogLevel.WARN
) : Timber.Tree() {

    private val sensitivePatterns = listOf(
        Regex("(password|token|auth|secret|key|credential)\\s*[=:]\\s*[^\\s,\\]]+", RegexOption.IGNORE_CASE),
        Regex("(api[_-]?key|apikey|access[_-]?token|refresh[_-]?token)\\s*[=:]\\s*[^\\s,\\]]+", RegexOption.IGNORE_CASE),
        Regex("Bearer\\s+[A-Za-z0-9\\-._~+/]+=*", RegexOption.IGNORE_CASE)
    )

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        val level = LumoraLogLevel.fromPriority(priority)
        
        // Only log warnings, errors, and asserts in release builds
        if (level.priority < minLevel.priority) {
            return
        }

        // Sanitize message
        val sanitizedMessage = sanitizeMessage(message)

        // Log to Android logcat
        when (priority) {
            Log.WARN -> Log.w(tag ?: "Lumora", sanitizedMessage, t)
            Log.ERROR -> Log.e(tag ?: "Lumora", sanitizedMessage, t)
            Log.ASSERT -> Log.wtf(tag ?: "Lumora", sanitizedMessage, t)
        }

        // Report errors to crash reporting
        if (priority >= Log.ERROR && t != null) {
            LumoraCrashReporter.recordException(t, sanitizedMessage)
        }
    }

    /**
     * Sanitize message by removing sensitive information
     */
    private fun sanitizeMessage(message: String): String {
        var sanitized = message
        
        // Replace sensitive patterns with ***
        sensitivePatterns.forEach { pattern ->
            sanitized = pattern.replace(sanitized) { matchResult ->
                val key = matchResult.groupValues[1]
                "$key=***"
            }
        }

        return sanitized
    }
}
