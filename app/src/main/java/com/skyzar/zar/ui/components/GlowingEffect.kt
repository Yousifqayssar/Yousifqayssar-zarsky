package com.skyzar.zar.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlowingEffect(
    modifier: Modifier = Modifier,
    spread: Int = 20,
    glow: Boolean = false,
    disabled: Boolean = true,
    movementDuration: Int = 2000,
    borderWidth: Dp = 1.dp,
    blur: Dp = 0.dp
) {
    if (disabled) return

    val infiniteTransition = rememberInfiniteTransition(label = "glowing_effect")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(movementDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(if (blur > 0.dp) Modifier.blur(blur) else Modifier)
            .drawWithContent {
                if (glow) {
                    val strokeWidthPx = borderWidth.toPx()
                    val path = Path().apply {
                        addRoundRect(
                            androidx.compose.ui.geometry.RoundRect(
                                rect = Rect(Offset.Zero, size),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx())
                            )
                        )
                    }

                    val gradient = Brush.sweepGradient(
                        colors = listOf(
                            Color(0xFFC9A84C),
                            Color(0xFFF5D98A),
                            Color(0xFFB8860B),
                            Color(0xFF4A8FA4),
                            Color(0xFFC9A84C)
                        ),
                        center = center
                    )

                    rotate(angle) {
                        drawPath(
                            path = path,
                            brush = gradient,
                            style = Stroke(
                                width = strokeWidthPx
                            )
                        )
                    }
                }
                drawContent()
            }
    )
}
