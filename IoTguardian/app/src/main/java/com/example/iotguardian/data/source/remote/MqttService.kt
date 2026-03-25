package com.example.iotguardian.data.source.remote

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.eclipse.paho.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MqttService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var mqttClient: MqttAndroidClient? = null

    private val _connectionState = MutableStateFlow(false)
    val connectionState: StateFlow<Boolean> = _connectionState

    private val scope = CoroutineScope(Dispatchers.IO)

    fun connect(brokerUrl: String = "tcp://100.100.100.1:1883") {
        try {
            val clientId = "IoTGuardian_${System.currentTimeMillis()}"
            mqttClient = MqttAndroidClient(context, brokerUrl, clientId)

            val options = MqttConnectOptions().apply {
                isCleanSession = true
                connectionTimeout = 30
                keepAliveInterval = 60
            }

            mqttClient?.setCallback(object : MqttCallback {
                override fun connectionLost(cause: Throwable?) {
                    _connectionState.value = false
                }

                override fun messageArrived(topic: String?, message: MqttMessage?) {
                    Log.d("MQTT", "Message: ${String(message?.payload ?: byteArrayOf())}")
                }

                override fun deliveryComplete(token: IMqttDeliveryToken?) {}
            })

            mqttClient?.connect(options, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    _connectionState.value = true
                    mqttClient?.subscribe("home/esp32_01/status", 1)
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    _connectionState.value = false
                }
            })

        } catch (e: Exception) {
            Log.e("MQTT", "Error: ${e.message}")
        }
    }

    fun publish(topic: String, message: String) {
        try {
            val mqttMessage = MqttMessage(message.toByteArray())
            mqttMessage.qos = 1
            mqttClient?.publish(topic, mqttMessage)
        } catch (e: Exception) {
            Log.e("MQTT", "Publish error: ${e.message}")
        }
    }

    fun sendCommand(pin: Int, value: Int) {
        val json = "{\"pin\": $pin, \"val\": $value}"
        publish("home/esp32_01/commands", json)
    }

    fun disconnect() {
        try {
            mqttClient?.disconnect()
            mqttClient = null
            _connectionState.value = false
        } catch (e: Exception) {
            Log.e("MQTT", "Disconnect error: ${e.message}")
        }
    }
}