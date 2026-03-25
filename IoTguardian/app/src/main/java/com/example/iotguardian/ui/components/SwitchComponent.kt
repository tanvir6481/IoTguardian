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
import com.example.iotguardian.data.models.Component

@Composable
fun SwitchComponent(
    component: Component,
    onStateChange: (Int) -> Unit
) {
    var isOn by remember(component.currentValue) { mutableStateOf(component.currentValue == 1) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF111111)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = component.displayName,
                    color = Color.Green,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 16.sp
                )
                Text(
                    text = "GPIO ${component.hardwarePin}",
                    color = Color(0xFF00AA00),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }

            Switch(
                checked = isOn,
                onCheckedChange = {
                    isOn = it
                    onStateChange(if (it) 1 else 0)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.Green,
                    checkedTrackColor = Color(0xFF003300),
                    uncheckedThumbColor = Color.DarkGray,
                    uncheckedTrackColor = Color(0xFF222222)
                )
            )
        }
    }
}