package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.*
import com.example.ui.components.LuxuryAvatar
import com.example.ui.components.VisualEffect3DOverlay
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun VoiceRoomScreen(
    room: VoiceRoom,
    uiState: ZeinaUiState,
    onLeaveRoom: () -> Unit,
    onSeatClicked: (Int) -> Unit,
    onToggleMicMute: () -> Unit,
    onSendChat: (String) -> Unit,
    onSendGift: (GiftItem, String) -> Unit,
    onChangeSeatCount: (SeatCountOption) -> Unit,
    onToggleSeatLock: (Int) -> Unit,
    onToggleChatLock: () -> Unit,
    onToggleModerator: (String) -> Unit,
    onToggleMuteOccupant: (String) -> Unit,
    onKickAndBanUser: (String) -> Unit,
    onDismissVisualEffect: () -> Unit,
    onOpenNeonStrike: () -> Unit,
    onQuickDice: () -> Unit,
    onQuickWheel: () -> Unit,
    onShareRoom: () -> Unit,
    onReportRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onLeaveRoom() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val chatListState = rememberLazyListState()

    var chatInput by remember { mutableStateOf("") }
    var showEmojiBar by remember { mutableStateOf(false) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showModerationSheet by remember { mutableStateOf(false) }
    var showMiniGamesSheet by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var selectedSeatForAction by remember { mutableStateOf<MicSeat?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        onToggleMicMute()
    }

    // Track whether the user is near the latest message for Auto-Scroll vs Floating Scroll-Down button
    val isAtBottom by remember {
        derivedStateOf {
            val layoutInfo = chatListState.layoutInfo
            val total = layoutInfo.totalItemsCount
            if (total == 0) true
            else {
                val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                lastVisible >= total - 2
            }
        }
    }

    LaunchedEffect(room.messages.size) {
        if (room.messages.isNotEmpty() && isAtBottom) {
            chatListState.animateScrollToItem(room.messages.lastIndex)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ZeinaBackgroundBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. TOP HEADER & COMPACT UNIFIED INFO + CLOSE BUTTON
            VoiceRoomTopHeader(
                room = room,
                onLeaveRoom = onLeaveRoom,
                onOpenModeration = { showModerationSheet = true }
            )

            // 2. MIC SEATS GRID (Positioned upward cleanly)
            VoiceRoomMicGrid(
                seats = room.seats,
                seatCountOption = room.seatCountOption,
                currentUserId = uiState.currentUser.id,
                onSeatClick = { seat ->
                    if (seat.occupant != null && seat.occupant.id != uiState.currentUser.id) {
                        selectedSeatForAction = seat
                    } else {
                        onSeatClicked(seat.index)
                    }
                }
            )

            // 3. CHAT AREA (Lower half, clear readability, auto-scroll + floating scroll-down button)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(20.dp),
                    color = NightBgDeep.copy(alpha = 0.62f),
                    border = BorderStroke(1.dp, GlassBorder)
                ) {
                    LazyColumn(
                        state = chatListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(room.messages, key = { it.id }) { msg ->
                            RoomChatBubble(message = msg)
                        }
                    }
                }

                // Floating Scroll-to-Bottom Button when user scrolls up to read older messages
                androidx.compose.animation.AnimatedVisibility(
                    visible = !isAtBottom && room.messages.size > 4,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    SmallFloatingActionButton(
                        onClick = {
                            scope.launch {
                                if (room.messages.isNotEmpty()) {
                                    chatListState.animateScrollToItem(room.messages.lastIndex)
                                }
                            }
                        },
                        containerColor = RoyalGold,
                        contentColor = Color(0xFF1A1200),
                        modifier = Modifier.testTag("room_scroll_bottom_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "العودة لأسفل الدردشة"
                        )
                    }
                }
            }

            // Optional Quick Emoji Picker Row
            AnimatedVisibility(visible = showEmojiBar) {
                val quickEmojis = listOf("🌹", "👑", "🔥", "💎", "👏", "❤️", "⚡", "🎉", "😂", "✨")
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NightBgElevated.copy(alpha = 0.92f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickEmojis) { emoji ->
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    onSendChat(emoji)
                                    showEmojiBar = false
                                },
                            shape = CircleShape,
                            color = GlassCardBg
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 20.sp)
                            }
                        }
                    }
                }
            }

            // 4. BOTTOM ACTION BAR (Free-text chat, Mic, Gift, Mini-Games, Emoji, Share, Report)
            VoiceRoomBottomBar(
                chatInput = chatInput,
                onChatInputChange = { chatInput = it },
                isChatLocked = room.isChatLocked,
                isUserOnMic = uiState.isUserOnMic,
                isUserMicMuted = uiState.isUserMicMuted,
                onSendChat = {
                    onSendChat(chatInput)
                    chatInput = ""
                },
                onToggleMic = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    } else {
                        onToggleMicMute()
                    }
                },
                onOpenGifts = { showGiftSheet = true },
                onOpenGames = { showMiniGamesSheet = true },
                onToggleEmoji = { showEmojiBar = !showEmojiBar },
                onShare = onShareRoom,
                onReport = { showReportDialog = true }
            )
        }

        // 3D Gift & Entry Effect Overlay
        VisualEffect3DOverlay(
            effect = uiState.activeVisualEffect,
            onDismiss = onDismissVisualEffect,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        )
    }

    // Modals & Bottom Sheets
    if (showGiftSheet) {
        GiftSelectorSheet(
            room = room,
            userCoins = uiState.currentUser.coins,
            gifts = uiState.gifts,
            onSendGift = { gift, recipient ->
                onSendGift(gift, recipient)
                showGiftSheet = false
            },
            onDismiss = { showGiftSheet = false }
        )
    }

    if (showModerationSheet) {
        RoomModerationSheet(
            room = room,
            onChangeSeatCount = onChangeSeatCount,
            onToggleSeatLock = onToggleSeatLock,
            onToggleChatLock = onToggleChatLock,
            onToggleModerator = onToggleModerator,
            onToggleMuteOccupant = onToggleMuteOccupant,
            onKickAndBanUser = onKickAndBanUser,
            onDismiss = { showModerationSheet = false }
        )
    }

    if (showMiniGamesSheet) {
        RoomMiniGamesSheet(
            onQuickDice = {
                onQuickDice()
                showMiniGamesSheet = false
            },
            onQuickWheel = {
                onQuickWheel()
                showMiniGamesSheet = false
            },
            onLaunchNeonStrike = {
                showMiniGamesSheet = false
                onOpenNeonStrike()
            },
            onDismiss = { showMiniGamesSheet = false }
        )
    }

    selectedSeatForAction?.let { seat ->
        val occ = seat.occupant
        if (occ != null) {
            OccupantQuickActionDialog(
                seat = seat,
                occupant = occ,
                onGiftOccupant = {
                    selectedSeatForAction = null
                    showGiftSheet = true
                },
                onToggleMod = {
                    onToggleModerator(occ.id)
                    selectedSeatForAction = null
                },
                onToggleMute = {
                    onToggleMuteOccupant(occ.id)
                    selectedSeatForAction = null
                },
                onKickBan = {
                    onKickAndBanUser(occ.id)
                    selectedSeatForAction = null
                },
                onToggleLockSeat = {
                    onToggleSeatLock(seat.index)
                    selectedSeatForAction = null
                },
                onDismiss = { selectedSeatForAction = null }
            )
        }
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = NightBgElevated,
            title = { Text("الإبلاغ عن الغرفة", color = TextPrimary) },
            text = {
                Text(
                    "هل تريد إرسال بلاغ لفريق المراقبة بخصوص محتوى غرفة \"${room.title}\"؟",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showReportDialog = false
                        onReportRoom()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert)
                ) {
                    Text("تأكيد الإبلاغ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("إلغاء", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun VoiceRoomTopHeader(
    room: VoiceRoom,
    onLeaveRoom: () -> Unit,
    onOpenModeration: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Integrated Room Info + Unified Members/Level/Quest Pill
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = room.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = RoyalGold.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "ID: ${room.displayId}",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalGold
                    )
                }
            }

            // Compact merged Member Count + Room Level + Quest Progress Bar
            Surface(
                shape = RoundedCornerShape(50),
                color = GlassCardBg,
                border = BorderStroke(1.dp, GlassBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "👥 ${room.memberCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Text("•", color = TextMuted, fontSize = 10.sp)
                    Text(
                        text = "Lv.${room.roomLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalGold,
                        fontWeight = FontWeight.Bold
                    )
                    val progress = (room.questProgress.toFloat() / room.questTarget.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .width(64.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50)),
                        color = NeonMagenta,
                        trackColor = Color.White.copy(alpha = 0.12f)
                    )
                    Text(
                        text = "${room.questProgress}/${room.questTarget}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Owner/Moderation Control Shield
        IconButton(
            onClick = onOpenModeration,
            modifier = Modifier.testTag("room_moderation_btn")
        ) {
            Icon(
                imageVector = Icons.Outlined.AdminPanelSettings,
                contentDescription = "لوحة إدارة الغرفة",
                tint = RoyalGold
            )
        }

        // Sleek Close / Exit Room button integrated right into top mic header bar
        IconButton(
            onClick = onLeaveRoom,
            modifier = Modifier
                .testTag("room_close_btn")
                .background(CrimsonAlert.copy(alpha = 0.18f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Filled.PowerSettingsNew,
                contentDescription = "الخروج من الغرفة",
                tint = CrimsonAlert
            )
        }
    }
}

@Composable
private fun VoiceRoomMicGrid(
    seats: List<MicSeat>,
    seatCountOption: SeatCountOption,
    currentUserId: String,
    onSeatClick: (MicSeat) -> Unit
) {
    val hostSeat = seats.firstOrNull { it.isHostSeat }
    val guestSeats = seats.filter { !it.isHostSeat }
    val columns = if (seatCountOption == SeatCountOption.SIXTEEN) 4 else 4

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Host Seat Centered Top
        if (hostSeat != null) {
            MicSeatTile(
                seat = hostSeat,
                isCurrentUser = hostSeat.occupant?.id == currentUserId,
                compact = false,
                onClick = { onSeatClick(hostSeat) }
            )
        }

        // Guest Seats Rows
        val rows = guestSeats.chunked(columns)
        rows.forEach { rowSeats ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                rowSeats.forEach { seat ->
                    MicSeatTile(
                        seat = seat,
                        isCurrentUser = seat.occupant?.id == currentUserId,
                        compact = seatCountOption == SeatCountOption.SIXTEEN || seatCountOption == SeatCountOption.TWELVE,
                        onClick = { onSeatClick(seat) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MicSeatTile(
    seat: MicSeat,
    isCurrentUser: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val occupant = seat.occupant
    val avatarSize = if (seat.isHostSeat) 52.dp else if (compact) 40.dp else 46.dp

    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse_${seat.index}")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "ring_scale"
    )

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (seat.isSpeaking && occupant != null && !occupant.isMuted) {
                Box(
                    modifier = Modifier
                        .size(avatarSize * ringScale)
                        .border(2.dp, EmeraldLive.copy(alpha = 0.65f), CircleShape)
                )
            }

            if (occupant != null) {
                LuxuryAvatar(
                    name = occupant.name,
                    colorHex = occupant.avatarColorHex,
                    size = avatarSize,
                    frameId = occupant.frameId,
                    isSpeaking = seat.isSpeaking && !occupant.isMuted
                )
                // Mic / Role badge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                occupant.isMuted -> CrimsonAlert
                                occupant.isHost -> RoyalGold
                                occupant.isModerator -> NeonCyan
                                else -> EmeraldLive
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            occupant.isMuted -> Icons.Filled.MicOff
                            occupant.isHost -> Icons.Filled.Star
                            occupant.isModerator -> Icons.Filled.Shield
                            else -> Icons.Filled.Mic
                        },
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(11.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(avatarSize)
                        .clip(CircleShape)
                        .background(
                            if (seat.isLocked) CrimsonAlert.copy(alpha = 0.14f)
                            else GlassCardBg
                        )
                        .border(
                            1.dp,
                            if (seat.isLocked) RoyalGold.copy(alpha = 0.55f) else GlassBorder,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (seat.isLocked) Icons.Filled.Lock else Icons.Filled.Add,
                        contentDescription = if (seat.isLocked) "مقعد مقفل" else "الصعود على المايك",
                        tint = if (seat.isLocked) RoyalGold else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Text(
            text = when {
                occupant != null && isCurrentUser -> "${occupant.name} (أنت)"
                occupant != null -> occupant.name
                seat.isLocked -> "مقفل"
                else -> "مقعد ${seat.index + 1}"
            },
            style = MaterialTheme.typography.labelSmall,
            color = when {
                seat.isHostSeat -> RoyalGold
                isCurrentUser -> NeonCyan
                occupant != null -> TextPrimary
                else -> TextMuted
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RoomChatBubble(message: RoomChatMessage) {
    val bgColor = when {
        message.isGiftEvent -> RoyalGold.copy(alpha = 0.15f)
        message.isSystem -> RoyalViolet.copy(alpha = 0.18f)
        else -> GlassCardStrong.copy(alpha = 0.72f)
    }
    val borderColor = when {
        message.isGiftEvent -> RoyalGold.copy(alpha = 0.5f)
        message.isSystem -> NeonCyan.copy(alpha = 0.35f)
        else -> GlassBorder
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(0.8.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (message.isGiftEvent && message.giftSymbol != null) {
                Text(text = message.giftSymbol, fontSize = 20.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (message.isSystem) NeonCyan else RoyalGold,
                        fontWeight = FontWeight.Bold
                    )
                    message.senderBadge?.let { badge ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = NeonMagenta.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = badge,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonMagenta
                            )
                        }
                    }
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun VoiceRoomBottomBar(
    chatInput: String,
    onChatInputChange: (String) -> Unit,
    isChatLocked: Boolean,
    isUserOnMic: Boolean,
    isUserMicMuted: Boolean,
    onSendChat: () -> Unit,
    onToggleMic: () -> Unit,
    onOpenGifts: () -> Unit,
    onOpenGames: () -> Unit,
    onToggleEmoji: () -> Unit,
    onShare: () -> Unit,
    onReport: () -> Unit
) {
    Surface(
        color = NightBgElevated.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Row 1: Free-Text Input + Send + Emoji + Mic
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = onChatInputChange,
                    enabled = !isChatLocked,
                    placeholder = {
                        Text(
                            text = if (isChatLocked) "الدردشة مقفلة" else "اكتب رسالتك هنا بحرية...",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("room_chat_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = NightBgDeep.copy(alpha = 0.7f),
                        unfocusedContainerColor = NightBgDeep.copy(alpha = 0.7f)
                    )
                )

                IconButton(
                    onClick = onSendChat,
                    enabled = chatInput.isNotBlank() && !isChatLocked,
                    modifier = Modifier
                        .testTag("room_send_chat_btn")
                        .background(
                            if (chatInput.isNotBlank()) RoyalGold else GlassCardBg,
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "إرسال الرسالة",
                        tint = if (chatInput.isNotBlank()) Color.Black else TextMuted
                    )
                }

                IconButton(
                    onClick = onToggleMic,
                    modifier = Modifier
                        .testTag("room_mic_toggle_btn")
                        .background(
                            when {
                                !isUserOnMic -> GlassCardBg
                                isUserMicMuted -> CrimsonAlert.copy(alpha = 0.25f)
                                else -> EmeraldLive.copy(alpha = 0.25f)
                            },
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (isUserOnMic && isUserMicMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        contentDescription = "التحكم بالمايك",
                        tint = when {
                            !isUserOnMic -> TextSecondary
                            isUserMicMuted -> CrimsonAlert
                            else -> EmeraldLive
                        }
                    )
                }
            }

            // Row 2: Organized Action Icons — Gift, Mini-Games, Emoji, Share, Report
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomRoomActionChip(
                    icon = Icons.Filled.CardGiftcard,
                    label = "هدايا",
                    tint = RoyalGold,
                    testTag = "room_gift_btn",
                    onClick = onOpenGifts
                )
                BottomRoomActionChip(
                    icon = Icons.Filled.SportsEsports,
                    label = "ألعاب",
                    tint = NeonCyan,
                    testTag = "room_games_btn",
                    onClick = onOpenGames
                )
                BottomRoomActionChip(
                    icon = Icons.Outlined.EmojiEmotions,
                    label = "رموز",
                    tint = NeonMagenta,
                    testTag = "room_emoji_btn",
                    onClick = onToggleEmoji
                )
                BottomRoomActionChip(
                    icon = Icons.Outlined.Share,
                    label = "مشاركة",
                    tint = TextPrimary,
                    testTag = "room_share_btn",
                    onClick = onShare
                )
                BottomRoomActionChip(
                    icon = Icons.Outlined.Flag,
                    label = "إبلاغ",
                    tint = CrimsonAlert,
                    testTag = "room_report_btn",
                    onClick = onReport
                )
            }
        }
    }
}

@Composable
private fun BottomRoomActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}
