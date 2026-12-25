package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveVisualEffect
import com.example.ui.theme.NightBgDeep
import com.example.ui.theme.RoyalGold
import kotlinx.coroutines.delay

/**
 * Refined 3D Gift & Entry Effect Overlay with smooth 60fps perspective rotation,
 * subtle non-blinding ambient glow, and automatic timed dismissal.
 */
@Composable
fun VisualEffect3DOverlay(
    effect: ActiveVisualEffect?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(effect?.id) {
        if (effect != null) {
            delay(3200L)
            onDismiss()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "3d_effect")
    val spinY by infiniteTransition.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation_y"
    )
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    AnimatedVisibility(
        visible = effect != null,
        enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.82f, animationSpec = spring(dampingRatio = 0.7f)),
        exit = fadeOut(tween(260)) + scaleOut(targetScale = 0.9f),
        modifier = modifier
    ) {
        if (effect != null) {
            val accent = Color(effect.accentHex)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = NightBgDeep.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, accent.copy(alpha = 0.7f)),
                    shadowElevation = 12.dp
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        accent.copy(alpha = 0.16f),
                                        Color.Transparent,
                                        accent.copy(alpha = 0.12f)
                                    )
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .graphicsLayer {
                                    rotationY = spinY
                                    translationY = floatOffset
                                    cameraDistance = 12f * density
                                }
                                .background(
                                    Brush.radialGradient(
                                        listOf(accent.copy(alpha = 0.35f), Color.Transparent)
                                    ),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = effect.symbol, fontSize = 34.sp)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (effect.isEntryEffect) "✨ دخولية 3D فاخرة" else "🎁 هدية 3D مميزة",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalGold
                            )
                            Text(
                                text = effect.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = effect.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = accent.copy(alpha = 0.92f),
                                textAlign = TextAlign.Start
                            )
                        }
                    }
                }
            }
        }
    }
}
