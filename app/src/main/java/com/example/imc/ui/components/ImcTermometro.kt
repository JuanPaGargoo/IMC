package com.example.imc.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ImcTermometro(
    imc: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    val animatedValue = remember { Animatable(10f) }

    LaunchedEffect(imc) {
        animatedValue.animateTo(
            targetValue = imc.toFloat().coerceIn(10f, 50f),
            animationSpec = tween(durationMillis = 1500)
        )
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = String.format("%.1f", animatedValue.value),
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )

        Text(
            text = "IMC",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .width(80.dp)
                .height(280.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(
                modifier = Modifier
                    .width(60.dp)
                    .height(260.dp)
                    .align(Alignment.BottomCenter)
            ) {
                val barWidth = 40f
                val barHeight = size.height - 40f
                val topLeftX = (size.width - barWidth) / 2
                val topLeftY = 0f

                // Fondo del tubo
                drawRoundRect(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    topLeft = Offset(topLeftX, topLeftY),
                    size = Size(barWidth, barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f)
                )

                // Líneas de referencia
                val marcas = listOf(10f, 18.5f, 25f, 30f, 35f, 40f, 50f)
                marcas.forEach { marca ->
                    val y = topLeftY + barHeight - ((marca - 10f) / 40f) * barHeight
                    drawLine(
                        color = Color.Gray.copy(alpha = 0.5f),
                        start = Offset(topLeftX - 15f, y),
                        end = Offset(topLeftX + barWidth + 15f, y),
                        strokeWidth = 1f
                    )
                }

                // Líquido animado
                val fillHeight = ((animatedValue.value - 10f) / 40f) * barHeight
                val liquidTop = topLeftY + barHeight - fillHeight

                val liquidBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF81C784), // verde claro arriba
                        Color(0xFF4CAF50), // verde
                        Color(0xFFFFB74D), // naranja
                        Color(0xFFE57373), // rojo claro
                        Color(0xFFC62828)  // rojo oscuro
                    ),
                    startY = topLeftY,
                    endY = topLeftY + barHeight
                )

                drawRoundRect(
                    brush = liquidBrush,
                    topLeft = Offset(topLeftX, liquidTop),
                    size = Size(barWidth, fillHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f)
                )

                // Burbuja superior (efecto 3D)
                drawCircle(
                    color = Color.White.copy(alpha = 0.3f),
                    radius = 8f,
                    center = Offset(topLeftX + 10f, liquidTop + 15f)
                )
            }

            // Bola inferior del termómetro
            Canvas(modifier = Modifier.align(Alignment.BottomCenter)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color, color.copy(alpha = 0.7f)),
                        center = Offset(size.width / 2, size.height / 2)
                    ),
                    radius = 28f,
                    center = Offset(size.width / 2, size.height / 2)
                )
            }

        }

        Spacer(modifier = Modifier.height(8.dp))

        // Leyenda de colores
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            LeyendaItem("Bajo peso", Color(0xFF2196F3))
            LeyendaItem("Normal", Color(0xFF4CAF50))
            LeyendaItem("Sobrepeso", Color(0xFFFF9800))
            LeyendaItem("Obesidad", Color(0xFFF44336))
        }
    }
}

@Composable
private fun LeyendaItem(texto: String, color: Color) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Canvas(modifier = Modifier.width(12.dp).height(12.dp)) {
            drawCircle(color = color, radius = 6f)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = texto, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
