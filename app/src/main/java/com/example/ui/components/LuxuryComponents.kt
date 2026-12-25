package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GlassBorder,
    backgroundColor: Color = GlassCardBg,
    cornerRadius: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 4.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun LuxuryAvatar(
    name: String,
    colorHex: Long,
    size: Dp = 48.dp,
    frameId: String = "frame_none",
    isSpeaking: Boolean = false
) {
    val frameBrush = when (frameId) {
        "frame_gold" -> Brush.sweepGradient(listOf(RoyalGold, RoyalGoldDeep, RoyalGold))
        "frame_neon" -> Brush.sweepGradient(listOf(NeonCyan, RoyalViolet, NeonCyan))
        "frame_royal" -> Brush.sweepGradient(listOf(NeonMagenta, RoyalGold, RoyalViolet, NeonMagenta))
        else -> null
    }
    val ringColor = when {
        isSpeaking -> EmeraldLive
        frameId == "frame_gold" -> RoyalGold
        frameId == "frame_neon" -> NeonCyan
        frameId == "frame_royal" -> NeonMagenta
        else -> Color.White.copy(alpha = 0.25f)
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (frameBrush != null) {
                    Modifier.border(2.5.dp, frameBrush, CircleShape)
                } else {
                    Modifier.border(if (isSpeaking) 2.5.dp else 1.dp, ringColor, CircleShape)
                }
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(colorHex).copy(alpha = 0.9f),
                        Color(colorHex).copy(alpha = 0.35f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        val initial = name.trim().firstOrNull()?.toString() ?: "ز"
        Text(
            text = initial,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.38f).sp
        )
    }
}

@Composable
fun CoinPill(
    coins: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color(0xCC22183E),
        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(text = "🪙", fontSize = 13.sp)
            Text(
                text = coins.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = RoyalGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VipBadge(level: Int) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = RoyalGold.copy(alpha = 0.16f),
        border = BorderStroke(0.8.dp, RoyalGold.copy(alpha = 0.55f))
    ) {
        Text(
            text = "VIP $level",
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = RoyalGold,
            fontWeight = FontWeight.Bold
        )
    }
}
