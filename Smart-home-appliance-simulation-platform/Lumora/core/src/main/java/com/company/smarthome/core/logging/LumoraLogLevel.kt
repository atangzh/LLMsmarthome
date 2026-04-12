package com.company.smarthome.core.logging

/**
 * Log level enumeration for Lumora application.
 * Defines the severity levels for logging messages.
 */
enum class LumoraLogLevel(val priority: Int) {
    /**
     * Verbose level - detailed information for debugging
     */
    VERBOSE(2),

    /**
     * Debug level - debugging information
     */
    DEBUG(3),

    /**
     * Info level - informational messages
     */
    INFO(4),

    /**
     * Warning level - warning messages
     */
    WARN(5),

    /**
     * Error level - error messages
     */
    ERROR(6),

    /**
     * Assert level - critical errors
     */
    ASSERT(7);

    companion object {
        /**
         * Get log level from priority value
         */
        fun fromPriority(priority: Int): LumoraLogLevel {
            return entries.firstOrNull { it.priority == priority } ?: DEBUG
        }
    }
}
