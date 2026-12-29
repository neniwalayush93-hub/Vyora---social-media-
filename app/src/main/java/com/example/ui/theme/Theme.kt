package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VyoraDarkColorScheme = darkColorScheme(
    primary = VyoraMagenta,
    onPrimary = Color.White,
    primaryContainer = VyoraPurple,
    onPrimaryContainer = Color.White,
    secondary = VyoraViolet,
    onSecondary = Color.White,
    secondaryContainer = VyoraSurfaceElevated,
    onSecondaryContainer = VyoraTextPrimary,
    tertiary = VyoraHotPink,
    onTertiary = Color.White,
    background = VyoraObsidian,
    onBackground = VyoraTextPrimary,
    surface = VyoraSurface,
    onSurface = VyoraTextPrimary,
    surfaceVariant = VyoraSurfaceElevated,
    onSurfaceVariant = VyoraTextSecondary,
    outline = VyoraCardBorder,
    outlineVariant = VyoraHairline,
    error = Color(0xFFFF5E7E),
    onError = Color.White
)

val VyoraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun VyoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VyoraDarkColorScheme,
        typography = VyoraTypography,
        shapes = VyoraShapes,
        content = content
    )
}
