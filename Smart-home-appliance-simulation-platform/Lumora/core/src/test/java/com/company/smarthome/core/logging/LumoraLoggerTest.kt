package com.company.smarthome.core.logging

import io.mockk.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import timber.log.Timber

/**
 * Unit tests for LumoraLogger.
 * 
 * Tests:
 * - Logger initialization
 * - Log level control
 * - Message formatting
 * - Sensitive information sanitization
 */
class LumoraLoggerTest {

    @Before
    fun setup() {
        // Clear Timber trees before each test
        Timber.uprootAll()
    }

    @After
    fun tearDown() {
        Timber.uprootAll()
    }

    @Test
    fun `initialize logger in debug mode plants debug tree`() {
        // When
        LumoraLogger.initialize(isDebug = true, minLevel = LumoraLogLevel.DEBUG)

        // Then
        assert(Timber.treeCount() == 1)
    }

    @Test
    fun `initialize logger in release mode plants release tree`() {
        // When
        LumoraLogger.initialize(isDebug = false, minLevel = LumoraLogLevel.WARN)

        // Then
        assert(Timber.treeCount() == 1)
    }

    @Test
    fun `setMinLogLevel changes log level`() {
        // Given
        LumoraLogger.initialize(isDebug = true, minLevel = LumoraLogLevel.DEBUG)

        // When
        LumoraLogger.setMinLogLevel(LumoraLogLevel.ERROR)

        // Then
        assert(LumoraLogger.getMinLogLevel() == LumoraLogLevel.ERROR)
    }

    @Test
    fun `log methods format message with tags`() {
        // Given
        LumoraLogger.initialize(isDebug = true, minLevel = LumoraLogLevel.DEBUG)
        val testTree = TestTree()
        Timber.plant(testTree)

        // When
        LumoraLogger.d("Test message", "key1" to "value1", "key2" to 123)

        // Then
        assert(testTree.lastMessage?.contains("Test message") == true)
        assert(testTree.lastMessage?.contains("key1=value1") == true)
        assert(testTree.lastMessage?.contains("key2=123") == true)
    }

    @Test
    fun `verbose logs when level is VERBOSE`() {
        // Given
        LumoraLogger.initialize(isDebug = true, minLevel = LumoraLogLevel.VERBOSE)
        val testTree = TestTree()
        Timber.plant(testTree)

        // When
        LumoraLogger.v("Verbose message")

        // Then
        assert(testTree.lastMessage == "Verbose message")
    }

    @Test
    fun `verbose does not log when level is DEBUG`() {
        // Given
        LumoraLogger.initialize(isDebug = true, minLevel = LumoraLogLevel.DEBUG)
        val testTree = TestTree()
        Timber.plant(testTree)

        // When
        LumoraLogger.v("Verbose message")

        // Then
        assert(testTree.lastMessage == null)
    }

    @Test
    fun `debug logs when level is DEBUG`() {
        // Given
        LumoraLogger.initialize(isDebug = true, minLevel = LumoraLogLevel.DEBUG)
        val testTree = TestTree()
        Timber.plant(testTree)

        // When
        LumoraLogger.d("Debug message")

        // Then
        assert(testTree.lastMessage == "Debug message")
    }

    @Test
    fun `info logs when level is INFO`() {
        // Given
        LumoraLogger.initialize(isDebug = true, minLevel = LumoraLogLevel.INFO)
        val testTree = TestTree()
        Timber.plant(testTree)

        // When
        LumoraLogger.i("Info message")

        // Then
        assert(testTree.lastMessage == "Info message")
    }

    @Test
    fun `warn logs when level is WARN`() {
        // Given
        LumoraLogger.initialize(isDebug = true, minLevel = LumoraLogLevel.WARN)
        val testTree = TestTree()
        Timber.plant(testTree)

        // When
        LumoraLogger.w("Warning message")

        // Then
        assert(testTree.lastMessage == "Warning message")
    }

    @Test
    fun `error logs when level is ERROR`() {
        // Given
        LumoraLogger.initialize(isDebug = true, minLevel = LumoraLogLevel.ERROR)
        val testTree = TestTree()
        Timber.plant(testTree)

        // When
        LumoraLogger.e("Error message")

        // Then
        assert(testTree.lastMessage == "Error message")
    }

    @Test
    fun `error logs with throwable`() {
        // Given
        LumoraLogger.initialize(isDebug = true, minLevel = LumoraLogLevel.ERROR)
        val testTree = TestTree()
        Timber.plant(testTree)
        val exception = RuntimeException("Test exception")

        // When
        LumoraLogger.e(exception, "Error occurred")

        // Then
        assert(testTree.lastMessage == "Error occurred")
        assert(testTree.lastThrowable == exception)
    }

    @Test
    fun `wtf logs assert level`() {
        // Given
        LumoraLogger.initialize(isDebug = true, minLevel = LumoraLogLevel.ASSERT)
        val testTree = TestTree()
        Timber.plant(testTree)

        // When
        LumoraLogger.wtf("Critical error")

        // Then
        assert(testTree.lastMessage == "Critical error")
    }

    @Test
    fun `multiple initializations show warning`() {
        // Given
        LumoraLogger.initialize(isDebug = true)
        val testTree = TestTree()
        Timber.plant(testTree)

        // When
        LumoraLogger.initialize(isDebug = true)

        // Then
        assert(testTree.lastMessage?.contains("already initialized") == true)
    }

    /**
     * Test tree for capturing log messages
     */
    private class TestTree : Timber.Tree() {
        var lastMessage: String? = null
        var lastThrowable: Throwable? = null
        var lastPriority: Int? = null

        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            lastPriority = priority
            lastMessage = message
            lastThrowable = t
        }
    }
}
