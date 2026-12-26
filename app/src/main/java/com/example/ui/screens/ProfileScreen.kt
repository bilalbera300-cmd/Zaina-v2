package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AdminSecurityConfig
import com.example.model.ZeinaUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.LuxuryAvatar
import com.example.ui.components.VipBadge
import com.example.ui.theme.*

/**
 * Clean Luxury Profile Screen (promotional videos & rewarded ads are
 * exclusively placed in the Recharge Store screen as requested;
 * Admin Panel entry is strictly hidden unless signed in with AUTHORIZED_ADMIN_EMAIL).
 */
@Composable
fun ProfileScreen(
    uiState: ZeinaUiState,
    onOpenRecharge: () -> Unit,
    onOpenEffectsStore: () -> Unit,
    onOpenAgency: () -> Unit,
    onOpenNeonStrike: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSwitchEmail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val user = uiState.currentUser
    val equippedEntryName = uiState.storeItems.firstOrNull { it.id == user.equippedEntryId }?.name ?: "بدون دخولية"
    val equippedFrameName = uiState.storeItems.firstOrNull { it.id == user.equippedFrameId }?.name ?: "إطار افتراضي"

    var showEmailSwitchDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Luxury Identity Card
        item {
            GlassCard(borderColor = GlassBorderGold) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        LuxuryAvatar(
                            name = user.name,
                            colorHex = 0xFFFFD166,
                            size = 68.dp,
                            frameId = user.equippedFrameId,
                            isSpeaking = true
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                VipBadge(user.vipLevel)
                            }
                            Text(
                                text = "المعرّف: ${user.id} • ${user.email}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan
                            )
                            Text(
                                text = user.bio,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(
                            onClick = { showEmailSwitchDialog = true },
                            modifier = Modifier.testTag("profile_switch_account_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ManageAccounts,
                                contentDescription = "تبديل البريد الإلكتروني",
                                tint = RoyalGold
                            )
                        }
                    }

                    HorizontalDivider(color = GlassBorder)

                    // Wallet Summary Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatColumn(
                            value = "${user.coins} 🪙",
                            label = "رصيد العملات",
                            color = RoyalGold
                        )
                        ProfileStatColumn(
                            value = "${user.diamonds} 💎",
                            label = "الماسات المستلمة",
                            color = NeonCyan
                        )
                        ProfileStatColumn(
                            value = "${user.neonHighScore} ⚡",
                            label = "أعلى نقاط النيون",
                            color = NeonMagenta
                        )
                    }
                }
            }
        }

        // Active Cosmetics Summary
        item {
            GlassCard(borderColor = GlassBorder) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("التجهيزات المفعلة حالياً", style = MaterialTheme.typography.titleSmall, color = RoyalGold)
                        Text("• الدخولية 3D: $equippedEntryName", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text("• الإطار: $equippedFrameName", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NeonCyan.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "نشط",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                    }
                }
            }
        }

        // Clean Menu Tiles
        item {
            ProfileNavTile(
                icon = Icons.Outlined.AccountBalanceWallet,
                title = "المحفظة والشحن ($)",
                subtitle = "باقات الشحن بالدولار + قسم الفيديوهات والمكافآت اليومية",
                accent = RoyalGold,
                testTag = "profile_recharge_tile",
                onClick = onOpenRecharge
            )
        }
        item {
            ProfileNavTile(
                icon = Icons.Outlined.AutoAwesome,
                title = "متجر الدخوليات 3D والإطارات",
                subtitle = "الدخولية الأولى مجانية + إطارات وتأثيرات VIP",
                accent = NeonCyan,
                testTag = "profile_effects_tile",
                onClick = onOpenEffectsStore
            )
        }
        item {
            ProfileNavTile(
                icon = Icons.Outlined.BusinessCenter,
                title = "نظام الوكالات والمذيعين",
                subtitle = if (uiState.broadcasterStats.isJoined) {
                    "منضم إلى ${uiState.broadcasterStats.agencyName} • نسبة المذيع 50%"
                } else {
                    "انضم بكود الوكالة واحصل على نسبة 50% صافية"
                },
                accent = EmeraldLive,
                testTag = "profile_agency_tile",
                onClick = onOpenAgency
            )
        }
        item {
            ProfileNavTile(
                icon = Icons.Outlined.SportsEsports,
                title = "لعبة ضربة النيون السريعة",
                subtitle = "جولات 18 ثانية فائقة السرعة ومضاعفة العملات",
                accent = NeonMagenta,
                testTag = "profile_neon_tile",
                onClick = onOpenNeonStrike
            )
        }

        // STRICT SINGLE-EMAIL LOCKED ADMIN ENTRY: hidden completely for all other emails
        if (uiState.isAuthorizedAdmin) {
            item {
                ProfileNavTile(
                    icon = Icons.Outlined.AdminPanelSettings,
                    title = "لوحة الإدارة وتوليد العملات 🔒",
                    subtitle = "مقفلة بالبريد المصرح له فقط • تحكم شامل وسجل العمليات",
                    accent = RoyalGold,
                    testTag = "profile_admin_tile",
                    onClick = onOpenAdminPanel
                )
            }
        }
    }

    if (showEmailSwitchDialog) {
        var customEmail by remember { mutableStateOf(user.email) }
        AlertDialog(
            onDismissRequest = { showEmailSwitchDialog = false },
            containerColor = NightBgElevated,
            title = { Text("حساب البريد الإلكتروني النشط", color = RoyalGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "لاختبار قفل لوحة الإدارة ببريد واحد، بدّل البريد أو أدخل بريداً آخر:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = customEmail,
                        onValueChange = { customEmail = it },
                        singleLine = true,
                        label = { Text("البريد الإلكتروني") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(
                            onClick = { customEmail = AdminSecurityConfig.AUTHORIZED_ADMIN_EMAIL },
                            label = { Text("حساب المدير") }
                        )
                        AssistChip(
                            onClick = { customEmail = "guest@zeina.app" },
                            label = { Text("مستخدم عادي") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSwitchEmail(customEmail)
                        showEmailSwitchDialog = false
                    }
                ) {
                    Text("تأكيد")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmailSwitchDialog = false }) {
                    Text("إلغاء", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ProfileStatColumn(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun ProfileNavTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick),
        borderColor = accent.copy(alpha = 0.4f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
            ) {
                Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = accent)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = TextMuted
            )
        }
    }
}
