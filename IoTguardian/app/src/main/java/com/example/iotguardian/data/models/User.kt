package com.example.iotguardian.data.models

data class User(
    val username: String,
    val token: String? = null,
    val sessionId: String? = null,
    val role: String = "user"
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val session_id: String,
    val expires_in: Long,
    val role: String
)