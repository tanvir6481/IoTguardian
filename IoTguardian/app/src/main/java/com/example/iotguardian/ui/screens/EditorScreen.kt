package com.example.iotguardian.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.iotguardian.data.models.Component
import com.example.iotguardian.data.models.UIType
import com.example.iotguardian.viewmodel.EditorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel = hiltViewModel()
) {
    val components by viewModel.components.collectAsState()
    var showConfigDialog by remember { mutableStateOf(false) }
    var selectedComponent by remember { mutableStateOf<Component?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "COMPONENT EDITOR",
                    color = Color.Green,
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Monospace
                )

                Button(
                    onClick = { showConfigDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF003300)
                    )
                ) {
                    Text("+ ADD", color = Color.Green, fontFamily = FontFamily.Monospace)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(components) { component ->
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
                                    component.displayName,
                                    color = Color.Green,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 16.sp
                                )
                                Text(
                                    "GPIO ${component.hardwarePin} · ${component.uiType.name}",
                                    color = Color(0xFF00AA00),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = {
                                        selectedComponent = component
                                        showConfigDialog = true
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Edit",
                                        tint = Color.Yellow
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        viewModel.deleteComponent(component.componentId)
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color.Red
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConfigDialog) {
        ComponentConfigDialog(
            component = selectedComponent,
            onSave = { component ->
                viewModel.saveComponent(component)
                showConfigDialog = false
                selectedComponent = null
            },
            onDismiss = {
                showConfigDialog = false
                selectedComponent = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComponentConfigDialog(
    component: Component?,
    onSave: (Component) -> Unit,
    onDismiss: () -> Unit
) {
    var displayName by remember { mutableStateOf(component?.displayName ?: "") }
    var hardwarePin by remember { mutableStateOf(component?.hardwarePin?.toString() ?: "12") }
    var uiType by remember { mutableStateOf(component?.uiType ?: UIType.SWITCH) }
    var defaultValue by remember { mutableStateOf(component?.defaultValue?.toString() ?: "0") }
    var minValue by remember { mutableStateOf(component?.minValue?.toString() ?: "0") }
    var maxValue by remember { mutableStateOf(component?.maxValue?.toString() ?: "100") }
    var unitLabel by remember { mutableStateOf(component?.unitLabel ?: "") }
    var isEnabled by remember { mutableStateOf(component?.isEnabled ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (component == null) "ADD COMPONENT" else "EDIT COMPONENT",
                color = Color.Green,
                fontFamily = FontFamily.Monospace
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
            ) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display Name", color = Color.Green) },
                    textStyle = LocalTextStyle.current.copy(
                        color = Color.Green,
                        fontFamily = FontFamily.Monospace
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.Green,
                        unfocusedTextColor = Color.Green,
                        focusedContainerColor = Color.Black,
                        unfocusedContainerColor = Color.Black
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = hardwarePin,
                    onValueChange = { hardwarePin = it },
                    label = { Text("GPIO Pin", color = Color.Green) },
                    textStyle = LocalTextStyle.current.copy(
                        color = Color.Green,
                        fontFamily = FontFamily.Monospace
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.Green,
                        unfocusedTextColor = Color.Green,
                        focusedContainerColor = Color.Black,
                        unfocusedContainerColor = Color.Black
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("UI Type", color = Color.Green, fontFamily = FontFamily.Monospace)
                Row {
                    UIType.values().forEach { type ->
                        FilterChip(
                            selected = uiType == type,
                            onClick = { uiType = type },
                            label = { Text(type.name, fontSize = 12.sp) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = defaultValue,
                    onValueChange = { defaultValue = it },
                    label = { Text("Default Value", color = Color.Green) },
                    textStyle = LocalTextStyle.current.copy(
                        color = Color.Green,
                        fontFamily = FontFamily.Monospace
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.Green,
                        unfocusedTextColor = Color.Green,
                        focusedContainerColor = Color.Black,
                        unfocusedContainerColor = Color.Black
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiType == UIType.SLIDER || uiType == UIType.GAUGE) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Row {
                        OutlinedTextField(
                            value = minValue,
                            onValueChange = { minValue = it },
                            label = { Text("Min", color = Color.Green) },
                            modifier = Modifier.weight(1f),
                            textStyle = LocalTextStyle.current.copy(
                                color = Color.Green,
                                fontFamily = FontFamily.Monospace
                            ),
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.Green,
                                unfocusedTextColor = Color.Green,
                                focusedContainerColor = Color.Black,
                                unfocusedContainerColor = Color.Black
                            )
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedTextField(
                            value = maxValue,
                            onValueChange = { maxValue = it },
                            label = { Text("Max", color = Color.Green) },
                            modifier = Modifier.weight(1f),
                            textStyle = LocalTextStyle.current.copy(
                                color = Color.Green,
                                fontFamily = FontFamily.Monospace
                            ),
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.Green,
                                unfocusedTextColor = Color.Green,
                                focusedContainerColor = Color.Black,
                                unfocusedContainerColor = Color.Black
                            )
                        )
                    }
                }

                if (uiType == UIType.GAUGE) {
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = unitLabel,
                        onValueChange = { unitLabel = it },
                        label = { Text("Unit Label", color = Color.Green) },
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.Green,
                            fontFamily = FontFamily.Monospace
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Green,
                            unfocusedTextColor = Color.Green,
                            focusedContainerColor = Color.Black,
                            unfocusedContainerColor = Color.Black
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enabled", color = Color.Green, fontFamily = FontFamily.Monospace)
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { isEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Green,
                            checkedTrackColor = Color(0xFF003300)
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val newComponent = Component(
                        componentId = component?.componentId ?: "comp_${System.currentTimeMillis()}",
                        displayName = displayName,
                        hardwarePin = hardwarePin.toIntOrNull() ?: 12,
                        uiType = uiType,
                        defaultValue = defaultValue.toIntOrNull() ?: 0,
                        minValue = minValue.toIntOrNull() ?: 0,
                        maxValue = maxValue.toIntOrNull() ?: 100,
                        unitLabel = unitLabel,
                        isEnabled = isEnabled
                    )
                    onSave(newComponent)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF003300)
                )
            ) {
                Text("SAVE", color = Color.Green, fontFamily = FontFamily.Monospace)
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("CANCEL", color = Color.Green, fontFamily = FontFamily.Monospace)
            }
        }
    )
}