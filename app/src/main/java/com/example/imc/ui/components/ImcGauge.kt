package com.example.imc.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ImcGauge(
    imc: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    val animatedValue = remember { Animatable(0f) }

    LaunchedEffect(imc) {
        animatedValue.animateTo(
            targetValue = imc.toFloat().coerceIn(10f, 50f),
            animationSpec = tween(durationMillis = 1500)
        )
    }

    Box(
        modifier = modifier.size(220.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(220.dp)) {
            val strokeWidth = 24f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

            // Arco de fondo
            drawArc(
                color = Color.LightGray.copy(alpha = 0.3f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Arco de color degradado
            val brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFF2196F3), // Azul (bajo peso)
                    Color(0xFF4CAF50), // Verde (normal)
                    Color(0xFFFF9800), // Naranja (sobrepeso)
                    Color(0xFFF44336), // Rojo (obesidad)
                    Color(0xFFB71C1C), // Rojo oscuro (obesidad extrema)
                    Color(0xFF2196F3)
                ),
                center = Offset(size.width / 2, size.height / 2)
            )

            drawArc(
                brush = brush,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Aguja
            val angle = 135f + ((animatedValue.value - 10f) / 40f) * 270f
            val angleRad = Math.toRadians(angle.toDouble())
            val centerX = size.width / 2
            val centerY = size.height / 2
            val needleLength = (size.width / 2) - strokeWidth - 10

            val endX = centerX + (needleLength * cos(angleRad)).toFloat()
            val endY = centerY + (needleLength * sin(angleRad)).toFloat()

            // Círculo central
            drawCircle(
                color = color,
                radius = 18f,
                center = Offset(centerX, centerY)
            )

            // Línea de la aguja
            drawLine(
                color = Color.DarkGray,
                start = Offset(centerX, centerY),
                end = Offset(endX, endY),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
        }

        // Texto IMC
        Text(
            text = String.format("%.1f", animatedValue.value),
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}
