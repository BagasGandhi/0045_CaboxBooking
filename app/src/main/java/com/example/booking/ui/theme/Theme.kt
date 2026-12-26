package com.example.booking.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val CaboxColorScheme = lightColorScheme(
    primary = Coral,
    onPrimary = White,
    primaryContainer = BlushSoft,
    onPrimaryContainer = Ink,
    secondary = Ink,
    onSecondary = White,
    secondaryContainer = Blush,
    onSecondaryContainer = Ink,
    background = Cream,
    onBackground = Ink,
    surface = White,
    onSurface = Ink,
    surfaceVariant = BlushSoft,
    onSurfaceVariant = InkSoft,
    outline = Line,
    outlineVariant = Line,
    error = StatusRedFg,
    errorContainer = StatusRedBg,
    onError = White
)

private val CaboxShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// Tema tunggal bergaya minimalis hangat. Sengaja tanpa dynamic color agar identitas brand konsisten.
@Composable
fun CaboxBookingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CaboxColorScheme,
        typography = Typography,
        shapes = CaboxShapes,
        content = content
    )
}
