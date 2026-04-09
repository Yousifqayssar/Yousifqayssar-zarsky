package com.skyzar.zar.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DotGlobeHeroBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "globe")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(25000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Background Gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
        )

        // Animated "Glow" Orbs

        // The "Globe" Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.width.coerceAtMost(size.height) * 0.45f

            val baseColor = Color(0xFF2A3A55).copy(alpha = 0.6f)
            val accentColor = Color(0xFFC9A84C).copy(alpha = 0.25f)

            // Draw outer circle
            drawCircle(baseColor, radius, center, style = Stroke(width = 2f))

            // Draw horizontal ellipses (latitudes)
            for (i in -4..4) {
                val latitudeAngle = Math.toRadians(i * 20.0).toFloat()
                val r = radius * cos(latitudeAngle)
                val yOffset = radius * sin(latitudeAngle)
                drawOval(
                    color = baseColor,
                    topLeft = Offset(center.x - r, center.y + yOffset - (r * 0.05f)),
                    size = Size(r * 2, r * 0.1f),
                    style = Stroke(width = 1.5f)
                )
            }

            // Draw vertical curves (longitudes) with rotation
            rotate(rotation, center) {
                for (i in 0..8) {
                    val angle = Math.toRadians(i * 40.0).toFloat()
                    val rWidth = radius * cos(angle)
                    drawOval(
                        color = accentColor,
                        topLeft = Offset(center.x - rWidth, center.y - radius),
                        size = Size(rWidth * 2, radius * 2),
                        style = Stroke(width = 1.5f)
                    )
                }
            }

            // Draw rotating data points
            val dotCount = 12
            for (i in 0 until dotCount) {
                val phase = (rotation + i * (360 / dotCount)) % 360
                val angle = Math.toRadians(phase.toDouble()).toFloat()

                // Project points on a sphere-like path
                val x = center.x + radius * cos(angle) * 0.95f
                val y = center.y + radius * sin(angle * 0.5f) * 0.4f

                // Fade based on rotation (simulating back of sphere)
                val alpha = if (cos(angle) > 0) 0.8f else 0.2f

                drawCircle(
                    color = Color(0xFFC9A84C).copy(alpha = alpha),
                    radius = 6f,
                    center = Offset(x, y)
                )
            }
        }
    }
}
