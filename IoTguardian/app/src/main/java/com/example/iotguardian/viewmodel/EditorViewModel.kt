package com.example.iotguardian.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iotguardian.data.models.Component
import com.example.iotguardian.data.models.Resource
import com.example.iotguardian.data.repository.ComponentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditorViewModel @Inject constructor(
    private val componentRepository: ComponentRepository
) : ViewModel() {

    private val _components = MutableStateFlow<List<Component>>(emptyList())
    val components: StateFlow<List<Component>> = _components.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadComponents()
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
}