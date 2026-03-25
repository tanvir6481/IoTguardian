package com.example.iotguardian.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SchedulerDialog(
    onSchedule: (pin: Int, value: Int, startTime: Long, duration: Long, repeat: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedPin by remember { mutableStateOf(12) }
    var selectedValue by remember { mutableStateOf(1) }
    var duration by remember { mutableStateOf(10) }
    var repeatType by remember { mutableStateOf("Once") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Schedule Job",
                color = Color.Green,
                fontFamily = FontFamily.Monospace
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Select Pin", color = Color.Green, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                Row {
                    listOf(12, 13, 14, 15).forEach { pin ->
                        FilterChip(
                            selected = selectedPin == pin,
                            onClick = { selectedPin = pin },
                            label = { Text("GPIO$pin", fontSize = 12.sp) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Action", color = Color.Green, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                Row {
                    FilterChip(
                        selected = selectedValue == 1,
                        onClick = { selectedValue = 1 },
                        label = { Text("ON", fontSize = 12.sp) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = selectedValue == 0,
                        onClick = { selectedValue = 0 },
                        label = { Text("OFF", fontSize = 12.sp) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Duration (minutes)", color = Color.Green, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                Slider(
                    value = duration.toFloat(),
                    onValueChange = { duration = it.toInt() },
                    valueRange = 1f..43200f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.Green,
                        activeTrackColor = Color.Green
                    )
                )
                Text(
                    when {
                        duration < 60 -> "$duration minutes"
                        duration < 1440 -> "${duration / 60} hours"
                        else -> "${duration / 1440} days"
                    },
                    color = Color(0xFF00AA00),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Repeat", color = Color.Green, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                Row {
                    listOf("Once", "Daily", "Weekly", "Monthly").forEach { repeat ->
                        FilterChip(
                            selected = repeatType == repeat,
                            onClick = { repeatType = repeat },
                            label = { Text(repeat, fontSize = 12.sp) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSchedule(
                        selectedPin,
                        selectedValue,
                        System.currentTimeMillis() + 5000,
                        duration * 60000L,
                        repeatType
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF003300)
                )
            ) {
                Text("SCHEDULE", color = Color.Green, fontFamily = FontFamily.Monospace)
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("CANCEL", color = Color.Green, fontFamily = FontFamily.Monospace)
            }
        }
    )
}