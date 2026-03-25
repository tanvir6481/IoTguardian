package com.example.iotguardian.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.iotguardian.vpn.TailscaleEmbeddedManager
import com.example.iotguardian.viewmodel.VPNViewModel

@Composable
fun VPNScreen(
    viewModel: VPNViewModel = hiltViewModel()
) {
    val vpnState by viewModel.vpnState.collectAsState()
    val isInstalled by viewModel.isTailscaleInstalled.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "VPN SECURE TUNNEL",
                color = Color.Green,
                fontSize = 20.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF111111)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(
                                color = when (vpnState) {
                                    is TailscaleEmbeddedManager.VPNState.Connected -> Color.Green
                                    is TailscaleEmbeddedManager.VPNState.Connecting -> Color.Yellow
                                    else -> Color.Red
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (vpnState) {
                                is TailscaleEmbeddedManager.VPNState.Connected -> "ON"
                                is TailscaleEmbeddedManager.VPNState.Connecting -> ".."
                                else -> "OFF"
                            },
                            color = Color.Black,
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = when (vpnState) {
                            is TailscaleEmbeddedManager.VPNState.Connected -> "CONNECTED"
                            is TailscaleEmbeddedManager.VPNState.Connecting -> "CONNECTING..."
                            is TailscaleEmbeddedManager.VPNState.Error -> "ERROR"
                            else -> "DISCONNECTED"
                        },
                        color = when (vpnState) {
                            is TailscaleEmbeddedManager.VPNState.Connected -> Color.Green
                            else -> Color.Red
                        },
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (vpnState is TailscaleEmbeddedManager.VPNState.Connected) {
                                viewModel.disconnectVPN()
                            } else {
                                viewModel.connectVPN()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (vpnState is TailscaleEmbeddedManager.VPNState.Connected)
                                Color.Red.copy(alpha = 0.2f)
                            else
                                Color(0xFF003300)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (vpnState is TailscaleEmbeddedManager.VPNState.Connected)
                                "DISCONNECT" else "CONNECT",
                            color = if (vpnState is TailscaleEmbeddedManager.VPNState.Connected)
                                Color.Red else Color.Green,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            if (!isInstalled) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF330000)
                    )
                ) {
                    Text(
                        "Tailscale not installed.\nPlease install from Play Store",
                        color = Color.Red,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}