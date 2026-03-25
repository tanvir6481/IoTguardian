package com.example.iotguardian.data.repository

import com.example.iotguardian.data.models.*
import com.example.iotguardian.data.source.local.EncryptedPrefsManager
import com.example.iotguardian.data.source.local.LocalCacheManager
import com.example.iotguardian.data.source.remote.ApiService
import com.example.iotguardian.data.source.remote.MqttService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ComponentRepository @Inject constructor(
    private val apiService: ApiService,
    private val mqttService: MqttService,
    private val encryptedPrefs: EncryptedPrefsManager,
    private val localCache: LocalCacheManager
) {

    suspend fun loadComponents(): Flow<Resource<List<Component>>> = flow {
        emit(Resource.Loading as Resource<List<Component>>)

        try {
            val token = encryptedPrefs.getToken()

            if (token != null) {
                val response = apiService.getComponents("Bearer $token")
                if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                    localCache.saveComponents(response.body()!!)
                    emit(Resource.Success(response.body()!!))
                    return@flow
                }
            }

            val cachedComponents = localCache.loadComponents()
            if (cachedComponents.isNotEmpty()) {
                emit(Resource.Success(cachedComponents))
            } else {
                emit(Resource.Error("No components found"))
            }

        } catch (e: Exception) {
            val cachedComponents = localCache.loadComponents()
            if (cachedComponents.isNotEmpty()) {
                emit(Resource.Success(cachedComponents))
            } else {
                emit(Resource.Error("Failed: ${e.message}"))
            }
        }
    }

    suspend fun saveComponent(component: Component): Flow<Resource<Component>> = flow {
        emit(Resource.Loading as Resource<Component>)

        try {
            val token = encryptedPrefs.getToken()
            if (token == null) {
                emit(Resource.Error("Not authenticated"))
                return@flow
            }

            val response = apiService.saveComponent("Bearer $token", component)

            if (response.isSuccessful && response.body() != null) {
                val allComponents = localCache.loadComponents().toMutableList()
                val index = allComponents.indexOfFirst { it.componentId == component.componentId }
                if (index >= 0) {
                    allComponents[index] = component
                } else {
                    allComponents.add(component)
                }
                localCache.saveComponents(allComponents)
                emit(Resource.Success(component))
            } else {
                emit(Resource.Error("Failed to save"))
            }

        } catch (e: Exception) {
            emit(Resource.Error("Network error: ${e.message}"))
        }
    }

    suspend fun deleteComponent(componentId: String): Flow<Resource<String>> = flow {
        emit(Resource.Loading as Resource<String>)

        try {
            val token = encryptedPrefs.getToken()
            if (token == null) {
                emit(Resource.Error("Not authenticated"))
                return@flow
            }

            val response = apiService.deleteComponent("Bearer $token", componentId)

            if (response.isSuccessful) {
                val allComponents = localCache.loadComponents().toMutableList()
                allComponents.removeAll { it.componentId == componentId }
                localCache.saveComponents(allComponents)
                emit(Resource.Success("Component deleted"))
            } else {
                emit(Resource.Error("Failed to delete"))
            }

        } catch (e: Exception) {
            emit(Resource.Error("Network error: ${e.message}"))
        }
    }

    fun sendCommand(pin: Int, value: Int) {
        mqttService.sendCommand(pin, value)
    }
}