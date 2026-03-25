package com.example.iotguardian.viewmodel

import androidx.lifecycle.ViewModel
import com.example.iotguardian.vpn.TailscaleEmbeddedManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class VPNViewModel @Inject constructor(
    private val vpnManager: TailscaleEmbeddedManager
) : ViewModel() {

    val vpnState = vpnManager.vpnState

    private val _isTailscaleInstalled = MutableStateFlow(false)
    val isTailscaleInstalled: StateFlow<Boolean> = _isTailscaleInstalled.asStateFlow()

    init {
        _isTailscaleInstalled.value = vpnManager.isTailscaleInstalled()
    }

    fun connectVPN() {
        vpnManager.connectVPN()
    }

    fun disconnectVPN() {
        vpnManager.disconnectVPN()
    }

    override fun onCleared() {
        super.onCleared()
        vpnManager.cleanup()
    }
}