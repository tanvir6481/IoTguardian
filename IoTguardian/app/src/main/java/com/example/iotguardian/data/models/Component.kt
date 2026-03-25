package com.example.iotguardian.data.models

import java.util.UUID

data class Component(
    val id: String = UUID.randomUUID().toString(),
    val componentId: String = "",
    val displayName: String = "",
    val hardwarePin: Int = 0,
    val uiType: UIType = UIType.SWITCH,
    val defaultValue: Int = 0,
    val minValue: Int = 0,
    val maxValue: Int = 100,
    val unitLabel: String = "",
    val actionUrl: String = "",
    val httpMethod: HttpMethod = HttpMethod.POST,
    val pollingInterval: Int = 5000,
    val iconName: String = "power_settings_new",
    val activeColor: String = "#00FF00",
    val isEnabled: Boolean = true,
    val currentValue: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)

enum class UIType {
    SWITCH, SLIDER, STEPPER, GAUGE
}

enum class HttpMethod {
    GET, POST, PUT, DELETE
}

data class CommandRequest(
    val pin: Int,
    val value: Int,
    val command: String
)

data class CommandResponse(
    val success: Boolean,
    val message: String,
    val timestamp: Long
)

sealed class Resource<T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error<T>(val message: String, val code: Int = -1) : Resource<T>()
    object Loading : Resource<Nothing>()
}