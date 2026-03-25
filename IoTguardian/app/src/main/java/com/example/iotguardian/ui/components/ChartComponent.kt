package com.example.iotguardian.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChartComponent(
    data: List<Float>,
    modifier: Modifier = Modifier
) {
    Column {
        Canvas(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            if (data.isEmpty()) return@Canvas

            val width = size.width
            val height = size.height
            val maxValue = data.maxOrNull() ?: 1f
            val stepX = width / (data.size - 1)

            val path = Path()
            for (i in data.indices) {
                val x = i * stepX
                val y = height - (data[i] / maxValue * height)

                if (i == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }

            drawPath(
                path = path,
                color = Color.Green,
                style = Stroke(width = 2f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("22:11", color = Color(0xFF008800), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Text("22:12", color = Color(0xFF008800), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Text("22:13", color = Color(0xFF008800), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Text("22:14", color = Color(0xFF008800), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
        }
    }
}