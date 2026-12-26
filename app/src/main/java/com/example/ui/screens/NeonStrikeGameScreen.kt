package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.NeonSynthAudioEngine
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import kotlin.math.hypot
import kotlin.random.Random

private data class NeonOrb(
    val id: Int,
    val xFraction: Float,
    val yFraction: Float,
    val vxFraction: Float,
    val vyFraction: Float,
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

    // High-speed 18-second intense arcade round
    val roundDurationSec = 18f

    var isMuted by remember { mutableStateOf(false) }
    var isRunning by remember { mutableStateOf(true) }
    var isGameOver by remember { mutableStateOf(false) }
    var timeRemaining by remember { mutableFloatStateOf(roundDurationSec) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var canvasWidth by remember { mutableFloatStateOf(1f) }
    var canvasHeight by remember { mutableFloatStateOf(1f) }

    val orbs = remember { mutableStateListOf<NeonOrb>() }
    val ripples = remember { mutableStateListOf<HitRipple>() }
    var orbIdCounter by remember { mutableIntStateOf(0) }
    var spawnAccumulator by remember { mutableFloatStateOf(0.30f) }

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
        timeRemaining = roundDurationSec
        spawnAccumulator = 0.30f
        isGameOver = false
        isRunning = true
    }

    // 60fps Delta-time game loop: 50% faster spawn (0.28s), fast moving orbs, rapid 18s round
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

            // Escalating spawn interval: 50%+ faster than original (0.28s -> 0.21s in final rush)
            val spawnInterval = if (timeRemaining <= 6f) 0.21f else 0.28f
            spawnAccumulator += dt
            if (spawnAccumulator >= spawnInterval && orbs.size < 9) {
                spawnAccumulator = 0f
                val roll = Random.nextFloat()
                val (color, pts, radius) = when {
                    roll > 0.80f -> Triple(RoyalGold, 60, 30f)
                    roll > 0.42f -> Triple(NeonMagenta, 35, 36f)
                    else -> Triple(NeonCyan, 20, 42f)
                }
                val speedScale = if (timeRemaining <= 6f) 0.46f else 0.34f
                val vx = (Random.nextFloat() * 2f - 1f) * speedScale
                val vy = (Random.nextFloat() * 2f - 1f) * speedScale
                val life = Random.nextFloat() * 0.55f + 0.95f
                orbs.add(
                    NeonOrb(
                        id = ++orbIdCounter,
                        xFraction = Random.nextFloat() * 0.74f + 0.13f,
                        yFraction = Random.nextFloat() * 0.68f + 0.16f,
                        vxFraction = if (kotlin.math.abs(vx) < 0.12f) 0.22f else vx,
                        vyFraction = if (kotlin.math.abs(vy) < 0.12f) -0.22f else vy,
                        radiusDp = radius,
                        color = color,
                        points = pts,
                        lifeRemainingSec = life,
                        maxLifeSec = life
                    )
                )
            }

            // Move & bounce orbs at high speed
            val orbIter = orbs.listIterator()
            while (orbIter.hasNext()) {
                val orb = orbIter.next()
                val nextLife = orb.lifeRemainingSec - dt
                if (nextLife <= 0f) {
                    orbIter.remove()
                    combo = 0
                } else {
                    var nx = orb.xFraction + orb.vxFraction * dt
                    var ny = orb.yFraction + orb.vyFraction * dt
                    var nvx = orb.vxFraction
                    var nvy = orb.vyFraction
                    if (nx < 0.10f || nx > 0.90f) {
                        nvx = -nvx
                        nx = nx.coerceIn(0.10f, 0.90f)
                    }
                    if (ny < 0.12f || ny > 0.88f) {
                        nvy = -nvy
                        ny = ny.coerceIn(0.12f, 0.88f)
                    }
                    orbIter.set(
                        orb.copy(
                            xFraction = nx,
                            yFraction = ny,
                            vxFraction = nvx,
                            vyFraction = nvy,
                            lifeRemainingSec = nextLife
                        )
                    )
                }
            }

            val rippleIter = ripples.listIterator()
            while (rippleIter.hasNext()) {
                val r = rippleIter.next()
                val nextProg = r.progress + dt * 4.2f
                if (nextProg >= 1f) rippleIter.remove()
                else rippleIter.set(r.copy(progress = nextProg))
            }
        }
    }

    val liveCoinsPreview = maxOf(if (score > 0) 10 else 0, score / 5)
    val currentMultiplier = (1 + combo / 2).coerceAtMost(6)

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
                    .padding(horizontal = 12.dp, vertical = 10.dp),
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

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GlassCardBg,
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "⚡ $score",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GlassCardBg,
                        border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "+$liveCoinsPreview 🪙",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldLive,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GlassCardBg,
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "⏱ ${timeRemaining.toInt()}ث",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (timeRemaining <= 6f) CrimsonAlert else RoyalGold,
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
                        imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (isMuted) "إلغاء كتم الموسيقى" else "كتم الموسيقى",
                        tint = if (isMuted) CrimsonAlert else EmeraldLive
                    )
                }
            }

            if (combo > 1 && !isGameOver) {
                Text(
                    text = "كومبو متسارع x$currentMultiplier ($combo ضربة) 🔥",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonMagenta,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            // Ultra Low-Latency Multi-Touch Input (Zero Slop, Two-Hand Friendly)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(isGameOver) {
                        if (isGameOver) return@pointerInput
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val densityPx = density
                                event.changes.forEach { change ->
                                    if (change.changedToDownIgnoreConsumed()) {
                                        val pos = change.position
                                        var hitAny = false
                                        for (idx in orbs.indices.reversed()) {
                                            val orb = orbs[idx]
                                            val cx = orb.xFraction * canvasWidth
                                            val cy = orb.yFraction * canvasHeight
                                            val hitRadius = (orb.radiusDp + 20f) * densityPx
                                            if (hypot(pos.x - cx, pos.y - cy) <= hitRadius) {
                                                hitAny = true
                                                orbs.removeAt(idx)
                                                combo += 1
                                                val mult = (1 + combo / 2).coerceAtMost(6)
                                                score += orb.points * mult
                                                ripples.add(HitRipple(cx, cy, orb.color, 0f))
                                                audioEngine.triggerHitChime()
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
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    canvasWidth = size.width
                    canvasHeight = size.height

                    // Subtle neon grid lines
                    val step = 56.dp.toPx()
                    var gx = step
                    while (gx < size.width) {
                        drawLine(
                            color = RoyalViolet.copy(alpha = 0.09f),
                            start = Offset(gx, 0f),
                            end = Offset(gx, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                        gx += step
                    }
                    var gy = step
                    while (gy < size.height) {
                        drawLine(
                            color = NeonCyan.copy(alpha = 0.07f),
                            start = Offset(0f, gy),
                            end = Offset(size.width, gy),
                            strokeWidth = 1.dp.toPx()
                        )
                        gy += step
                    }

                    // High-speed shockwave ripples
                    ripples.forEach { ripple ->
                        val rRadius = (22.dp.toPx() + ripple.progress * 78.dp.toPx())
                        drawCircle(
                            color = ripple.color.copy(alpha = (1f - ripple.progress).coerceIn(0f, 1f)),
                            radius = rRadius,
                            center = Offset(ripple.x, ripple.y),
                            style = Stroke(width = 3.5.dp.toPx())
                        )
                    }

                    // Moving neon target orbs
                    orbs.forEach { orb ->
                        val cx = orb.xFraction * size.width
                        val cy = orb.yFraction * size.height
                        val lifeRatio = (orb.lifeRemainingSec / orb.maxLifeSec).coerceIn(0.25f, 1f)
                        val rad = orb.radiusDp.dp.toPx() * (0.78f + 0.22f * lifeRatio)

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(orb.color.copy(alpha = 0.50f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = rad * 1.65f
                            ),
                            radius = rad * 1.65f,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = orb.color,
                            radius = rad,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.88f),
                            radius = rad * 0.36f,
                            center = Offset(cx, cy)
                        )
                    }
                }

                if (isGameOver) {
                    val finalCoins = maxOf(10, score / 5)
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
                            Text("⚡ انتهت الجولة السريعة!", style = MaterialTheme.typography.headlineMedium, color = RoyalGold)
                            Text("النتيجة النهائية: $score", style = MaterialTheme.typography.titleLarge, color = NeonCyan)
                            Text(
                                "أعلى رقم قياسي: ${maxOf(highScore, score)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Text(
                                "تمت إضافة +$finalCoins عملة إلى محفظتك 🪙",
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
                                    Text("جولة جديدة", fontWeight = FontWeight.Bold)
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
