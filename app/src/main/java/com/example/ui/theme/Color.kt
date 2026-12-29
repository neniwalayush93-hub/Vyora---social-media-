package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Vyora Obsidian + Neon Electric Violet / Magenta Palette
val VyoraObsidian = Color(0xFF090512)
val VyoraDeepPlum = Color(0xFF170B2D)
val VyoraTopGlow = Color(0xFF421873)
val VyoraSurface = Color(0xFF150E24)
val VyoraSurfaceElevated = Color(0xFF1F1633)
val VyoraSurfaceGlass = Color(0xCC1E1530)
val VyoraCardBorder = Color(0x33FFFFFF)
val VyoraHairline = Color(0x1FFFFFFF)

val VyoraPurple = Color(0xFF8B3DFF)
val VyoraViolet = Color(0xFFA259FF)
val VyoraMagenta = Color(0xFFE039D8)
val VyoraHotPink = Color(0xFFF52F8A)
val VyoraRose = Color(0xFFFF4D8D)
val VyoraSuccess = Color(0xFF39D98A)
val VyoraAmber = Color(0xFFFFB547)

val VyoraTextPrimary = Color(0xFFF8F5FF)
val VyoraTextSecondary = Color(0xFFC4B8DA)
val VyoraTextMuted = Color(0xFF8B7DA3)
val VyoraNavPillBg = Color(0xE6181228)

val VyoraAccentGradient = Brush.linearGradient(
    colors = listOf(VyoraPurple, VyoraMagenta, VyoraHotPink)
)

val VyoraHorizontalGradient = Brush.horizontalGradient(
    colors = listOf(VyoraPurple, VyoraMagenta)
)

val VyoraBannerGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF6A2BFF), Color(0xFFB832E8), Color(0xFFE039D8))
)

val VyoraStoryRingGradient = Brush.sweepGradient(
    colors = listOf(VyoraHotPink, VyoraMagenta, VyoraPurple, VyoraViolet, VyoraHotPink)
)

val VyoraMediaScrimBottom = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        Color(0x44090512),
        Color(0xCC090512),
        Color(0xEE090512)
    )
)

val VyoraMediaScrimTop = Brush.verticalGradient(
    colors = listOf(
        Color(0x99090512),
        Color.Transparent
    )
)
