package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val ZeinaDarkColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = Color(0xFF1A1200),
    primaryContainer = Color(0xFF3A2A0E),
    onPrimaryContainer = RoyalGold,
    secondary = NeonCyan,
    onSecondary = Color(0xFF001A20),
    secondaryContainer = Color(0xFF112942),
    onSecondaryContainer = NeonCyan,
    tertiary = NeonMagenta,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF3B1230),
    onTertiaryContainer = Color(0xFFFFD9EC),
    background = NightBgDeep,
    onBackground = TextPrimary,
    surface = NightBgMid,
    onSurface = TextPrimary,
    surfaceVariant = NightBgElevated,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    error = CrimsonAlert,
    onError = Color.White
)

private val ZeinaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun ZeinaLiveTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = ZeinaDarkColorScheme,
            typography = ZeinaTypography,
            shapes = ZeinaShapes,
            content = content
        )
    }
}
