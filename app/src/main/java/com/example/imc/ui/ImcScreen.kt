package com.example.imc.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.imc.data.model.ImcHistorialItem
import com.example.imc.ui.components.ImcTermometro
import com.example.imc.ui.viewmodel.ImcViewModel

@Composable
fun ImcScreen(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    viewModel: ImcViewModel = viewModel()
) {
    var peso by remember { mutableStateOf("") }
    var altura by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }
    var sexo by remember { mutableStateOf("hombre") }
    var mostrarHistorial by remember { mutableStateOf(false) }

    val uiState = viewModel.uiState

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarError()
        }
    }

    if (mostrarHistorial) {
        HistorialView(
            historial = uiState.historial,
            isLoading = uiState.isLoadingHistorial,
            onEliminar = { viewModel.eliminarRegistro(it) },
            onVolver = { mostrarHistorial = false }
        )
    } else {
        CalculadoraView(
            peso = peso,
            onPesoChange = { peso = it },
            altura = altura,
            onAlturaChange = { altura = it },
            edad = edad,
            onEdadChange = { edad = it },
            sexo = sexo,
            onSexoChange = { sexo = it },
            uiState = uiState,
            onCalcular = { viewModel.calcularImc(peso, altura, edad, sexo) },
            onVerHistorial = { mostrarHistorial = true }
        )
    }
}

@Composable
private fun CalculadoraView(
    peso: String,
    onPesoChange: (String) -> Unit,
    altura: String,
    onAlturaChange: (String) -> Unit,
    edad: String,
    onEdadChange: (String) -> Unit,
    sexo: String,
    onSexoChange: (String) -> Unit,
    uiState: com.example.imc.ui.viewmodel.ImcUiState,
    onCalcular: () -> Unit,
    onVerHistorial: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Calculadora de IMC",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Ingresa tus datos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(onClick = onVerHistorial) {
                Icon(Icons.Default.History, contentDescription = null)
                Spacer(modifier = Modifier.size(4.dp))
                Text("Historial")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Formulario
        OutlinedTextField(
            value = peso,
            onValueChange = onPesoChange,
            label = { Text("Peso (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Text("⚖️") }
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = altura,
            onValueChange = onAlturaChange,
            label = { Text("Altura (cm)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Text("📏") }
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = edad,
            onValueChange = onEdadChange,
            label = { Text("Edad (opcional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Text("🎂") }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text("Sexo:", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = sexo == "hombre", onClick = { onSexoChange("hombre") })
                Text("Hombre")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = sexo == "mujer", onClick = { onSexoChange("mujer") })
                Text("Mujer")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onCalcular,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = !uiState.isLoading
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(end = 8.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                Text("Calculando...")
            } else {
                Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("Calcular IMC", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Resultado con termómetro
        AnimatedVisibility(
            visible = uiState.resultado != null,
            enter = fadeIn() + expandVertically()
        ) {
            uiState.resultado?.let { resultado ->
                val colorResultado = try {
                    Color(android.graphics.Color.parseColor(resultado.color))
                } catch (_: Exception) {
                    MaterialTheme.colorScheme.primary
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Termómetro
                        ImcTermometro(
                            imc = resultado.imc,
                            color = colorResultado,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.size(16.dp))

                        // Info textual
                        Column(modifier = Modifier.weight(1.5f)) {
                            Text(
                                text = resultado.categoria,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorResultado
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = resultado.recomendacion,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoRow("Peso ideal:", "${resultado.peso_ideal} kg")
                            InfoRow("Rango saludable:", "${resultado.peso_minimo_saludable} - ${resultado.peso_maximo_saludable} kg")
                            val diffText = when {
                                resultado.diferencia_peso > 0 -> "+${resultado.diferencia_peso} kg sobre ideal"
                                resultado.diferencia_peso < 0 -> "${resultado.diferencia_peso} kg bajo ideal"
                                else -> "Peso ideal alcanzado"
                            }
                            InfoRow("Diferencia:", diffText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
    Spacer(modifier = Modifier.height(4.dp))
}

@Composable
private fun HistorialView(
    historial: List<ImcHistorialItem>,
    isLoading: Boolean,
    onEliminar: (Int) -> Unit,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Historial de IMC",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedButton(onClick = onVolver) {
                Text("Volver")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${historial.size} registros guardados",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (historial.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No hay registros aún", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Calcula tu IMC para guardar el primer registro",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(historial, key = { it.id }) { item ->
                    HistorialCard(item = item, onEliminar = { onEliminar(item.id) })
                }
            }
        }
    }
}

@Composable
private fun HistorialCard(
    item: ImcHistorialItem,
    onEliminar: () -> Unit
) {
    val colorCategoria = try {
        Color(android.graphics.Color.parseColor(item.color))
    } catch (_: Exception) {
        MaterialTheme.colorScheme.primary
    }

    var expandido by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.fecha.substringBefore("T"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "IMC: ${item.imc}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorCategoria
                    )
                    Text(
                        text = item.categoria,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colorCategoria
                    )
                }

                Row {
                    IconButton(onClick = { expandido = !expandido }) {
                        Icon(
                            imageVector = if (expandido) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Expandir"
                        )
                    }
                    IconButton(onClick = onEliminar) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expandido) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoRow("Peso:", "${item.peso} kg")
                    InfoRow("Altura:", "${item.altura} cm")
                    InfoRow("Sexo:", item.sexo.replaceFirstChar { it.uppercase() })
                    item.edad?.let { InfoRow("Edad:", "$it años") }
                    InfoRow("Peso ideal:", "${item.peso_ideal} kg")
                    InfoRow("Rango saludable:", "${item.peso_minimo_saludable} - ${item.peso_maximo_saludable} kg")
                }
            }
        }
    }
}
