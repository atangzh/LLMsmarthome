package com.company.smarthome.core.logging

import timber.log.Timber

/**
 * Debug tree for Timber - used in debug builds.
 * 
 * Features:
 * - Shows all log levels above minimum
 * - Includes file name and line number
 * - No sanitization (for easier debugging)
 */
class LumoraDebugTree(
    private val minLevel: LumoraLogLevel = LumoraLogLevel.DEBUG
) : Timber.DebugTree() {

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        val level = LumoraLogLevel.fromPriority(priority)
        
        // Only log if priority is high enough
        if (level.priority >= minLevel.priority) {
            super.log(priority, tag, message, t)
        }
    }

    override fun createStackElementTag(element: StackTraceElement): String {
        // Include file name and line number for easier debugging
        return "Lumora(${element.fileName}:${element.lineNumber})"
    }
}
