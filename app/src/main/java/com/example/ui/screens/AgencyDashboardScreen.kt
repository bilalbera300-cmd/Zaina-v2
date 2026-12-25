package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ZeinaUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun AgencyDashboardScreen(
    uiState: ZeinaUiState,
    onJoinAgencyByCode: (String) -> Unit,
    onSimulateGiftEarnings: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var agencyCodeInput by remember { mutableStateOf("") }
    var agencySearchQuery by remember { mutableStateOf("") }
    val stats = uiState.broadcasterStats

    val filteredAgencies = remember(agencySearchQuery, uiState.agencies) {
        uiState.agencies.filter {
            agencySearchQuery.isBlank() ||
                it.name.contains(agencySearchQuery, ignoreCase = true) ||
                it.code.contains(agencySearchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("agency_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = TextPrimary)
                }
                Text("الوكالات ولوحة المذيع (50%)", style = MaterialTheme.typography.titleLarge, color = RoyalGold)
            }
        }

        if (!stats.isJoined) {
            // Agency Join Flow (Code Input + Searchable Directory)
            item {
                GlassCard(borderColor = RoyalGold.copy(alpha = 0.6f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "الانضمام إلى وكالة رسمية",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "أدخل كود الوكالة أو ابحث عن الوكالة المناسبة للحصول على نسبة مذيع 50% بشفافية كاملة من جميع الهدايا والماسات.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        OutlinedTextField(
                            value = agencyCodeInput,
                            onValueChange = { agencyCodeInput = it },
                            placeholder = { Text("مثال: ZN-101") },
                            label = { Text("كود الوكالة") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("agency_code_input")
                        )
                        Button(
                            onClick = { onJoinAgencyByCode(agencyCodeInput) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("agency_submit_join_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = Color.Black)
                        ) {
                            Text("إرسال طلب الانضمام", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = agencySearchQuery,
                    onValueChange = { agencySearchQuery = it },
                    placeholder = { Text("ابحث عن وكالة بالاسم أو الكود...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(filteredAgencies, key = { it.code }) { agency ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { agencyCodeInput = agency.code },
                    borderColor = GlassBorder
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(agency.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NeonCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = agency.code,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonCyan
                                )
                            }
                        }
                        Text(agency.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("القائد: ${agency.leaderName}", style = MaterialTheme.typography.labelSmall, color = RoyalGold)
                            Text("${agency.memberCount} مذيع • ${agency.monthlyBonusLabel}", style = MaterialTheme.typography.labelSmall, color = EmeraldLive)
                        }
                    }
                }
            }
        } else {
            // Broadcaster Analytics & 50% Transparent Share Dashboard
            item {
                GlassCard(borderColor = EmeraldLive.copy(alpha = 0.65f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = EmeraldLive)
                            Column {
                                Text(
                                    text = stats.agencyName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "كود الوكالة: ${stats.agencyCode} • حالة المذيع: معتمد",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldLive
                                )
                            }
                        }

                        HorizontalDivider(color = GlassBorder)

                        // Transparent 50% Breakdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            BroadcasterMetric("إجمالي الهدايا المستلمة", "${stats.totalGiftCoinsReceived} 🪙", RoyalGold)
                            BroadcasterMetric("نسبة المذيع الصافية", "${stats.sharePercent}%", NeonCyan)
                            BroadcasterMetric("أرباحك بالماسات", "${stats.totalDiamondsEarned} 💎", EmeraldLive)
                        }

                        // Monthly Target Progress
                        val targetProgress = (stats.totalDiamondsEarned.toFloat() / stats.monthlyTargetDiamonds.toFloat()).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("الهدف الشهري للمذيع", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                Text("${stats.totalDiamondsEarned} / ${stats.monthlyTargetDiamonds} 💎", style = MaterialTheme.typography.labelMedium, color = RoyalGold)
                            }
                            LinearProgressIndicator(
                                progress = { targetProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = EmeraldLive,
                                trackColor = Color.White.copy(alpha = 0.12f)
                            )
                        }

                        Button(
                            onClick = { onSimulateGiftEarnings(200) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("simulate_broadcaster_gift_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black)
                        ) {
                            Text("اختبار استلام هدية 200 عملة (+100 ماسة بنسبة 50%)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text("سجل أرباح المذيع (50%)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }

            items(stats.earningsLog, key = { it.id }) { rec ->
                GlassCard(borderColor = GlassBorder) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(rec.sourceTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("قيمة الهدية: ${rec.giftValueCoins} 🪙 • ${rec.dateLabel}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Text(
                            text = "+${rec.broadcasterDiamonds} 💎",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldLive,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BroadcasterMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
