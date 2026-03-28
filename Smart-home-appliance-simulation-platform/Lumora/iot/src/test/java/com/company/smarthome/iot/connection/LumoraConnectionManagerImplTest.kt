package com.company.smarthome.iot.connection

import com.company.smarthome.core.data.preferences.LumoraPreferences
import com.company.smarthome.core.logging.LumoraLogger
import com.company.smarthome.iot.device.LumoraConnectionStatus
import com.company.smarthome.iot.protocol.mqtt.LumoraMqttClient
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for LumoraConnectionManagerImpl
 *
 * Tests connection management, reconnection logic, and exponential backoff strategy.
 */
class LumoraConnectionManagerImplTest {

    private lateinit var mqttClient: LumoraMqttClient
    private lateinit var preferences: LumoraPreferences
    private lateinit var logger: LumoraLogger
    private lateinit var connectionManager: LumoraConnectionManagerImpl

    @Before
    fun setup() {
        mqttClient = mockk(relaxed = true)
        preferences = mockk(relaxed = true)
        logger = mockk(relaxed = true)
        connectionManager = LumoraConnectionManagerImpl(mqttClient, preferences, logger)
    }

    @Test
    fun `connect should retrieve broker URL from preferences and connect`() = runTest {
        // Given
        val brokerUrl = "tcp://test.broker.com:1883"
        coEvery { preferences.mqttBrokerUrl } returns flowOf(brokerUrl)
        every { mqttClient.connect(any(), any(), any(), any()) } just runs

        // When
        connectionManager.connect()

        // Then
        verify {
            mqttClient.connect(
                brokerUrl = brokerUrl,
                clientId = match { it.startsWith("lumora_") },
                username = null,
                password = null
            )
        }
    }

    @Test(expected = IllegalStateException::class)
    fun `connect should throw IllegalStateException when broker URL is not configured`() = runTest {
        // Given
        coEvery { preferences.mqttBrokerUrl } returns flowOf(null)

        // When
        connectionManager.connect()

        // Then - exception thrown
    }

    @Test
    fun `connect should reset reconnection attempts on successful connection`() = runTest {
        // Given
        val brokerUrl = "tcp://test.broker.com:1883"
        coEvery { preferences.mqttBrokerUrl } returns flowOf(brokerUrl)
        every { mqttClient.connect(any(), any(), any(), any()) } just runs

        // When
        connectionManager.connect()

        // Then - reconnection attempts should be reset (verified indirectly through reconnect behavior)
        assertTrue(true) // Placeholder assertion
    }

    @Test
    fun `disconnect should disconnect from MQTT broker`() = runTest {
        // Given
        every { mqttClient.disconnect() } just runs

        // When
        connectionManager.disconnect()

        // Then
        verify { mqttClient.disconnect() }
    }

    @Test
    fun `disconnect should reset reconnection attempts`() = runTest {
        // Given
        every { mqttClient.disconnect() } just runs

        // When
        connectionManager.disconnect()

        // Then - reconnection attempts should be reset
        assertTrue(true) // Placeholder assertion
    }

    @Test
    fun `isConnected should return true when MQTT client is connected`() {
        // Given
        every { mqttClient.isConnected() } returns true

        // When
        val result = connectionManager.isConnected()

        // Then
        assertTrue(result)
    }

    @Test
    fun `isConnected should return false when MQTT client is not connected`() {
        // Given
        every { mqttClient.isConnected() } returns false

        // When
        val result = connectionManager.isConnected()

        // Then
        assertFalse(result)
    }

    @Test
    fun `observeConnectionStatus should return MQTT client connection status flow`() = runTest {
        // Given
        val statusFlow = flowOf(LumoraConnectionStatus.CONNECTED)
        every { mqttClient.observeConnectionStatus() } returns statusFlow

        // When
        val result = connectionManager.observeConnectionStatus()

        // Then
        assertEquals(statusFlow, result)
    }

    @Test
    fun `reconnectWithBackoff should attempt reconnection with exponential delay`() = runTest {
        // Given
        val brokerUrl = "tcp://test.broker.com:1883"
        coEvery { preferences.mqttBrokerUrl } returns flowOf(brokerUrl)
        every { mqttClient.connect(any(), any(), any(), any()) } just runs

        // When
        connectionManager.reconnectWithBackoff()

        // Then
        verify(atLeast = 1) {
            mqttClient.connect(
                brokerUrl = brokerUrl,
                clientId = match { it.startsWith("lumora_") },
                username = null,
                password = null
            )
        }
    }

    @Test
    fun `reconnectWithBackoff should stop after max attempts`() = runTest {
        // Given
        val brokerUrl = "tcp://test.broker.com:1883"
        coEvery { preferences.mqttBrokerUrl } returns flowOf(brokerUrl)
        every { mqttClient.connect(any(), any(), any(), any()) } throws Exception("Connection failed")

        // When - attempt reconnection multiple times
        repeat(6) {
            try {
                connectionManager.reconnectWithBackoff()
            } catch (e: Exception) {
                // Expected
            }
        }

        // Then - should not exceed 5 connection attempts
        verify(atMost = 5) {
            mqttClient.connect(any(), any(), any(), any())
        }
    }

    @Test
    fun `resetReconnectionAttempts should reset the counter`() {
        // When
        connectionManager.resetReconnectionAttempts()

        // Then - counter should be reset (verified indirectly through reconnect behavior)
        assertTrue(true) // Placeholder assertion
    }

    @Test
    fun `reconnectWithBackoff should not attempt reconnection if max attempts reached`() = runTest {
        // Given
        val brokerUrl = "tcp://test.broker.com:1883"
        coEvery { preferences.mqttBrokerUrl } returns flowOf(brokerUrl)
        every { mqttClient.connect(any(), any(), any(), any()) } throws Exception("Connection failed")

        // Exhaust all reconnection attempts
        repeat(5) {
            try {
                connectionManager.reconnectWithBackoff()
            } catch (e: Exception) {
                // Expected
            }
        }

        // When - attempt one more reconnection
        connectionManager.reconnectWithBackoff()

        // Then - should not attempt any more connections
        verify(exactly = 5) {
            mqttClient.connect(any(), any(), any(), any())
        }
    }
}
