package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

private enum class AdminSection(val labelAr: String) {
    COIN_GEN("توليد العملات"),
    USERS_AGENCIES("المستخدمون والوكالات"),
    REPORTS("البلاغات"),
    AUDIT_SYSTEM("السجلات والأمان")
}

@Composable
fun AdminPanelScreen(
    uiState: ZeinaUiState,
    onGenerateOrDeductCoins: (targetQuery: String, amount: Int, isDeduct: Boolean, note: String) -> Unit,
    onToggleUserStatus: (userId: String, status: AccountStatus) -> Unit,
    onResolveReport: (reportId: String, note: String) -> Unit,
    onReviewAgency: (requestId: String, approved: Boolean) -> Unit,
    onUpdateWelcomeBonus: (Int) -> Unit,
    onToggleMaintenance: () -> Unit,
    onTriggerBackup: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    // Programmatic UI guard: block rendering if current user email does not strictly match AUTHORIZED_ADMIN_EMAIL
    if (!uiState.isAuthorizedAdmin) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier.padding(24.dp),
                borderColor = CrimsonAlert
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(44.dp))
                    Text("تم رفض الوصول", style = MaterialTheme.typography.titleLarge, color = CrimsonAlert)
                    Text(
                        "لوحة الإدارة مقفلة لحساب البريد الإلكتروني المصرح له فقط.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Button(onClick = onBack) { Text("رجوع") }
                }
            }
        }
        return
    }

    var selectedSection by remember { mutableStateOf(AdminSection.COIN_GEN) }

    // Coin Generator form state
    var targetInput by remember { mutableStateOf("me_7710") }
    var coinAmountInput by remember { mutableStateOf("500") }
    var txNoteInput by remember { mutableStateOf("") }
    var welcomeBonusInput by remember { mutableStateOf(uiState.systemSettings.welcomeBonusCoins.toString()) }

    Column(modifier = modifier.fillMaxSize()) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = TextPrimary)
                }
                Column {
                    Text("لوحة الإدارة العليا", style = MaterialTheme.typography.titleLarge, color = RoyalGold)
                    Text(
                        text = "مدير مصرح: ${uiState.currentUser.email}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldLive
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldLive.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, EmeraldLive)
            ) {
                Text(
                    text = "قفل فردي 🔒",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldLive
                )
            }
        }

        // Sub-section Switcher
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AdminSection.entries) { sec ->
                val selected = sec == selectedSection
                FilterChip(
                    selected = selected,
                    onClick = { selectedSection = sec },
                    label = { Text(sec.labelAr) },
                    modifier = Modifier.testTag("admin_tab_${sec.name}")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedSection) {
                AdminSection.COIN_GEN -> {
                    item {
                        GlassCard(borderColor = RoyalGold.copy(alpha = 0.7f)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "🪙 توليد وإدارة العملات الفورية",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RoyalGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "أدخل معرّف المستخدم (ID) أو البريد الإلكتروني لتوليد وإضافة أو خصم العملات ومزامنة الرصيد فوراً.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )

                                // Quick target selector pills
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(uiState.managedUsers, key = { it.id }) { u ->
                                        AssistChip(
                                            onClick = { targetInput = u.id },
                                            label = { Text("${u.name} (${u.id})") }
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = targetInput,
                                    onValueChange = { targetInput = it },
                                    label = { Text("معرّف المستخدم (ID) أو البريد الإلكتروني") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_target_input")
                                )

                                OutlinedTextField(
                                    value = coinAmountInput,
                                    onValueChange = { coinAmountInput = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("كمية العملات") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_coin_amount_input")
                                )

                                OutlinedTextField(
                                    value = txNoteInput,
                                    onValueChange = { txNoteInput = it },
                                    label = { Text("سبب العملية / ملاحظة إدارية (اختياري)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val qty = coinAmountInput.toIntOrNull() ?: 0
                                            onGenerateOrDeductCoins(targetInput, qty, false, txNoteInput)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_generate_coins_btn"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldLive,
                                            contentColor = Color.Black
                                        )
                                    ) {
                                        Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("توليد وإضافة", fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            val qty = coinAmountInput.toIntOrNull() ?: 0
                                            onGenerateOrDeductCoins(targetInput, qty, true, txNoteInput)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_deduct_coins_btn"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CrimsonAlert,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Icon(Icons.Filled.RemoveCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("خصم رصيد", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Welcome Registration Bonus Control
                    item {
                        GlassCard(borderColor = NeonCyan.copy(alpha = 0.5f)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("🎁 الرصيد الترحيبي عند التسجيل الجديد", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = welcomeBonusInput,
                                        onValueChange = { welcomeBonusInput = it.filter { ch -> ch.isDigit() } },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = {
                                            val v = welcomeBonusInput.toIntOrNull() ?: 0
                                            onUpdateWelcomeBonus(v)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black)
                                    ) {
                                        Text("حفظ", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                AdminSection.USERS_AGENCIES -> {
                    item {
                        Text("إدارة حسابات المستخدمين (${uiState.managedUsers.size})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    items(uiState.managedUsers, key = { it.id }) { user ->
                        GlassCard(borderColor = when (user.status) {
                            AccountStatus.ACTIVE -> GlassBorder
                            AccountStatus.FROZEN -> NeonCyan.copy(alpha = 0.6f)
                            AccountStatus.BANNED -> CrimsonAlert.copy(alpha = 0.7f)
                        }) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${user.name} (${user.id})", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = when (user.status) {
                                            AccountStatus.ACTIVE -> EmeraldLive.copy(alpha = 0.18f)
                                            AccountStatus.FROZEN -> NeonCyan.copy(alpha = 0.18f)
                                            AccountStatus.BANNED -> CrimsonAlert.copy(alpha = 0.22f)
                                        }
                                    ) {
                                        Text(
                                            text = user.status.labelAr,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when (user.status) {
                                                AccountStatus.ACTIVE -> EmeraldLive
                                                AccountStatus.FROZEN -> NeonCyan
                                                AccountStatus.BANNED -> CrimsonAlert
                                            }
                                        )
                                    }
                                }

                                Text("🪙 ${user.coins} عملة  •  💎 ${user.diamonds} ماسة  •  VIP ${user.vipLevel}", style = MaterialTheme.typography.labelMedium, color = RoyalGold)

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val next = if (user.status == AccountStatus.FROZEN) AccountStatus.ACTIVE else AccountStatus.FROZEN
                                            onToggleUserStatus(user.id, next)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (user.status == AccountStatus.FROZEN) "فك التجميد" else "تجميد")
                                    }
                                    Button(
                                        onClick = {
                                            val next = if (user.status == AccountStatus.BANNED) AccountStatus.ACTIVE else AccountStatus.BANNED
                                            onToggleUserStatus(user.id, next)
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (user.status == AccountStatus.BANNED) EmeraldLive else CrimsonAlert,
                                            contentColor = if (user.status == AccountStatus.BANNED) Color.Black else Color.White
                                        )
                                    ) {
                                        Text(if (user.status == AccountStatus.BANNED) "فك الحظر" else "حظر نهائي")
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        Text("طلبات اعتماد الوكالات (${uiState.pendingAgencyRequests.size})", style = MaterialTheme.typography.titleMedium, color = RoyalGold)
                    }
                    items(uiState.pendingAgencyRequests, key = { it.id }) { req ->
                        GlassCard(borderColor = RoyalGold.copy(alpha = 0.45f)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${req.agencyName} (${req.agencyCode})", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    Text(req.statusLabel, style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                                }
                                Text("مقدم الطلب: ${req.applicantName} • ${req.submittedAt}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                if (req.statusLabel == "قيد المراجعة") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onReviewAgency(req.id, true) },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = Color.Black)
                                        ) {
                                            Text("موافقة واعتماد", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { onReviewAgency(req.id, false) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("رفض", color = CrimsonAlert)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AdminSection.REPORTS -> {
                    item {
                        Text("مراجعة البلاغات والأمان (${uiState.reportsQueue.size})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    items(uiState.reportsQueue, key = { it.id }) { rep ->
                        GlassCard(borderColor = if (rep.isResolved) GlassBorder else CrimsonAlert.copy(alpha = 0.65f)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(rep.targetTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (rep.isResolved) "تمت المعالجة ✅" else "مفتوح ⚠",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (rep.isResolved) EmeraldLive else CrimsonAlert
                                    )
                                }
                                Text("المبلّغ: ${rep.reporterName} • ${rep.timestampLabel}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("السبب: ${rep.reason}", style = MaterialTheme.typography.bodySmall, color = RoyalGold)
                                if (!rep.isResolved) {
                                    Button(
                                        onClick = { onResolveReport(rep.id, "تمت المراجعة واتخاذ اللازم") },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black)
                                    ) {
                                        Text("اعتماد وإغلاق البلاغ", fontWeight = FontWeight.Bold)
                                    }
                                } else if (rep.resolutionNote.isNotEmpty()) {
                                    Text("ملاحظة الحل: ${rep.resolutionNote}", style = MaterialTheme.typography.labelSmall, color = EmeraldLive)
                                }
                            }
                        }
                    }
                }

                AdminSection.AUDIT_SYSTEM -> {
                    item {
                        GlassCard(borderColor = NeonCyan.copy(alpha = 0.5f)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("⚙ إعدادات النظام والنسخ الاحتياطي", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("وضع الصيانة الآمن", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Switch(
                                        checked = uiState.systemSettings.maintenanceMode,
                                        onCheckedChange = { onToggleMaintenance() }
                                    )
                                }
                                Text(
                                    text = uiState.systemSettings.lastBackupLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Button(
                                    onClick = onTriggerBackup,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = Color.Black)
                                ) {
                                    Icon(Icons.Filled.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("إنشاء نسخة احتياطية فورية للبيانات", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        Text("سجل العمليات المالية والأمان (${uiState.auditLogs.size})", style = MaterialTheme.typography.titleMedium, color = RoyalGold)
                    }
                    items(uiState.auditLogs, key = { it.id }) { tx ->
                        val amountColor = when (tx.type) {
                            TransactionType.ADMIN_DEDUCT, TransactionType.WITHDRAWAL -> CrimsonAlert
                            TransactionType.ADMIN_GENERATE, TransactionType.RECHARGE, TransactionType.BONUS_REWARD -> EmeraldLive
                            TransactionType.GIFT_TRANSFER -> RoyalGold
                        }
                        GlassCard(borderColor = GlassBorder) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${tx.type.labelAr} • ${tx.targetName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(tx.note, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text("بواسطة: ${tx.actorEmail} • ${tx.timestampLabel}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                if (tx.amountCoins > 0) {
                                    Text(
                                        text = if (tx.type == TransactionType.ADMIN_DEDUCT || tx.type == TransactionType.WITHDRAWAL) {
                                            "-${tx.amountCoins} 🪙"
                                        } else {
                                            "+${tx.amountCoins} 🪙"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = amountColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
