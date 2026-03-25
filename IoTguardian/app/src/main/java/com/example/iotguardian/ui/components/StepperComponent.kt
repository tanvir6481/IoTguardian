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
fun StepperComponent(
    component: Component,
    onStep: (Int) -> Unit
) {
    var steps by remember { mutableStateOf(0) }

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
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { onStep(-100) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF003300)
                    )
                ) {
                    Text("<<", color = Color.Green)
                }

                Button(
                    onClick = { onStep(-10) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF003300)
                    )
                ) {
                    Text("<", color = Color.Green)
                }

                Text(
                    text = "$steps",
                    color = Color.Green,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Button(
                    onClick = { onStep(10) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF003300)
                    )
                ) {
                    Text(">", color = Color.Green)
                }

                Button(
                    onClick = { onStep(100) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF003300)
                    )
                ) {
                    Text(">>", color = Color.Green)
                }
            }
        }
    }
}