package com.example.iotguardian.utils

object Constants {
    const val BASE_URL = "http://100.100.100.1:8080/"
    const val MQTT_BROKER = "tcp://100.100.100.1:1883"
    const val DEFAULT_SERVER_IP = "100.100.100.1"
    const val SENSOR_HISTORY_SIZE = 100
    const val HEARTBEAT_INTERVAL = 5000L
    const val POLLING_INTERVAL = 2000L
    const val NOTIFICATION_CHANNEL_IOT = "iot_channel"
    const val NOTIFICATION_CHANNEL_VPN = "vpn_channel"
    const val NOTIFICATION_CHANNEL_HEARTBEAT = "heartbeat_channel"
}