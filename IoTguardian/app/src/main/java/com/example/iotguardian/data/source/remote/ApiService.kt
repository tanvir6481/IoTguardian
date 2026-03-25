package com.example.iotguardian.data.source.remote

import com.example.iotguardian.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("command")
    suspend fun sendCommand(
        @Header("Authorization") token: String,
        @Body request: CommandRequest
    ): Response<CommandResponse>

    @GET("components")
    suspend fun getComponents(@Header("Authorization") token: String): Response<List<Component>>

    @POST("components")
    suspend fun saveComponent(
        @Header("Authorization") token: String,
        @Body component: Component
    ): Response<Component>

    @DELETE("components/{componentId}")
    suspend fun deleteComponent(
        @Header("Authorization") token: String,
        @Path("componentId") componentId: String
    ): Response<Map<String, Any>>
}