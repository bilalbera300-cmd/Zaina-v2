package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ZeinaUiState
import com.example.ui.components.CoinPill
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun GamesHubScreen(
    uiState: ZeinaUiState,
    onLaunchNeonStrike: () -> Unit,
    onRollDice: () -> Int,
    onSpinWheel: () -> Int,
    modifier: Modifier = Modifier
) {
    var lastDiceRoll by remember { mutableStateOf<Int?>(null) }
    var lastWheelPrize by remember { mutableStateOf<Int?>(null) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_room_neon_arena)
    } else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "مركز ألعاب زينة",
                        style = MaterialTheme.typography.headlineMedium,
                        color = RoyalGold
                    )
                    Text(
                        text = "العب واربح عملات فورية لحسابك",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                CoinPill(coins = uiState.currentUser.coins)
            }
        }

        // Featured Full-Screen Game: Neon Strike
        item {
            GlassCard(
                borderColor = NeonCyan.copy(alpha = 0.6f),
                cornerRadius = 22.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                ) {
                    AsyncImage(
                        model = R.drawable.img_room_neon_arena,
                        contentDescription = "ضربة النيون",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, NightBgDeep.copy(alpha = 0.94f))
                                )
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NeonCyan.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, NeonCyan)
                            ) {
                                Text(
                                    text = "⚡ وتيرة فائقة + أهداف متحركة + x6 كومبو",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                            }
                            Text(
                                text = "ضربة النيون السريعة (Neon Strike)",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "أعلى رقم قياسي: ${uiState.currentUser.neonHighScore} نقطة • جولات 18ث",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalGold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "تحويل النقاط مباشرة إلى عملات",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onLaunchNeonStrike,
                        modifier = Modifier.testTag("launch_neon_strike_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("العب الآن", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Quick Room Mini-Games (Dice & Lucky Wheel)
        item {
            Text(
                text = "ألعاب الغرف السريعة",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(
                    modifier = Modifier.weight(1f),
                    borderColor = RoyalViolet.copy(alpha = 0.6f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("🎲", fontSize = 36.sp)
                        Text("نرد الحظ", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            text = lastDiceRoll?.let { "آخر رمية: $it" } ?: "ارمِ النرد واربح فوراً",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonCyan
                        )
                        Button(
                            onClick = { lastDiceRoll = onRollDice() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_dice_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalViolet)
                        ) {
                            Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ارمِ النرد")
                        }
                    }
                }

                GlassCard(
                    modifier = Modifier.weight(1f),
                    borderColor = NeonMagenta.copy(alpha = 0.6f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("🎡", fontSize = 36.sp)
                        Text("عجلة الحظ", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            text = lastWheelPrize?.let { "ربحت: +$it 🪙" } ?: "جوائز حتى 80 عملة",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalGold
                        )
                        Button(
                            onClick = { lastWheelPrize = onSpinWheel() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_wheel_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta)
                        ) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("أدر العجلة")
                        }
                    }
                }
            }
        }
    }
}
