package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RechargePackage
import com.example.model.ZeinaUiState
import com.example.ui.components.CoinPill
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun RechargeStoreScreen(
    uiState: ZeinaUiState,
    onPurchasePackage: (RechargePackage) -> Unit,
    onWatchDailyAdComplete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var isWatchingAdModal by remember { mutableStateOf(false) }
    var adCountdownSec by remember { mutableIntStateOf(3) }

    val watchedCount = uiState.currentUser.dailyAdsWatched
    val earnedToday = (1..watchedCount).sum() // 1+2+3+4+5 = 15 max

    LaunchedEffect(isWatchingAdModal) {
        if (isWatchingAdModal) {
            adCountdownSec = 3
            while (adCountdownSec > 0) {
                delay(1000L)
                adCountdownSec -= 1
            }
            isWatchingAdModal = false
            onWatchDailyAdComplete()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Navigation Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("recharge_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = TextPrimary)
                    }
                    Text("متجر الشحن والمكافآت", style = MaterialTheme.typography.titleLarge, color = RoyalGold)
                }
                CoinPill(coins = uiState.currentUser.coins)
            }
        }

        // Progressive Daily Promotional Video Ads Section (Moved here from Profile)
        item {
            GlassCard(
                borderColor = NeonCyan.copy(alpha = 0.65f),
                cornerRadius = 22.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🎬 الفيديوهات الترويجية والمكافآت اليومية",
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "شاهد 5 فيديوهات يومياً واحصل على 15 عملة تصاعدياً",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = RoyalGold.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "$earnedToday / 15 🪙",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Daily Progress Bar
                    LinearProgressIndicator(
                        progress = { (watchedCount / 5f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = NeonCyan,
                        trackColor = Color.White.copy(alpha = 0.12f)
                    )

                    // 5 Progressive Step Badges (1, 2, 3, 4, 5 coins)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (step in 1..5) {
                            val completed = step <= watchedCount
                            val isNext = step == watchedCount + 1
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    completed -> EmeraldLive.copy(alpha = 0.2f)
                                    isNext -> RoyalGold.copy(alpha = 0.22f)
                                    else -> GlassCardBg
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        completed -> EmeraldLive
                                        isNext -> RoyalGold
                                        else -> GlassBorder
                                    }
                                ),
                                modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (completed) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = EmeraldLive,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Text("+$step", style = MaterialTheme.typography.labelLarge, color = if (isNext) RoyalGold else TextPrimary)
                                    }
                                    Text(
                                        text = "فيديو $step",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { isWatchingAdModal = true },
                        enabled = watchedCount < 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("watch_progressive_ad_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(Icons.Filled.PlayCircleFilled, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (watchedCount < 5) {
                                "شاهد الفيديو #${watchedCount + 1} واحصل على +${watchedCount + 1} عملة"
                            } else {
                                "اكتملت مكافآت اليوم (15/15 عملة) ✅"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // USD Recharge Packages
        item {
            Column {
                Text(
                    text = "باقات شحن العملات بالدولار ($)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "عمولة مخفضة ومزايا إضافية مضاعفة للباقات الكبيرة",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        items(uiState.rechargePackages, key = { it.id }) { pkg ->
            GlassCard(
                borderColor = if (pkg.isBestValue) RoyalGold else GlassBorder
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "🪙 ${pkg.coins} + ${pkg.bonusCoins} هدية",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalGold,
                                fontWeight = FontWeight.Bold
                            )
                            if (pkg.isBestValue) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = NeonMagenta
                                ) {
                                    Text(
                                        text = "الأكثر طلباً",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${pkg.title} • ${pkg.feeDiscountLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldLive
                        )
                    }

                    Button(
                        onClick = { onPurchasePackage(pkg) },
                        modifier = Modifier.testTag("buy_pkg_${pkg.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGold,
                            contentColor = Color(0xFF1A1200)
                        )
                    ) {
                        Text(
                            text = "$${pkg.priceUsd}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }

    if (isWatchingAdModal) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = NightBgElevated,
            title = { Text("🎬 جاري عرض الفيديو الترويجي", color = NeonCyan) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(NeonCyan.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$adCountdownSec", style = MaterialTheme.typography.headlineLarge, color = NeonCyan)
                    }
                    Text(
                        "ستحصل على +${watchedCount + 1} عملة فور انتهاء العرض...",
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {}
        )
    }
}
