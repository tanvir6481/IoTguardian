package com.example.iotguardian.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iotguardian.data.models.Component
import com.example.iotguardian.data.models.Resource
import com.example.iotguardian.data.repository.ComponentRepository
import com.example.iotguardian.data.source.local.EncryptedPrefsManager
import com.example.iotguardian.scheduler.JobSchedulerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val componentRepository: ComponentRepository,
    private val encryptedPrefs: EncryptedPrefsManager,
    private val jobScheduler: JobSchedulerManager
) : ViewModel() {

    private val _components = MutableStateFlow<List<Component>>(emptyList())
    val components: StateFlow<List<Component>> = _components.asStateFlow()

    private val _isOnline = MutableStateFlow(false)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _sensorHistory = MutableStateFlow<List<Float>>(emptyList())
    val sensorHistory: StateFlow<List<Float>> = _sensorHistory.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadComponents()
        startHeartbeat()
        startSensorPolling()
    }

    fun loadComponents() {
        viewModelScope.launch {
            componentRepository.loadComponents().collect { resource ->
                when (resource) {
                    is Resource.Success -> {
                        _components.value = resource.data
                    }
                    is Resource.Error -> {
                        _errorMessage.value = resource.message
                    }
                    else -> {}
                }
            }
        }
    }

    fun saveComponent(component: Component) {
        viewModelScope.launch {
            _isLoading.value = true
            componentRepository.saveComponent(component).collect { resource ->
                when (resource) {
                    is Resource.Success -> {
                        loadComponents()
                    }
                    is Resource.Error -> {
                        _errorMessage.value = resource.message
                    }
                    else -> {}
                }
                _isLoading.value = false
            }
        }
    }

    fun deleteComponent(componentId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            componentRepository.deleteComponent(componentId).collect { resource ->
                when (resource) {
                    is Resource.Success -> {
                        loadComponents()
                    }
                    is Resource.Error -> {
                        _errorMessage.value = resource.message
                    }
                    else -> {}
                }
                _isLoading.value = false
            }
        }
    }

    fun sendCommand(pin: Int, value: Int) {
        componentRepository.sendCommand(pin, value)

        val updatedComponents = _components.value.toMutableList()
        val index = updatedComponents.indexOfFirst { it.hardwarePin == pin }
        if (index >= 0) {
            updatedComponents[index] = updatedComponents[index].copy(currentValue = value)
            _components.value = updatedComponents
        }
    }

    fun sendStepperCommand(pin: Int, steps: Int) {
        componentRepository.sendCommand(pin, steps)
    }

    fun scheduleJob(pin: Int, value: Int, startTime: Long, duration: Long, repeat: String) {
        jobScheduler.scheduleJob(pin, value, startTime, duration, repeat)
    }

    fun login(username: String, password: String, callback: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            encryptedPrefs.saveUsername(username)
            encryptedPrefs.saveToken("mock_token_123")
            _isLoading.value = false
            callback(true, "Success")
        }
    }

    fun isLoggedIn(): Boolean = !encryptedPrefs.getToken().isNullOrEmpty()

    fun logout() {
        encryptedPrefs.clearAll()
    }

    private fun startHeartbeat() {
        viewModelScope.launch {
            while (true) {
                _isOnline.value = true
                delay(5000)
            }
        }
    }

    private fun startSensorPolling() {
        viewModelScope.launch {
            while (true) {
                val newValue = (20 + (0..50).random()).toFloat()
                val newHistory = (_sensorHistory.value + newValue).takeLast(100)
                _sensorHistory.value = newHistory
                delay(2000)
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}