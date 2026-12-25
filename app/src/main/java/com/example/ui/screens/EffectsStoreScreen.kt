package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StoreItemType
import com.example.model.ZeinaUiState
import com.example.ui.components.CoinPill
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun EffectsStoreScreen(
    uiState: ZeinaUiState,
    onBuyOrEquip: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val entries = uiState.storeItems.filter { it.type == StoreItemType.ENTRY_3D }
    val frames = uiState.storeItems.filter { it.type == StoreItemType.AVATAR_FRAME }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("effects_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = TextPrimary)
                    }
                    Text("متجر الدخوليات 3D والإطارات", style = MaterialTheme.typography.titleLarge, color = RoyalGold)
                }
                CoinPill(coins = uiState.currentUser.coins)
            }
        }

        item {
            Text(
                text = "تأثيرات الدخولية ثلاثية الأبعاد (Entry Effects)",
                style = MaterialTheme.typography.titleMedium,
                color = NeonCyan
            )
        }

        items(entries, key = { it.id }) { item ->
            val accent = Color(item.accentHex)
            GlassCard(borderColor = if (item.isEquipped) accent else GlassBorder) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = item.symbol, fontSize = 32.sp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                            if (item.isFreeStarter) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = EmeraldLive.copy(alpha = 0.2f),
                                    border = BorderStroke(0.8.dp, EmeraldLive)
                                ) {
                                    Text(
                                        text = "مجاني",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldLive
                                    )
                                }
                            }
                        }
                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }

                    Button(
                        onClick = { onBuyOrEquip(item.id) },
                        modifier = Modifier.testTag("store_item_${item.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                item.isEquipped -> EmeraldLive.copy(alpha = 0.22f)
                                item.isOwned -> NeonCyan
                                else -> RoyalGold
                            },
                            contentColor = if (item.isEquipped) EmeraldLive else Color.Black
                        )
                    ) {
                        Text(
                            text = when {
                                item.isEquipped -> "مفعّل ✓"
                                item.isOwned -> "تفعيل"
                                else -> "${item.priceCoins} 🪙"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "إطارات الصورة الرمزية (Avatar Frames)",
                style = MaterialTheme.typography.titleMedium,
                color = RoyalGold
            )
        }

        items(frames, key = { it.id }) { item ->
            val accent = Color(item.accentHex)
            GlassCard(borderColor = if (item.isEquipped) accent else GlassBorder) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = item.symbol, fontSize = 30.sp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(item.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Button(
                        onClick = { onBuyOrEquip(item.id) },
                        modifier = Modifier.testTag("store_item_${item.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                item.isEquipped -> EmeraldLive.copy(alpha = 0.22f)
                                item.isOwned -> NeonCyan
                                else -> RoyalGold
                            },
                            contentColor = if (item.isEquipped) EmeraldLive else Color.Black
                        )
                    ) {
                        Text(
                            text = when {
                                item.isEquipped -> "مفعّل ✓"
                                item.isOwned -> "تفعيل"
                                else -> "${item.priceCoins} 🪙"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
