package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.NeonSynthAudioEngine
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.random.Random

private data class NeonOrb(
    val id: Int,
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val color: Color,
    val points: Int,
    val lifeRemainingSec: Float,
    val maxLifeSec: Float
)

private data class HitRipple(
    val x: Float,
    val y: Float,
    val color: Color,
    val progress: Float
)

@Composable
fun NeonStrikeGameScreen(
    highScore: Int,
    onMatchFinished: (Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onExit() }

    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val audioEngine = remember { NeonSynthAudioEngine() }

    var isMuted by remember { mutableStateOf(false) }
    var isRunning by remember { mutableStateOf(true) }
    var isGameOver by remember { mutableStateOf(false) }
    var timeRemaining by remember { mutableFloatStateOf(30f) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var canvasWidth by remember { mutableFloatStateOf(1f) }
    var canvasHeight by remember { mutableFloatStateOf(1f) }

    val orbs = remember { mutableStateListOf<NeonOrb>() }
    val ripples = remember { mutableStateListOf<HitRipple>() }
    var orbIdCounter by remember { mutableIntStateOf(0) }
    var spawnAccumulator by remember { mutableFloatStateOf(0.8f) }

    LaunchedEffect(Unit) {
        audioEngine.startAmbientLoop(scope)
    }

    LaunchedEffect(isMuted) {
        audioEngine.setMuted(isMuted)
    }

    DisposableEffect(Unit) {
        onDispose {
            audioEngine.stop()
        }
    }

    fun resetGame() {
        orbs.clear()
        ripples.clear()
        score = 0
        combo = 0
        timeRemaining = 30f
        spawnAccumulator = 0.8f
        isGameOver = false
        isRunning = true
    }

    // 60fps Delta-time game loop using withFrameNanos for ultra-responsive animation
    LaunchedEffect(isRunning, isGameOver) {
        if (!isRunning || isGameOver) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (isRunning && !isGameOver) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastNanos = now

            timeRemaining = (timeRemaining - dt).coerceAtLeast(0f)
            if (timeRemaining <= 0f) {
                isGameOver = true
                isRunning = false
                onMatchFinished(score)
                break
            }

            // Spawn neon targets
            spawnAccumulator += dt
            if (spawnAccumulator >= 0.62f && orbs.size < 6) {
                spawnAccumulator = 0f
                val roll = Random.nextFloat()
                val (color, pts, radius) = when {
                    roll > 0.82f -> Triple(RoyalGold, 30, 32f)
                    roll > 0.45f -> Triple(NeonMagenta, 20, 38f)
                    else -> Triple(NeonCyan, 10, 44f)
                }
                val life = Random.nextFloat() * 0.9f + 1.4f
                orbs.add(
                    NeonOrb(
                        id = ++orbIdCounter,
                        xFraction = Random.nextFloat() * 0.74f + 0.13f,
                        yFraction = Random.nextFloat() * 0.68f + 0.16f,
                        radiusDp = radius,
                        color = color,
                        points = pts,
                        lifeRemainingSec = life,
                        maxLifeSec = life
                    )
                )
            }

            // Update existing orbs & ripples
            val orbIter = orbs.listIterator()
            while (orbIter.hasNext()) {
                val orb = orbIter.next()
                val nextLife = orb.lifeRemainingSec - dt
                if (nextLife <= 0f) {
                    orbIter.remove()
                    combo = 0
                } else {
                    orbIter.set(orb.copy(lifeRemainingSec = nextLife))
                }
            }

            val rippleIter = ripples.listIterator()
            while (rippleIter.hasNext()) {
                val r = rippleIter.next()
                val nextProg = r.progress + dt * 2.6f
                if (nextProg >= 1f) rippleIter.remove()
                else rippleIter.set(r.copy(progress = nextProg))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF04020B), Color(0xFF0E0626), Color(0xFF05091E))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top HUD Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier
                        .testTag("neon_exit_btn")
                        .background(GlassCardBg, CircleShape)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "إغلاق اللعبة", tint = TextPrimary)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GlassCardBg,
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "⚡ النتيجة: $score",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GlassCardBg,
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "⏱ ${timeRemaining.toInt()}ث",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (timeRemaining <= 7f) CrimsonAlert else RoyalGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = { isMuted = !isMuted },
                    modifier = Modifier
                        .testTag("neon_mute_btn")
                        .background(GlassCardBg, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                        contentDescription = if (isMuted) "إلغاء كتم الموسيقى" else "كتم الموسيقى",
                        tint = if (isMuted) CrimsonAlert else EmeraldLive
                    )
                }
            }

            if (combo > 1 && !isGameOver) {
                Text(
                    text = "كومبو متتالي x$combo 🔥",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonMagenta,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            // Low-Latency Game Canvas (Initial pass Press detection = Zero Tap Slop)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(isGameOver) {
                        if (isGameOver) return@pointerInput
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                if (event.type == PointerEventType.Press) {
                                    val pos = event.changes.firstOrNull()?.position ?: continue
                                    val densityPx = density
                                    var hitAny = false
                                    for (idx in orbs.indices.reversed()) {
                                        val orb = orbs[idx]
                                        val cx = orb.xFraction * canvasWidth
                                        val cy = orb.yFraction * canvasHeight
                                        val hitRadius = (orb.radiusDp + 16f) * densityPx
                                        if (hypot(pos.x - cx, pos.y - cy) <= hitRadius) {
                                            hitAny = true
                                            orbs.removeAt(idx)
                                            combo += 1
                                            val multiplier = (1 + combo / 4).coerceAtMost(4)
                                            score += orb.points * multiplier
                                            ripples.add(HitRipple(cx, cy, orb.color, 0f))
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            break
                                        }
                                    }
                                    if (!hitAny) {
                                        combo = 0
                                    }
                                }
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    canvasWidth = size.width
                    canvasHeight = size.height

                    // Subtle neon grid lines
                    val step = 64.dp.toPx()
                    var gx = step
                    while (gx < size.width) {
                        drawLine(
                            color = RoyalViolet.copy(alpha = 0.08f),
                            start = Offset(gx, 0f),
                            end = Offset(gx, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                        gx += step
                    }
                    var gy = step
                    while (gy < size.height) {
                        drawLine(
                            color = NeonCyan.copy(alpha = 0.06f),
                            start = Offset(0f, gy),
                            end = Offset(size.width, gy),
                            strokeWidth = 1.dp.toPx()
                        )
                        gy += step
                    }

                    // Hit shockwave ripples
                    ripples.forEach { ripple ->
                        val rRadius = (24.dp.toPx() + ripple.progress * 70.dp.toPx())
                        drawCircle(
                            color = ripple.color.copy(alpha = (1f - ripple.progress).coerceIn(0f, 1f)),
                            radius = rRadius,
                            center = Offset(ripple.x, ripple.y),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }

                    // Neon target orbs
                    orbs.forEach { orb ->
                        val cx = orb.xFraction * size.width
                        val cy = orb.yFraction * size.height
                        val lifeRatio = (orb.lifeRemainingSec / orb.maxLifeSec).coerceIn(0.2f, 1f)
                        val rad = orb.radiusDp.dp.toPx() * (0.75f + 0.25f * lifeRatio)

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(orb.color.copy(alpha = 0.45f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = rad * 1.6f
                            ),
                            radius = rad * 1.6f,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = orb.color,
                            radius = rad,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = rad * 0.35f,
                            center = Offset(cx, cy)
                        )
                    }
                }

                if (isGameOver) {
                    GlassCard(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(horizontal = 28.dp),
                        borderColor = RoyalGold
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("⚡ انتهى التحدي!", style = MaterialTheme.typography.headlineMedium, color = RoyalGold)
                            Text("النتيجة النهائية: $score", style = MaterialTheme.typography.titleLarge, color = NeonCyan)
                            Text(
                                "أعلى رقم قياسي: ${maxOf(highScore, score)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Text(
                                "تمت إضافة +${maxOf(5, score / 8)} عملة إلى محفظتك 🪙",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldLive
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { resetGame() },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black)
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("العب مجدداً", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onExit,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("خروج", color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
