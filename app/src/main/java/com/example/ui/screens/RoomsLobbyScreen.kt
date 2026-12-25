package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Storefront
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.RoomCategory
import com.example.model.VoiceRoom
import com.example.model.ZeinaUiState
import com.example.ui.components.CoinPill
import com.example.ui.components.GlassCard
import com.example.ui.components.LuxuryAvatar
import com.example.ui.theme.*

@Composable
fun RoomsLobbyScreen(
    uiState: ZeinaUiState,
    onSelectCategory: (RoomCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onEnterRoom: (String) -> Unit,
    onOpenRecharge: () -> Unit,
    onOpenEffectsStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSearch by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Luxury Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "زينة لايف",
                            style = MaterialTheme.typography.headlineMedium,
                            color = RoyalGold,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (uiState.isFirebaseCloudConnected) {
                                EmeraldLive.copy(alpha = 0.16f)
                            } else {
                                NeonCyan.copy(alpha = 0.15f)
                            }
                        ) {
                            Text(
                                text = if (uiState.isFirebaseCloudConnected) "متصل" else "وضع محلي نشط",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.isFirebaseCloudConnected) EmeraldLive else NeonCyan
                            )
                        }
                    }
                    Text(
                        text = "غرف صوتية فاخرة وتفاعل مباشر على مدار الساعة",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CoinPill(
                        coins = uiState.currentUser.coins,
                        modifier = Modifier
                            .testTag("lobby_coin_pill")
                            .clickable { onOpenRecharge() }
                    )
                    IconButton(
                        onClick = { showSearch = !showSearch },
                        modifier = Modifier.testTag("lobby_search_button")
                    ) {
                        Icon(
                            imageVector = if (showSearch) Icons.Outlined.Close else Icons.Filled.Search,
                            contentDescription = "بحث عن غرفة",
                            tint = TextPrimary
                        )
                    }
                }
            }
        }

        // Expandable Search Field
        if (showSearch) {
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("ابحث باسم الغرفة أو رقم المعرّف (ID)...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("lobby_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = GlassCardBg,
                        unfocusedContainerColor = GlassCardBg
                    )
                )
            }
        }

        // VIP Hero Banner (Free Starter 3D Entry + Store Shortcut)
        item {
            VipHeroBanner(
                onOpenEffectsStore = onOpenEffectsStore,
                onOpenRecharge = onOpenRecharge
            )
        }

        // Category Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(RoomCategory.entries) { category ->
                    val selected = uiState.selectedCategory == category
                    Surface(
                        modifier = Modifier
                            .testTag("category_${category.name}")
                            .clickable { onSelectCategory(category) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) RoyalGold else GlassCardBg,
                        border = BorderStroke(
                            1.dp,
                            if (selected) RoyalGold else GlassBorder
                        )
                    ) {
                        Text(
                            text = category.labelAr,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color(0xFF1A1200) else TextPrimary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Active Rooms Grid (2 columns on wide, 1-2 responsive cards)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الغرف النشطة الآن (${uiState.filteredRooms.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "تفاعل صوتي حي 🎙",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldLive
                )
            }
        }

        val chunkedRooms = uiState.filteredRooms.chunked(2)
        items(chunkedRooms, key = { pair -> pair.joinToString("_") { it.id } }) { rowRooms ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowRooms.forEach { room ->
                    RoomLobbyCard(
                        room = room,
                        onClick = { onEnterRoom(room.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowRooms.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun VipHeroBanner(
    onOpenEffectsStore: () -> Unit,
    onOpenRecharge: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_vip_hero_banner)
    } else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(146.dp)
            .clip(RoundedCornerShape(22.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_vip_hero_banner,
            contentDescription = "بانر الدخوليات الملكية",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            NightBgDeep.copy(alpha = 0.88f),
                            NightBgMid.copy(alpha = 0.65f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = RoyalGold.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "⚡ دخولية 3D مجانية للجميع",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalGold
                    )
                }
                Text(
                    text = "تأثيرات دخولية وهدايا ثلاثية الأبعاد",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = onOpenEffectsStore,
                        modifier = Modifier.testTag("hero_effects_btn"),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = NeonCyan.copy(alpha = 0.22f),
                            contentColor = NeonCyan
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("متجر التأثيرات", style = MaterialTheme.typography.labelMedium)
                    }
                    FilledTonalButton(
                        onClick = onOpenRecharge,
                        modifier = Modifier.testTag("hero_recharge_btn"),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = RoyalGold.copy(alpha = 0.22f),
                            contentColor = RoyalGold
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("الشحن", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomLobbyCard(
    room: VoiceRoom,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(room.coverResId)
    } else null

    val infinitePulse = rememberInfiniteTransition(label = "wave_${room.id}")
    val pulseAlpha by infinitePulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse_alpha"
    )

    GlassCard(
        modifier = modifier
            .testTag("room_card_${room.id}")
            .clickable(onClick = onClick),
        borderColor = GlassBorderGold.copy(alpha = 0.45f),
        cornerRadius = 18.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
        ) {
            AsyncImage(
                model = room.coverResId,
                contentDescription = room.title,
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
                            listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Transparent,
                                NightBgDeep.copy(alpha = 0.92f)
                            )
                        )
                    )
            )

            // Top Badge (Party / Live / VIP)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when (room.badgeText) {
                        "Party" -> NeonMagenta.copy(alpha = 0.88f)
                        "VIP" -> RoyalGold.copy(alpha = 0.92f)
                        else -> RoyalViolet.copy(alpha = 0.88f)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = if (room.badgeText == "VIP") Color.Black else Color.White.copy(alpha = pulseAlpha)
                        )
                        Text(
                            text = room.badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (room.badgeText == "VIP") Color.Black else Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = NightBgDeep.copy(alpha = 0.72f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Group,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = NeonCyan
                        )
                        Text(
                            text = "${room.memberCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            // Bottom Bots avatars strip on cover
            val activeBots = room.seats.mapNotNull { it.occupant }.filter { it.isBot }.take(3)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy((-6).dp)
            ) {
                activeBots.forEach { bot ->
                    LuxuryAvatar(
                        name = bot.name,
                        colorHex = bot.avatarColorHex,
                        size = 24.dp,
                        isSpeaking = room.seats.any { it.occupant?.id == bot.id && it.isSpeaking }
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = room.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ID: ${room.displayId}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Text(
                    text = "Lv.${room.roomLevel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalGold
                )
            }
        }
    }
}
