package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftSelectorSheet(
    room: VoiceRoom,
    userCoins: Int,
    gifts: List<GiftItem>,
    onSendGift: (GiftItem, String) -> Unit,
    onDismiss: () -> Unit
) {
    val occupants = remember(room.seats) {
        room.seats.mapNotNull { it.occupant }
    }
    var selectedRecipient by remember {
        mutableStateOf(occupants.firstOrNull()?.name ?: room.hostName)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NightBgElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "صندوق الهدايا الملكية 3D",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalGold
                )
                Text(
                    text = "رصيدك: $userCoins 🪙",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCyan
                )
            }

            // Recipient Selector
            Text("اختر المستلم:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(occupants, key = { it.id }) { person ->
                    val selected = selectedRecipient == person.name
                    FilterChip(
                        selected = selected,
                        onClick = { selectedRecipient = person.name },
                        label = { Text(person.name) }
                    )
                }
            }

            // Gifts Grid (3 columns)
            val giftRows = gifts.chunked(3)
            giftRows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { gift ->
                        GlassCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("send_gift_${gift.id}")
                                .clickable { onSendGift(gift, selectedRecipient) },
                            borderColor = Color(gift.accentHex).copy(alpha = 0.55f),
                            cornerRadius = 16.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(text = gift.symbol, fontSize = 30.sp)
                                Text(
                                    text = gift.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${gift.priceCoins} 🪙",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomModerationSheet(
    room: VoiceRoom,
    onChangeSeatCount: (SeatCountOption) -> Unit,
    onToggleSeatLock: (Int) -> Unit,
    onToggleChatLock: () -> Unit,
    onToggleModerator: (String) -> Unit,
    onToggleMuteOccupant: (String) -> Unit,
    onKickAndBanUser: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NightBgElevated
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "لوحة تحكم مالك الغرفة والإدارة",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalGold
                )
            }

            // Lock/Unlock Text Chat
            item {
                GlassCard(borderColor = GlassBorder) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("قفل الدردشة النصية", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("منع إرسال رسائل نصية مؤقتاً", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = room.isChatLocked,
                            onCheckedChange = { onToggleChatLock() },
                            modifier = Modifier.testTag("mod_chat_lock_switch")
                        )
                    }
                }
            }

            // Seat Count Configuration (8, 10, 12, 16 + Host)
            item {
                Text("تخصيص عدد المقاعد (+ مقعد المضيف):", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SeatCountOption.entries) { opt ->
                        val selected = room.seatCountOption == opt
                        FilterChip(
                            selected = selected,
                            onClick = { onChangeSeatCount(opt) },
                            label = { Text(opt.labelAr) },
                            modifier = Modifier.testTag("seat_count_${opt.count}")
                        )
                    }
                }
            }

            // Individual Mic Seat Lock / Unlock
            item {
                Text("قفل / فتح المقاعد الفردية:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(room.seats.filter { !it.isHostSeat }, key = { it.index }) { seat ->
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onToggleSeatLock(seat.index) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (seat.isLocked) CrimsonAlert.copy(alpha = 0.22f) else GlassCardBg,
                            border = BorderStroke(1.dp, if (seat.isLocked) CrimsonAlert else GlassBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (seat.isLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                    contentDescription = null,
                                    tint = if (seat.isLocked) CrimsonAlert else EmeraldLive,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("#${seat.index + 1}", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                            }
                        }
                    }
                }
            }

            // Manage Occupants (Assign Mod, Mute, Kick/Ban)
            item {
                Text("إدارة المتواجدين على المايك:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            }
            val guests = room.seats.mapNotNull { it.occupant }.filter { !it.isHost }
            items(guests, key = { it.id }) { person ->
                GlassCard(borderColor = GlassBorder) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(person.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                text = buildString {
                                    if (person.isModerator) append("مشرف 🛡  ")
                                    if (person.isMuted) append("مكتوم 🔇") else append("مايك مفتوح 🎙")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Row {
                            IconButton(onClick = { onToggleModerator(person.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "تعيين/إزالة مشرف",
                                    tint = if (person.isModerator) NeonCyan else TextMuted
                                )
                            }
                            IconButton(onClick = { onToggleMuteOccupant(person.id) }) {
                                Icon(
                                    imageVector = if (person.isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                    contentDescription = "كتم/إلغاء كتم",
                                    tint = if (person.isMuted) CrimsonAlert else EmeraldLive
                                )
                            }
                            IconButton(onClick = { onKickAndBanUser(person.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.Block,
                                    contentDescription = "طرد وحظر",
                                    tint = CrimsonAlert
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomMiniGamesSheet(
    onQuickDice: () -> Unit,
    onQuickWheel: () -> Unit,
    onLaunchNeonStrike: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NightBgElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("ألعاب الغرفة السريعة", style = MaterialTheme.typography.titleLarge, color = RoyalGold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onQuickDice,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalViolet)
                ) {
                    Text("🎲 نرد الحظ")
                }
                Button(
                    onClick = onQuickWheel,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta)
                ) {
                    Text("🎡 عجلة الجوائز")
                }
            }
            Button(
                onClick = onLaunchNeonStrike,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black)
            ) {
                Text("⚡ تشغيل لعبة ضربة النيون (شاشة كاملة)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun OccupantQuickActionDialog(
    seat: MicSeat,
    occupant: VoiceUser,
    onGiftOccupant: () -> Unit,
    onToggleMod: () -> Unit,
    onToggleMute: () -> Unit,
    onKickBan: () -> Unit,
    onToggleLockSeat: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NightBgElevated,
        title = { Text(occupant.name, color = RoyalGold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onGiftOccupant, modifier = Modifier.fillMaxWidth()) {
                    Text("🎁 إرسال هدية لـ ${occupant.name}")
                }
                if (!occupant.isHost) {
                    OutlinedButton(onClick = onToggleMod, modifier = Modifier.fillMaxWidth()) {
                        Text(if (occupant.isModerator) "إزالة الإشراف" else "تعيين مشرف 🛡")
                    }
                    OutlinedButton(onClick = onToggleMute, modifier = Modifier.fillMaxWidth()) {
                        Text(if (occupant.isMuted) "إلغاء كتم المايك" else "كتم المايك 🔇")
                    }
                    OutlinedButton(onClick = onToggleLockSeat, modifier = Modifier.fillMaxWidth()) {
                        Text("قفل المقعد رقم ${seat.index + 1}")
                    }
                    Button(
                        onClick = onKickBan,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert)
                    ) {
                        Text("طرد وحظر من الغرفة ⛔")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق", color = TextSecondary)
            }
        }
    )
}
