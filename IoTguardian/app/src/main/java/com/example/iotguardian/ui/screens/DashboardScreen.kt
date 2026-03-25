package com.example.iotguardian.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.iotguardian.data.models.UIType
import com.example.iotguardian.ui.components.*
import com.example.iotguardian.viewmodel.MainViewModel

@Composable
fun DashboardScreen(
    viewModel: MainViewModel = hiltViewModel()
) {
    val components by viewModel.components.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val sensorHistory by viewModel.sensorHistory.collectAsState()
    var showScheduler by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "IoT GUARDIAN",
                        color = Color.Green,
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    color = if (isOnline) Color.Green else Color.Red,
                                    shape = CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isOnline) "ONLINE" else "OFFLINE",
                            color = if (isOnline) Color.Green else Color.Red,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF111111)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            "LIVE DATA",
                            color = Color.Green,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ChartComponent(
                            data = sensorHistory
                        )
                    }
                }
            }

            items(components) { component ->
                if (component.isEnabled) {
                    when (component.uiType) {
                        UIType.SWITCH -> SwitchComponent(
                            component = component,
                            onStateChange = { value ->
                                viewModel.sendCommand(component.hardwarePin, value)
                            }
                        )
                        UIType.SLIDER -> SliderComponent(
                            component = component,
                            onValueChange = { value ->
                                viewModel.sendCommand(component.hardwarePin, value)
                            }
                        )
                        UIType.STEPPER -> StepperComponent(
                            component = component,
                            onStep = { steps ->
                                viewModel.sendStepperCommand(component.hardwarePin, steps)
                            }
                        )
                        UIType.GAUGE -> GaugeComponent(
                            component = component,
                            value = component.currentValue
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = { showScheduler = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF003300)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.Green)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SCHEDULE JOB", color = Color.Green, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }

    if (showScheduler) {
        SchedulerDialog(
            onSchedule = { pin, value, startTime, duration, repeat ->
                viewModel.scheduleJob(pin, value, startTime, duration, repeat)
            },
            onDismiss = { showScheduler = false }
        )
    }
}