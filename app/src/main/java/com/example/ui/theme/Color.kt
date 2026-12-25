package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Deep Luxury Midnight & Royal Purple Palette
val NightBgDeep = Color(0xFF070512)
val NightBgMid = Color(0xFF100A24)
val NightBgElevated = Color(0xFF181036)
val GlassCardBg = Color(0xAA1C133D)
val GlassCardStrong = Color(0xCC23184A)
val GlassBorder = Color(0x38FFFFFF)
val GlassBorderGold = Color(0x66FFD166)

// Luxury Accents
val RoyalGold = Color(0xFFFFD166)
val RoyalGoldDeep = Color(0xFFE09F3E)
val NeonCyan = Color(0xFF00F0FF)
val NeonMagenta = Color(0xFFFF2E93)
val RoyalViolet = Color(0xFF8B5CF6)
val EmeraldLive = Color(0xFF10E89D)
val CrimsonAlert = Color(0xFFFF4D6D)

val TextPrimary = Color(0xFFF8F7FF)
val TextSecondary = Color(0xFFB8B2D8)
val TextMuted = Color(0xFF7F78A3)

val ZeinaBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        NightBgDeep,
        NightBgMid,
        Color(0xFF0B0D26),
        NightBgDeep
    )
)

val ZeinaGoldBrush = Brush.horizontalGradient(
    colors = listOf(RoyalGold, RoyalGoldDeep)
)

val ZeinaNeonBrush = Brush.horizontalGradient(
    colors = listOf(NeonMagenta, RoyalViolet, NeonCyan)
)
