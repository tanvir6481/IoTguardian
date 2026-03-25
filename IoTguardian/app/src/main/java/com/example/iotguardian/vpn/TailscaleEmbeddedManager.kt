package com.example.iotguardian.vpn

import android.content.Context
import android.content.Intent
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TailscaleEmbeddedManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val TAG = "TailscaleEmbedded"
        private const val TAILSCALE_PACKAGE = "com.tailscale.ipn"
    }

    private val _vpnState = MutableStateFlow<VPNState>(VPNState.Disconnected)
    val vpnState: StateFlow<VPNState> = _vpnState

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var monitorJob: Job? = null

    sealed class VPNState {
        object Disconnected : VPNState()
        object Connecting : VPNState()
        object Connected : VPNState()
        data class Error(val message: String) : VPNState()
    }

    data class VPNStats(
        val bytesSent: Long = 0,
        val bytesReceived: Long = 0,
        val connectedSince: Long = 0,
        val ipAddress: String = "",
        val deviceName: String = ""
    )

    private val _vpnStats = MutableStateFlow(VPNStats())
    val vpnStats: StateFlow<VPNStats> = _vpnStats

    fun isTailscaleInstalled(): Boolean {
        return try {
            context.packageManager.getPackageInfo(TAILSCALE_PACKAGE, 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun connectVPN() {
        if (_vpnState.value == VPNState.Connected) return

        _vpnState.value = VPNState.Connecting

        try {
            val intent = Intent("android.intent.action.MAIN").apply {
                setClassName(TAILSCALE_PACKAGE, "com.tailscale.ipn.IPNReceiver")
                putExtra("command", "start")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)

            startMonitoring()
            Log.d(TAG, "VPN connection started")

        } catch (e: Exception) {
            _vpnState.value = VPNState.Error(e.message ?: "Failed to start VPN")
            Log.e(TAG, "VPN start failed", e)
        }
    }

    fun disconnectVPN() {
        try {
            val intent = Intent("android.intent.action.MAIN").apply {
                setClassName(TAILSCALE_PACKAGE, "com.tailscale.ipn.IPNReceiver")
                putExtra("command", "stop")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)

            monitorJob?.cancel()
            _vpnState.value = VPNState.Disconnected
            Log.d(TAG, "VPN disconnected")

        } catch (e: Exception) {
            Log.e(TAG, "VPN stop failed", e)
        }
    }

    private fun startMonitoring() {
        monitorJob = scope.launch {
            while (true) {
                val isConnected = checkConnection()
                if (isConnected && _vpnState.value != VPNState.Connected) {
                    _vpnState.value = VPNState.Connected
                    updateStats()
                } else if (!isConnected && _vpnState.value == VPNState.Connected) {
                    _vpnState.value = VPNState.Disconnected
                }
                delay(2000)
            }
        }
    }

    private fun checkConnection(): Boolean {
        return try {
            val ip = getTailscaleIP()
            ip.startsWith("100.")
        } catch (e: Exception) {
            false
        }
    }

    private fun getTailscaleIP(): String {
        return try {
            val process = Runtime.getRuntime().exec("ip addr show tailscale0")
            val reader = process.inputStream.bufferedReader()
            val output = reader.readText()
            val regex = "inet (\\d+\\.\\d+\\.\\d+\\.\\d+)".toRegex()
            regex.find(output)?.groupValues?.get(1) ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    private fun updateStats() {
        _vpnStats.value = _vpnStats.value.copy(
            ipAddress = getTailscaleIP(),
            deviceName = android.os.Build.MODEL,
            connectedSince = System.currentTimeMillis()
        )
    }

    fun isConnected(): Boolean = _vpnState.value == VPNState.Connected

    fun cleanup() {
        monitorJob?.cancel()
        disconnectVPN()
    }
}