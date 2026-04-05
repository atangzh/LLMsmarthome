package com.company.smarthome.iot.protocol.mqtt

import android.content.Context
import com.company.smarthome.core.logging.LumoraLogger
import com.company.smarthome.iot.device.LumoraConnectionStatus
import info.mqtt.android.service.MqttAndroidClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.eclipse.paho.client.mqttv3.IMqttActionListener
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.IMqttToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttException
import org.eclipse.paho.client.mqttv3.MqttMessage
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of LumoraMqttClient using Eclipse Paho Android Service
 *
 * This class provides thread-safe MQTT operations with automatic reconnection
 * and message flow management.
 *
 * @property context Android application context
 * @property logger Logger instance for debugging and error tracking
 */
@Singleton
class LumoraMqttClientImpl @Inject constructor(
    private val context: Context,
    private val logger: LumoraLogger
) : LumoraMqttClient {

    private var mqttClient: MqttAndroidClient? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Thread-safe flows for messages and connection status
    private val _messageFlow = MutableSharedFlow<LumoraMqttMessage>(
        replay = 0,
        extraBufferCapacity = 100
    )
    private val _connectionStatusFlow = MutableStateFlow(LumoraConnectionStatus.DISCONNECTED)

    // Keep track of subscribed topics for reconnection
    private val subscribedTopics = mutableSetOf<Pair<String, Int>>()

    // Synchronization lock for thread safety
    private val lock = Any()

    override fun connect(
        brokerUrl: String,
        clientId: String,
        username: String?,
        password: String?
    ) {
        synchronized(lock) {
            try {
                logger.d("Connecting to MQTT broker: $brokerUrl with clientId: $clientId")
                _connectionStatusFlow.value = LumoraConnectionStatus.CONNECTING

                // Create MQTT client
                mqttClient = MqttAndroidClient(context, brokerUrl, clientId).apply {
                    setCallback(createMqttCallback())
                }

                // Configure connection options
                val options = MqttConnectOptions().apply {
                    isAutomaticReconnect = true
                    isCleanSession = false
                    keepAliveInterval = 60
                    connectionTimeout = 30

                    // Set credentials if provided
                    if (username != null) {
                        userName = username
                    }
                    if (password != null) {
                        setPassword(password.toCharArray())
                    }
                }

                // Connect to broker
                mqttClient?.connect(options, null, object : IMqttActionListener {
                    override fun onSuccess(asyncActionToken: IMqttToken?) {
                        logger.i("Successfully connected to MQTT broker")
                        _connectionStatusFlow.value = LumoraConnectionStatus.CONNECTED
                        resubscribeToTopics()
                    }

                    override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                        val errorMsg = if (exception != null) {
                            "Failed to connect to MQTT broker: ${exception.javaClass.simpleName} - ${exception.message}"
                        } else {
                            "Failed to connect to MQTT broker: Unknown error"
                        }
                        
                        if (exception != null) {
                            logger.e(exception, errorMsg, "brokerUrl" to brokerUrl, "clientId" to clientId)
                        } else {
                            logger.e(errorMsg, "brokerUrl" to brokerUrl, "clientId" to clientId)
                        }
                        _connectionStatusFlow.value = LumoraConnectionStatus.ERROR
                    }
                })
            } catch (e: MqttException) {
                logger.e(
                    e, 
                    "MQTT connection exception: ${e.message}", 
                    "reasonCode" to e.reasonCode,
                    "brokerUrl" to brokerUrl
                )
                _connectionStatusFlow.value = LumoraConnectionStatus.ERROR
            }
        }
    }

    override fun disconnect() {
        synchronized(lock) {
            try {
                logger.d("Disconnecting from MQTT broker")
                mqttClient?.disconnect(null, object : IMqttActionListener {
                    override fun onSuccess(asyncActionToken: IMqttToken?) {
                        logger.i("Successfully disconnected from MQTT broker")
                        _connectionStatusFlow.value = LumoraConnectionStatus.DISCONNECTED
                        mqttClient?.close()
                        mqttClient = null
                    }

                    override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                        if (exception != null) {
                            logger.e(exception, "Failed to disconnect from MQTT broker")
                        } else {
                            logger.e("Failed to disconnect from MQTT broker")
                        }
                        _connectionStatusFlow.value = LumoraConnectionStatus.ERROR
                    }
                })
            } catch (e: MqttException) {
                logger.e(e, "MQTT disconnection exception")
                _connectionStatusFlow.value = LumoraConnectionStatus.ERROR
            }
        }
    }

    override fun subscribe(topic: String, qos: Int) {
        synchronized(lock) {
            try {
                logger.d("Subscribing to topic: $topic with QoS: $qos")
                
                // Validate QoS level
                require(qos in 0..2) { "QoS must be 0, 1, or 2" }

                mqttClient?.subscribe(topic, qos, null, object : IMqttActionListener {
                    override fun onSuccess(asyncActionToken: IMqttToken?) {
                        logger.i("Successfully subscribed to topic: $topic")
                        subscribedTopics.add(topic to qos)
                    }

                    override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                        if (exception != null) {
                            logger.e(exception, "Failed to subscribe to topic: $topic")
                        } else {
                            logger.e("Failed to subscribe to topic: $topic")
                        }
                    }
                })
            } catch (e: MqttException) {
                logger.e(e, "MQTT subscription exception for topic: $topic")
            }
        }
    }

    override fun unsubscribe(topic: String) {
        synchronized(lock) {
            try {
                logger.d("Unsubscribing from topic: $topic")
                mqttClient?.unsubscribe(topic, null, object : IMqttActionListener {
                    override fun onSuccess(asyncActionToken: IMqttToken?) {
                        logger.i("Successfully unsubscribed from topic: $topic")
                        subscribedTopics.removeIf { it.first == topic }
                    }

                    override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                        if (exception != null) {
                            logger.e(exception, "Failed to unsubscribe from topic: $topic")
                        } else {
                            logger.e("Failed to unsubscribe from topic: $topic")
                        }
                    }
                })
            } catch (e: MqttException) {
                logger.e(e, "MQTT unsubscription exception for topic: $topic")
            }
        }
    }

    override fun publish(
        topic: String,
        payload: String,
        qos: Int,
        retained: Boolean
    ) {
        synchronized(lock) {
            try {
                logger.d("Publishing to topic: $topic with QoS: $qos, retained: $retained")
                
                // Validate QoS level
                require(qos in 0..2) { "QoS must be 0, 1, or 2" }

                val message = MqttMessage(payload.toByteArray()).apply {
                    this.qos = qos
                    isRetained = retained
                }

                mqttClient?.publish(topic, message, null, object : IMqttActionListener {
                    override fun onSuccess(asyncActionToken: IMqttToken?) {
                        logger.d("Successfully published to topic: $topic")
                    }

                    override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                        if (exception != null) {
                            logger.e(exception, "Failed to publish to topic: $topic")
                        } else {
                            logger.e("Failed to publish to topic: $topic")
                        }
                    }
                })
            } catch (e: MqttException) {
                logger.e(e, "MQTT publish exception for topic: $topic")
            }
        }
    }

    override fun observeMessages(): Flow<LumoraMqttMessage> {
        return _messageFlow.asSharedFlow()
    }

    override fun observeConnectionStatus(): Flow<LumoraConnectionStatus> {
        return _connectionStatusFlow.asStateFlow()
    }

    override fun isConnected(): Boolean {
        return mqttClient?.isConnected == true
    }

    /**
     * Create MQTT callback for handling connection events and incoming messages
     */
    private fun createMqttCallback(): MqttCallback {
        return object : MqttCallback {
            override fun messageArrived(topic: String, message: MqttMessage) {
                scope.launch {
                    try {
                        val payload = String(message.payload)
                        logger.d("Message arrived on topic: $topic")
                        
                        val mqttMessage = LumoraMqttMessage(
                            topic = topic,
                            payload = payload,
                            timestamp = System.currentTimeMillis()
                        )
                        
                        _messageFlow.emit(mqttMessage)
                    } catch (e: Exception) {
                        logger.e(e, "Error processing incoming message")
                    }
                }
            }

            override fun connectionLost(cause: Throwable?) {
                if (cause != null) {
                    logger.w(cause, "MQTT connection lost")
                } else {
                    logger.w("MQTT connection lost")
                }
                _connectionStatusFlow.value = LumoraConnectionStatus.DISCONNECTED
                // Paho will automatically attempt reconnection if isAutomaticReconnect is true
            }

            override fun deliveryComplete(token: IMqttDeliveryToken?) {
                logger.d("Message delivery complete")
            }
        }
    }

    /**
     * Resubscribe to all previously subscribed topics after reconnection
     */
    private fun resubscribeToTopics() {
        scope.launch {
            subscribedTopics.forEach { (topic, qos) ->
                try {
                    logger.d("Resubscribing to topic: $topic")
                    subscribe(topic, qos)
                } catch (e: Exception) {
                    logger.e(e, "Failed to resubscribe to topic: $topic")
                }
            }
        }
    }

    companion object {
        private const val TAG = "LumoraMqttClient"
    }
}
