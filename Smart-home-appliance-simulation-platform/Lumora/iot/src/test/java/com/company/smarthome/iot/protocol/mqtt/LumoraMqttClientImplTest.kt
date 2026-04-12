package com.company.smarthome.iot.protocol.mqtt

import android.content.Context
import com.company.smarthome.core.logging.LumoraLogger
import com.company.smarthome.iot.device.LumoraConnectionStatus
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

/**
 * Unit tests for LumoraMqttClientImpl
 *
 * Note: These tests use mocks for Android-specific components.
 * Full integration tests should be run on an Android device or emulator.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LumoraMqttClientImplTest {

    private lateinit var context: Context
    private lateinit var logger: LumoraLogger
    private lateinit var mqttClient: LumoraMqttClientImpl

    @Before
    fun setup() {
        context = mockk(relaxed = true)
        logger = mockk(relaxed = true)
        
        // Mock logger methods
        every { logger.d(any(), any()) } returns Unit
        every { logger.i(any(), any()) } returns Unit
        every { logger.w(any(), any(), any()) } returns Unit
        every { logger.e(any(), any(), any()) } returns Unit

        mqttClient = LumoraMqttClientImpl(context, logger)
    }

    @Test
    fun `initial connection status should be DISCONNECTED`() = runTest {
        val status = mqttClient.observeConnectionStatus().first()
        assertEquals(LumoraConnectionStatus.DISCONNECTED, status)
    }

    @Test
    fun `isConnected should return false initially`() {
        assertFalse(mqttClient.isConnected())
    }

    @Test
    fun `connect should log connection attempt`() {
        mqttClient.connect(
            brokerUrl = "tcp://test.mosquitto.org:1883",
            clientId = "test_client"
        )

        verify { logger.d("LumoraMqttClient", any()) }
    }

    @Test
    fun `subscribe should validate QoS level`() {
        try {
            mqttClient.subscribe("test/topic", qos = 3)
            fail("Should throw IllegalArgumentException for invalid QoS")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message?.contains("QoS") == true)
        }
    }

    @Test
    fun `publish should validate QoS level`() {
        try {
            mqttClient.publish("test/topic", "payload", qos = -1)
            fail("Should throw IllegalArgumentException for invalid QoS")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message?.contains("QoS") == true)
        }
    }

    @Test
    fun `disconnect should log disconnection attempt`() {
        mqttClient.disconnect()
        verify { logger.d("LumoraMqttClient", any()) }
    }

    @Test
    fun `observeMessages should return SharedFlow`() = runTest {
        val flow = mqttClient.observeMessages()
        assertNotNull(flow)
    }

    @Test
    fun `observeConnectionStatus should return StateFlow`() = runTest {
        val flow = mqttClient.observeConnectionStatus()
        assertNotNull(flow)
    }
}
