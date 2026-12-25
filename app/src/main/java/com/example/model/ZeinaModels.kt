package com.example.model

import androidx.annotation.DrawableRes

enum class RoomCategory(val labelAr: String) {
    ALL("الكل"),
    PARTY("حفلات"),
    GAMES("ألعاب"),
    SOCIAL("تعارف"),
    HOT("الأعلى تفاعلاً")
}

enum class SeatCountOption(val count: Int, val labelAr: String) {
    EIGHT(8, "8 مقاعد"),
    TEN(10, "10 مقاعد"),
    TWELVE(12, "12 مقعداً"),
    SIXTEEN(16, "16 مقعداً")
}

enum class MainTab(val route: String, val labelAr: String) {
    ROOMS("rooms", "الغرف"),
    GAMES("games", "الألعاب"),
    MESSAGES("messages", "الرسائل"),
    PROFILE("profile", "حسابي")
}

data class VoiceUser(
    val id: String,
    val name: String,
    val avatarColorHex: Long,
    val vipLevel: Int,
    val frameId: String = "frame_none",
    val isBot: Boolean = false,
    val isHost: Boolean = false,
    val isModerator: Boolean = false,
    val isMuted: Boolean = false
)

data class MicSeat(
    val index: Int,
    val isHostSeat: Boolean = false,
    val isLocked: Boolean = false,
    val occupant: VoiceUser? = null,
    val isSpeaking: Boolean = false
)

data class RoomChatMessage(
    val id: String,
    val senderId: String,
    val senderName: String,
    val senderBadge: String? = null,
    val text: String,
    val isSystem: Boolean = false,
    val isGiftEvent: Boolean = false,
    val giftSymbol: String? = null,
    val timestampLabel: String = "الآن"
)

data class VoiceRoom(
    val id: String,
    val displayId: String,
    val title: String,
    val hostName: String,
    val category: RoomCategory,
    @DrawableRes val coverResId: Int,
    val badgeText: String,
    val memberCount: Int,
    val roomLevel: Int,
    val questProgress: Int,
    val questTarget: Int,
    val isChatLocked: Boolean = false,
    val seatCountOption: SeatCountOption = SeatCountOption.EIGHT,
    val seats: List<MicSeat>,
    val messages: List<RoomChatMessage>,
    val bannedUserIds: Set<String> = emptySet()
)

enum class StoreItemType {
    ENTRY_3D,
    AVATAR_FRAME
}

data class StoreEffectItem(
    val id: String,
    val name: String,
    val description: String,
    val type: StoreItemType,
    val priceCoins: Int,
    val isFreeStarter: Boolean = false,
    val isOwned: Boolean = false,
    val isEquipped: Boolean = false,
    val accentHex: Long,
    val symbol: String
)

data class GiftItem(
    val id: String,
    val name: String,
    val priceCoins: Int,
    val symbol: String,
    val accentHex: Long,
    val isLuxury3D: Boolean
)

data class ActiveVisualEffect(
    val id: String,
    val title: String,
    val subtitle: String,
    val symbol: String,
    val accentHex: Long,
    val isEntryEffect: Boolean
)

data class RechargePackage(
    val id: String,
    val title: String,
    val coins: Int,
    val bonusCoins: Int,
    val priceUsd: Double,
    val feeDiscountLabel: String,
    val isBestValue: Boolean = false
)

data class AgencyInfo(
    val code: String,
    val name: String,
    val leaderName: String,
    val memberCount: Int,
    val monthlyBonusLabel: String,
    val description: String
)

data class EarningRecord(
    val id: String,
    val sourceTitle: String,
    val giftValueCoins: Int,
    val broadcasterDiamonds: Int,
    val dateLabel: String
)

data class BroadcasterStats(
    val isJoined: Boolean = false,
    val agencyName: String = "",
    val agencyCode: String = "",
    val pendingRequestAgency: String? = null,
    val totalGiftCoinsReceived: Int = 0,
    val totalDiamondsEarned: Int = 0,
    val sharePercent: Int = 50,
    val monthlyTargetDiamonds: Int = 10000,
    val earningsLog: List<EarningRecord> = emptyList()
)

data class DirectMessage(
    val id: String,
    val senderName: String,
    val text: String,
    val isFromMe: Boolean,
    val timeLabel: String
)

data class DirectConversation(
    val id: String,
    val peerName: String,
    val peerVipLevel: Int,
    val peerAvatarColorHex: Long,
    val isOnline: Boolean,
    val unreadCount: Int,
    val messages: List<DirectMessage>
)

data class UserProfile(
    val id: String = "me_7710",
    val name: String = "الأمير زين",
    val bio: String = "عاشق السهرات الصوتية وتحديات النيون",
    val coins: Int = 480,
    val diamonds: Int = 1250,
    val vipLevel: Int = 5,
    val equippedEntryId: String = "entry_royal_lightning",
    val equippedFrameId: String = "frame_none",
    val dailyAdsWatched: Int = 0,
    val neonHighScore: Int = 0
)

data class ZeinaUiState(
    val currentUser: UserProfile = UserProfile(),
    val selectedCategory: RoomCategory = RoomCategory.ALL,
    val searchQuery: String = "",
    val rooms: List<VoiceRoom> = emptyList(),
    val activeRoomId: String? = null,
    val isUserOnMic: Boolean = false,
    val isUserMicMuted: Boolean = false,
    val storeItems: List<StoreEffectItem> = emptyList(),
    val gifts: List<GiftItem> = emptyList(),
    val rechargePackages: List<RechargePackage> = emptyList(),
    val agencies: List<AgencyInfo> = emptyList(),
    val broadcasterStats: BroadcasterStats = BroadcasterStats(),
    val conversations: List<DirectConversation> = emptyList(),
    val activeVisualEffect: ActiveVisualEffect? = null,
    val isFirebaseCloudConnected: Boolean = false,
    val isNeonStrikeFullScreen: Boolean = false,
    val snackbarMessage: String? = null
) {
    val activeRoom: VoiceRoom?
        get() = rooms.firstOrNull { it.id == activeRoomId }

    val filteredRooms: List<VoiceRoom>
        get() = rooms.filter { room ->
            val categoryMatch = selectedCategory == RoomCategory.ALL || room.category == selectedCategory
            val queryMatch = searchQuery.isBlank() ||
                room.title.contains(searchQuery, ignoreCase = true) ||
                room.displayId.contains(searchQuery, ignoreCase = true)
            categoryMatch && queryMatch
        }
}
