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
fun GaugeComponent(
    component: Component,
    value: Int
) {
    val percentage = (value - component.minValue).toFloat() / (component.maxValue - component.minValue).toFloat()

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
            Text(
                text = component.displayName,
                color = Color.Green,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier.size(100.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = percentage,
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Green,
                    trackColor = Color.DarkGray,
                    strokeWidth = 8.dp
                )

                Text(
                    text = "$value${component.unitLabel}",
                    color = Color.Green,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp
                )
            }
        }
    }
}