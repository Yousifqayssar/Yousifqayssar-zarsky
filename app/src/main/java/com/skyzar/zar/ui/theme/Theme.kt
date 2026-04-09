package com.skyzar.zar.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CorporateDarkScheme = darkColorScheme(
    primary                = Gold,
    onPrimary              = NavyDeep,
    primaryContainer       = GoldContainer,
    onPrimaryContainer     = GoldLight,

    secondary              = SteelBlue,
    onSecondary            = NavyDeep,
    secondaryContainer     = SteelContainer,
    onSecondaryContainer   = SteelLight,

    tertiary               = GoldLight,
    onTertiary             = NavyDeep,

    background             = NavyDeep,
    onBackground           = TextPrimary,

    surface                = NavySurface,
    onSurface              = TextPrimary,
    surfaceVariant         = NavySurfaceVar,
    onSurfaceVariant       = TextSecondary,

    outline                = NavyOutline,
    outlineVariant         = NavyOutlineVar,

    error                  = Color(0xFFFF6B6B),
    onError                = NavyDeep,
)

@Composable
fun ZarTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = CorporateDarkScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
