package com.company.smarthome.core.logging

import org.junit.Before
import org.junit.Test

/**
 * Unit tests for LumoraCrashReporter.
 * 
 * Note: These tests verify the API without Firebase dependency.
 * Firebase Crashlytics integration should be tested manually or with instrumented tests.
 */
class LumoraCrashReporterTest {

    @Before
    fun setup() {
        // Initialize logger for crash reporter to use
        LumoraLogger.initialize(isDebug = true, minLevel = LumoraLogLevel.DEBUG)
    }

    @Test
    fun `initialize crash reporter with enabled flag`() {
        // When
        LumoraCrashReporter.initialize(enabled = true)

        // Then - should not throw exception even without Firebase
        // Crash reporter will log warning about Firebase not being available
    }

    @Test
    fun `initialize crash reporter with disabled flag`() {
        // When
        LumoraCrashReporter.initialize(enabled = false)

        // Then
        assert(!LumoraCrashReporter.isEnabled())
    }

    @Test
    fun `setUserId does not throw when Firebase unavailable`() {
        // Given
        LumoraCrashReporter.initialize(enabled = true)

        // When/Then - should not throw
        LumoraCrashReporter.setUserId("test_user_123")
    }

    @Test
    fun `setCustomKey string does not throw when Firebase unavailable`() {
        // Given
        LumoraCrashReporter.initialize(enabled = true)

        // When/Then - should not throw
        LumoraCrashReporter.setCustomKey("test_key", "test_value")
    }

    @Test
    fun `setCustomKey boolean does not throw when Firebase unavailable`() {
        // Given
        LumoraCrashReporter.initialize(enabled = true)

        // When/Then - should not throw
        LumoraCrashReporter.setCustomKey("test_key", true)
    }

    @Test
    fun `setCustomKey int does not throw when Firebase unavailable`() {
        // Given
        LumoraCrashReporter.initialize(enabled = true)

        // When/Then - should not throw
        LumoraCrashReporter.setCustomKey("test_key", 123)
    }

    @Test
    fun `setCustomKeys map does not throw when Firebase unavailable`() {
        // Given
        LumoraCrashReporter.initialize(enabled = true)

        // When/Then - should not throw
        LumoraCrashReporter.setCustomKeys(mapOf(
            "key1" to "value1",
            "key2" to 123,
            "key3" to true
        ))
    }

    @Test
    fun `log message does not throw when Firebase unavailable`() {
        // Given
        LumoraCrashReporter.initialize(enabled = true)

        // When/Then - should not throw
        LumoraCrashReporter.log("Test log message")
    }

    @Test
    fun `recordException does not throw when Firebase unavailable`() {
        // Given
        LumoraCrashReporter.initialize(enabled = true)
        val exception = RuntimeException("Test exception")

        // When/Then - should not throw
        LumoraCrashReporter.recordException(exception, "Test context")
    }

    @Test
    fun `sendUnsentReports does not throw when Firebase unavailable`() {
        // Given
        LumoraCrashReporter.initialize(enabled = true)

        // When/Then - should not throw
        LumoraCrashReporter.sendUnsentReports()
    }

    @Test
    fun `operations are no-op when disabled`() {
        // Given
        LumoraCrashReporter.initialize(enabled = false)

        // When/Then - all operations should be no-op
        LumoraCrashReporter.setUserId("user")
        LumoraCrashReporter.setCustomKey("key", "value")
        LumoraCrashReporter.log("message")
        LumoraCrashReporter.recordException(RuntimeException())
        LumoraCrashReporter.sendUnsentReports()

        // No assertions needed - just verify no exceptions thrown
    }
}
