package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DirectConversation
import com.example.model.ZeinaUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.LuxuryAvatar
import com.example.ui.components.VipBadge
import com.example.ui.theme.*

@Composable
fun MessagesScreen(
    uiState: ZeinaUiState,
    onSendDirectMessage: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var openConversationId by remember { mutableStateOf<String?>(null) }
    val activeConv = uiState.conversations.firstOrNull { it.id == openConversationId }

    if (activeConv != null) {
        BackHandler { openConversationId = null }
        DirectChatThread(
            conversation = activeConv,
            onBack = { openConversationId = null },
            onSend = { text -> onSendDirectMessage(activeConv.id, text) },
            modifier = modifier
        )
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "الرسائل والمحادثات",
                        style = MaterialTheme.typography.headlineMedium,
                        color = RoyalGold
                    )
                    Text(
                        text = "تواصل مع أصدقائك وإدارة الوكالات",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            items(uiState.conversations, key = { it.id }) { conv ->
                val lastMsg = conv.messages.lastOrNull()
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("conversation_${conv.id}")
                        .clickable { openConversationId = conv.id },
                    borderColor = if (conv.unreadCount > 0) NeonCyan.copy(alpha = 0.55f) else GlassBorder
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box {
                            LuxuryAvatar(
                                name = conv.peerName,
                                colorHex = conv.peerAvatarColorHex,
                                size = 50.dp
                            )
                            if (conv.isOnline) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(13.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldLive)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = conv.peerName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                VipBadge(conv.peerVipLevel)
                            }
                            Text(
                                text = lastMsg?.text ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = lastMsg?.timeLabel ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            if (conv.unreadCount > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = NeonMagenta
                                ) {
                                    Text(
                                        text = conv.unreadCount.toString(),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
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

@Composable
private fun DirectChatThread(
    conversation: DirectConversation,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(conversation.messages.size) {
        if (conversation.messages.isNotEmpty()) {
            listState.animateScrollToItem(conversation.messages.lastIndex)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Thread Top Bar
        Surface(
            color = NightBgElevated.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, GlassBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = TextPrimary
                    )
                }
                LuxuryAvatar(
                    name = conversation.peerName,
                    colorHex = conversation.peerAvatarColorHex,
                    size = 40.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = conversation.peerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (conversation.isOnline) "متصل الآن" else "غير متصل",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (conversation.isOnline) EmeraldLive else TextMuted
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(conversation.messages, key = { it.id }) { msg ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (msg.isFromMe) Alignment.CenterStart else Alignment.CenterEnd
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (msg.isFromMe) RoyalGold.copy(alpha = 0.18f) else GlassCardStrong,
                        border = BorderStroke(
                            1.dp,
                            if (msg.isFromMe) RoyalGold.copy(alpha = 0.45f) else GlassBorder
                        ),
                        modifier = Modifier.widthIn(max = 290.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Text(
                                text = msg.timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NightBgElevated)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("اكتب رسالة...") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    onSend(input)
                    input = ""
                },
                enabled = input.isNotBlank(),
                modifier = Modifier.background(
                    if (input.isNotBlank()) RoyalGold else GlassCardBg,
                    CircleShape
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "إرسال",
                    tint = if (input.isNotBlank()) Color.Black else TextMuted
                )
            }
        }
    }
}
