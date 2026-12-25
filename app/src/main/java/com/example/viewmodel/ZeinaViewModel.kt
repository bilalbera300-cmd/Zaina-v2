package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirebaseSafeBridge
import com.example.data.ZeinaSeedData
import com.example.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class ZeinaViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(
        ZeinaUiState(
            rooms = ZeinaSeedData.createInitialRooms(),
            storeItems = ZeinaSeedData.initialStoreItems,
            gifts = ZeinaSeedData.initialGifts,
            rechargePackages = ZeinaSeedData.initialRechargePackages,
            agencies = ZeinaSeedData.initialAgencies,
            conversations = ZeinaSeedData.initialConversations,
            isFirebaseCloudConnected = FirebaseSafeBridge.initializeSafely(application)
        )
    )
    val uiState: StateFlow<ZeinaUiState> = _uiState.asStateFlow()

    private var messageCounter = 100

    init {
        startBotActivityLoop()
        startBotChatLoop()
    }

    private fun startBotActivityLoop() {
        viewModelScope.launch {
            while (true) {
                delay(2200L)
                _uiState.update { state ->
                    val updatedRooms = state.rooms.map { room ->
                        val updatedSeats = room.seats.map { seat ->
                            val occ = seat.occupant
                            if (occ != null && (occ.isBot || occ.isHost) && !occ.isMuted && !seat.isLocked) {
                                seat.copy(isSpeaking = Random.nextFloat() > 0.35f)
                            } else if (occ != null && occ.id == state.currentUser.id) {
                                seat.copy(isSpeaking = !state.isUserMicMuted && !occ.isMuted)
                            } else {
                                seat.copy(isSpeaking = false)
                            }
                        }
                        room.copy(seats = updatedSeats)
                    }
                    state.copy(rooms = updatedRooms)
                }
            }
        }
    }

    private fun startBotChatLoop() {
        viewModelScope.launch {
            while (true) {
                delay(5500L)
                val state = _uiState.value
                val activeRoom = state.activeRoom ?: continue
                if (activeRoom.isChatLocked) continue

                val activeBots = activeRoom.seats.mapNotNull { it.occupant }.filter { it.isBot && !it.isMuted }
                if (activeBots.isEmpty()) continue

                val bot = activeBots.random()
                val line = ZeinaSeedData.botChatterLines.random()
                val newMsg = RoomChatMessage(
                    id = "bot_chat_${++messageCounter}",
                    senderId = bot.id,
                    senderName = bot.name,
                    senderBadge = "VIP ${bot.vipLevel}",
                    text = line
                )

                _uiState.update { current ->
                    val updatedRooms = current.rooms.map { r ->
                        if (r.id == activeRoom.id) {
                            r.copy(messages = (r.messages + newMsg).takeLast(80))
                        } else r
                    }
                    current.copy(rooms = updatedRooms)
                }
            }
        }
    }

    fun selectCategory(category: RoomCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showSnackbar(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun enterRoom(roomId: String) {
        val state = _uiState.value
        val targetRoom = state.rooms.firstOrNull { it.id == roomId } ?: return
        if (targetRoom.bannedUserIds.contains(state.currentUser.id)) {
            showSnackbar("عذراً، أنت محظور من دخول هذه الغرفة حالياً")
            return
        }

        val equippedEntry = state.storeItems.firstOrNull {
            it.id == state.currentUser.equippedEntryId && it.type == StoreItemType.ENTRY_3D
        }

        val firstBot = targetRoom.seats.mapNotNull { it.occupant }.firstOrNull { it.isBot }
        val entrySystemMsg = RoomChatMessage(
            id = "sys_join_${++messageCounter}",
            senderId = "system",
            senderName = "دخولية ملكية",
            text = "انضم ${state.currentUser.name} إلى الغرفة مع ${equippedEntry?.name ?: "تأثير دخول مميز"} ✨",
            isSystem = true
        )
        val botWelcomeMsg = firstBot?.let {
            RoomChatMessage(
                id = "bot_wel_${++messageCounter}",
                senderId = it.id,
                senderName = it.name,
                senderBadge = "VIP ${it.vipLevel}",
                text = "يا أهلاً وسهلاً بـ ${state.currentUser.name}! منور الغرفة والله 🌹"
            )
        }

        _uiState.update { current ->
            val updatedRooms = current.rooms.map { r ->
                if (r.id == roomId) {
                    val added = listOfNotNull(entrySystemMsg, botWelcomeMsg)
                    r.copy(
                        memberCount = r.memberCount + 1,
                        messages = (r.messages + added).takeLast(80)
                    )
                } else r
            }
            val effect = equippedEntry?.let {
                ActiveVisualEffect(
                    id = "fx_${++messageCounter}",
                    title = it.name,
                    subtitle = "${current.currentUser.name} دخل الغرفة!",
                    symbol = it.symbol,
                    accentHex = it.accentHex,
                    isEntryEffect = true
                )
            }
            current.copy(
                rooms = updatedRooms,
                activeRoomId = roomId,
                isUserOnMic = false,
                isUserMicMuted = false,
                activeVisualEffect = effect
            )
        }
    }

    fun leaveRoom() {
        val state = _uiState.value
        val activeId = state.activeRoomId ?: return
        _uiState.update { current ->
            val updatedRooms = current.rooms.map { r ->
                if (r.id == activeId) {
                    val cleanedSeats = r.seats.map { seat ->
                        if (seat.occupant?.id == current.currentUser.id) {
                            seat.copy(occupant = null, isSpeaking = false)
                        } else seat
                    }
                    r.copy(
                        memberCount = maxOf(1, r.memberCount - 1),
                        seats = cleanedSeats
                    )
                } else r
            }
            current.copy(
                rooms = updatedRooms,
                activeRoomId = null,
                isUserOnMic = false,
                isUserMicMuted = false,
                activeVisualEffect = null
            )
        }
    }

    fun dismissVisualEffect() {
        _uiState.update { it.copy(activeVisualEffect = null) }
    }

    fun changeSeatCount(option: SeatCountOption) {
        val activeId = _uiState.value.activeRoomId ?: return
        _uiState.update { current ->
            val updatedRooms = current.rooms.map { r ->
                if (r.id == activeId) {
                    val targetTotal = option.count + 1
                    val existing = r.seats
                    val newSeats = (0 until targetTotal).map { idx ->
                        existing.getOrNull(idx) ?: MicSeat(index = idx)
                    }
                    r.copy(seatCountOption = option, seats = newSeats)
                } else r
            }
            current.copy(
                rooms = updatedRooms,
                snackbarMessage = "تم تحديث تخطيط الغرفة إلى ${option.labelAr} + مقعد المضيف"
            )
        }
    }

    fun onSeatClicked(seatIndex: Int) {
        val state = _uiState.value
        val room = state.activeRoom ?: return
        val seat = room.seats.getOrNull(seatIndex) ?: return

        if (seat.isLocked) {
            showSnackbar("هذا المقعد مقفل حالياً من إدارة الغرفة")
            return
        }

        if (seat.occupant == null) {
            // Move user to this empty seat
            val myUser = VoiceUser(
                id = state.currentUser.id,
                name = state.currentUser.name,
                avatarColorHex = 0xFFFFD166,
                vipLevel = state.currentUser.vipLevel,
                frameId = state.currentUser.equippedFrameId,
                isMuted = state.isUserMicMuted
            )
            _uiState.update { current ->
                val updatedRooms = current.rooms.map { r ->
                    if (r.id == room.id) {
                        val updatedSeats = r.seats.map { s ->
                            when {
                                s.index == seatIndex -> s.copy(occupant = myUser, isSpeaking = !current.isUserMicMuted)
                                s.occupant?.id == current.currentUser.id -> s.copy(occupant = null, isSpeaking = false)
                                else -> s
                            }
                        }
                        r.copy(seats = updatedSeats)
                    } else r
                }
                current.copy(
                    rooms = updatedRooms,
                    isUserOnMic = true,
                    snackbarMessage = "صعدت على المايك رقم ${seatIndex + 1}"
                )
            }
        } else if (seat.occupant.id == state.currentUser.id) {
            // Step down from mic
            _uiState.update { current ->
                val updatedRooms = current.rooms.map { r ->
                    if (r.id == room.id) {
                        val updatedSeats = r.seats.map { s ->
                            if (s.index == seatIndex) s.copy(occupant = null, isSpeaking = false) else s
                        }
                        r.copy(seats = updatedSeats)
                    } else r
                }
                current.copy(
                    rooms = updatedRooms,
                    isUserOnMic = false,
                    snackbarMessage = "نزلت من المايك"
                )
            }
        }
    }

    fun toggleUserMicMute() {
        val state = _uiState.value
        if (!state.isUserOnMic) {
            // Auto-place user on first available empty unlocked seat
            val room = state.activeRoom ?: return
            val firstEmpty = room.seats.firstOrNull { !it.isLocked && it.occupant == null }
            if (firstEmpty != null) {
                onSeatClicked(firstEmpty.index)
            } else {
                showSnackbar("لا يوجد مقعد شاغر حالياً")
            }
            return
        }

        val newMuted = !state.isUserMicMuted
        _uiState.update { current ->
            val updatedRooms = current.rooms.map { r ->
                if (r.id == current.activeRoomId) {
                    val updatedSeats = r.seats.map { s ->
                        if (s.occupant?.id == current.currentUser.id) {
                            s.copy(
                                occupant = s.occupant.copy(isMuted = newMuted),
                                isSpeaking = !newMuted
                            )
                        } else s
                    }
                    r.copy(seats = updatedSeats)
                } else r
            }
            current.copy(
                rooms = updatedRooms,
                isUserMicMuted = newMuted
            )
        }
    }

    fun sendRoomChatMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val state = _uiState.value
        val room = state.activeRoom ?: return
        if (room.isChatLocked) {
            showSnackbar("الدردشة النصية مقفلة مؤقتاً من المضيف")
            return
        }

        val msg = RoomChatMessage(
            id = "user_msg_${++messageCounter}",
            senderId = state.currentUser.id,
            senderName = state.currentUser.name,
            senderBadge = "VIP ${state.currentUser.vipLevel}",
            text = text
        )

        _uiState.update { current ->
            val updatedRooms = current.rooms.map { r ->
                if (r.id == room.id) {
                    val nextProgress = r.questProgress + 15
                    val leveledUp = nextProgress >= r.questTarget
                    r.copy(
                        messages = (r.messages + msg).takeLast(80),
                        roomLevel = if (leveledUp) r.roomLevel + 1 else r.roomLevel,
                        questProgress = if (leveledUp) nextProgress - r.questTarget else nextProgress
                    )
                } else r
            }
            current.copy(rooms = updatedRooms)
        }
    }

    fun sendGiftInRoom(gift: GiftItem, recipientName: String) {
        val state = _uiState.value
        val room = state.activeRoom ?: return
        if (state.currentUser.coins < gift.priceCoins) {
            showSnackbar("رصيد العملات غير كافٍ، يمكنك الشحن من صفحة الشحن")
            return
        }

        val giftMessage = RoomChatMessage(
            id = "gift_msg_${++messageCounter}",
            senderId = state.currentUser.id,
            senderName = state.currentUser.name,
            senderBadge = "VIP ${state.currentUser.vipLevel}",
            text = "أرسل ${gift.name} إلى $recipientName",
            isGiftEvent = true,
            giftSymbol = gift.symbol
        )

        val effect = ActiveVisualEffect(
            id = "gift_fx_${++messageCounter}",
            title = gift.name,
            subtitle = "${state.currentUser.name} ⬅ $recipientName",
            symbol = gift.symbol,
            accentHex = gift.accentHex,
            isEntryEffect = false
        )

        _uiState.update { current ->
            val updatedRooms = current.rooms.map { r ->
                if (r.id == room.id) {
                    val nextProgress = r.questProgress + gift.priceCoins
                    val leveledUp = nextProgress >= r.questTarget
                    r.copy(
                        messages = (r.messages + giftMessage).takeLast(80),
                        roomLevel = if (leveledUp) r.roomLevel + 1 else r.roomLevel,
                        questProgress = if (leveledUp) nextProgress - r.questTarget else nextProgress
                    )
                } else r
            }

            // If user has joined an agency, reflect 50% broadcaster diamond share when receiving/simulating
            current.copy(
                currentUser = current.currentUser.copy(coins = current.currentUser.coins - gift.priceCoins),
                rooms = updatedRooms,
                activeVisualEffect = effect
            )
        }
    }

    // Room Owner & Moderation actions
    fun toggleSeatLock(seatIndex: Int) {
        val activeId = _uiState.value.activeRoomId ?: return
        _uiState.update { current ->
            val updatedRooms = current.rooms.map { r ->
                if (r.id == activeId) {
                    val updatedSeats = r.seats.map { s ->
                        if (s.index == seatIndex && !s.isHostSeat) {
                            val nowLocked = !s.isLocked
                            s.copy(
                                isLocked = nowLocked,
                                occupant = if (nowLocked) null else s.occupant,
                                isSpeaking = false
                            )
                        } else s
                    }
                    r.copy(seats = updatedSeats)
                } else r
            }
            current.copy(rooms = updatedRooms, snackbarMessage = "تم تحديث حالة المقعد رقم ${seatIndex + 1}")
        }
    }

    fun toggleRoomChatLock() {
        val activeId = _uiState.value.activeRoomId ?: return
        _uiState.update { current ->
            var lockedNow = false
            val updatedRooms = current.rooms.map { r ->
                if (r.id == activeId) {
                    lockedNow = !r.isChatLocked
                    val sys = RoomChatMessage(
                        id = "sys_lock_${++messageCounter}",
                        senderId = "system",
                        senderName = "الإدارة",
                        text = if (lockedNow) "تم قفل الدردشة النصية من قِبل المضيف" else "تم فتح الدردشة النصية للجميع",
                        isSystem = true
                    )
                    r.copy(isChatLocked = lockedNow, messages = (r.messages + sys).takeLast(80))
                } else r
            }
            current.copy(
                rooms = updatedRooms,
                snackbarMessage = if (lockedNow) "تم قفل الدردشة النصية" else "تم فتح الدردشة النصية"
            )
        }
    }

    fun toggleModerator(userId: String) {
        val activeId = _uiState.value.activeRoomId ?: return
        _uiState.update { current ->
            var targetName = ""
            var isNowMod = false
            val updatedRooms = current.rooms.map { r ->
                if (r.id == activeId) {
                    val updatedSeats = r.seats.map { s ->
                        if (s.occupant?.id == userId && !s.occupant.isHost) {
                            targetName = s.occupant.name
                            isNowMod = !s.occupant.isModerator
                            s.copy(occupant = s.occupant.copy(isModerator = isNowMod))
                        } else s
                    }
                    val sys = if (targetName.isNotEmpty()) {
                        RoomChatMessage(
                            id = "sys_mod_${++messageCounter}",
                            senderId = "system",
                            senderName = "الإدارة",
                            text = if (isNowMod) "تم تعيين $targetName مشرفاً في الغرفة 🛡" else "تمت إزالة الإشراف عن $targetName",
                            isSystem = true
                        )
                    } else null
                    r.copy(
                        seats = updatedSeats,
                        messages = if (sys != null) (r.messages + sys).takeLast(80) else r.messages
                    )
                } else r
            }
            current.copy(rooms = updatedRooms)
        }
    }

    fun toggleMuteOccupant(userId: String) {
        val activeId = _uiState.value.activeRoomId ?: return
        _uiState.update { current ->
            val updatedRooms = current.rooms.map { r ->
                if (r.id == activeId) {
                    val updatedSeats = r.seats.map { s ->
                        if (s.occupant?.id == userId) {
                            val nowMuted = !s.occupant.isMuted
                            s.copy(
                                occupant = s.occupant.copy(isMuted = nowMuted),
                                isSpeaking = if (nowMuted) false else s.isSpeaking
                            )
                        } else s
                    }
                    r.copy(seats = updatedSeats)
                } else r
            }
            current.copy(rooms = updatedRooms, snackbarMessage = "تم تحديث حالة كتم العضو")
        }
    }

    fun kickAndBanUser(userId: String) {
        val activeId = _uiState.value.activeRoomId ?: return
        _uiState.update { current ->
            val updatedRooms = current.rooms.map { r ->
                if (r.id == activeId) {
                    var kickedName = "العضو"
                    val updatedSeats = r.seats.map { s ->
                        if (s.occupant?.id == userId && !s.occupant.isHost) {
                            kickedName = s.occupant.name
                            s.copy(occupant = null, isSpeaking = false)
                        } else s
                    }
                    val sys = RoomChatMessage(
                        id = "sys_ban_${++messageCounter}",
                        senderId = "system",
                        senderName = "الإدارة",
                        text = "تم طرد وحظر $kickedName من الغرفة ⛔",
                        isSystem = true
                    )
                    r.copy(
                        seats = updatedSeats,
                        bannedUserIds = r.bannedUserIds + userId,
                        messages = (r.messages + sys).takeLast(80)
                    )
                } else r
            }
            current.copy(rooms = updatedRooms, snackbarMessage = "تم طرد وحظر المستخدم من الغرفة")
        }
    }

    // Store & Effects
    fun purchaseOrEquipStoreItem(itemId: String) {
        val state = _uiState.value
        val item = state.storeItems.firstOrNull { it.id == itemId } ?: return

        if (!item.isOwned) {
            if (state.currentUser.coins < item.priceCoins) {
                showSnackbar("الرصيد غير كافٍ لشراء ${item.name}")
                return
            }
            _uiState.update { current ->
                val updatedItems = current.storeItems.map {
                    when {
                        it.id == itemId -> it.copy(isOwned = true, isEquipped = true)
                        it.type == item.type -> it.copy(isEquipped = false)
                        else -> it
                    }
                }
                val updatedUser = current.currentUser.copy(
                    coins = current.currentUser.coins - item.priceCoins,
                    equippedEntryId = if (item.type == StoreItemType.ENTRY_3D) item.id else current.currentUser.equippedEntryId,
                    equippedFrameId = if (item.type == StoreItemType.AVATAR_FRAME) item.id else current.currentUser.equippedFrameId
                )
                current.copy(
                    currentUser = updatedUser,
                    storeItems = updatedItems,
                    snackbarMessage = "تم شراء وتجهيز ${item.name} بنجاح!"
                )
            }
        } else {
            _uiState.update { current ->
                val updatedItems = current.storeItems.map {
                    when {
                        it.id == itemId -> it.copy(isEquipped = true)
                        it.type == item.type -> it.copy(isEquipped = false)
                        else -> it
                    }
                }
                val updatedUser = current.currentUser.copy(
                    equippedEntryId = if (item.type == StoreItemType.ENTRY_3D) item.id else current.currentUser.equippedEntryId,
                    equippedFrameId = if (item.type == StoreItemType.AVATAR_FRAME) item.id else current.currentUser.equippedFrameId
                )
                current.copy(
                    currentUser = updatedUser,
                    storeItems = updatedItems,
                    snackbarMessage = "تم تفعيل ${item.name}"
                )
            }
        }
    }

    // Games Hub & Neon Strike
    fun playQuickDiceGame(): Int {
        val roll = Random.nextInt(1, 7)
        val reward = if (roll >= 5) roll * 3 else roll
        _uiState.update { current ->
            current.copy(
                currentUser = current.currentUser.copy(coins = current.currentUser.coins + reward),
                snackbarMessage = "رمية النرد: $roll 🎲 — ربحت +$reward عملة!"
            )
        }
        return roll
    }

    fun spinLuckyWheel(): Int {
        val prizes = listOf(5, 10, 15, 25, 40, 80)
        val won = prizes.random()
        _uiState.update { current ->
            current.copy(
                currentUser = current.currentUser.copy(coins = current.currentUser.coins + won),
                snackbarMessage = "عجلة الحظ توقفت عند +$won عملة! 🎡"
            )
        }
        return won
    }

    fun setNeonStrikeFullScreen(open: Boolean) {
        _uiState.update { it.copy(isNeonStrikeFullScreen = open) }
    }

    fun finishNeonStrikeMatch(score: Int) {
        val coinReward = maxOf(5, score / 8)
        _uiState.update { current ->
            current.copy(
                currentUser = current.currentUser.copy(
                    coins = current.currentUser.coins + coinReward,
                    neonHighScore = maxOf(current.currentUser.neonHighScore, score)
                ),
                snackbarMessage = "انتهت جولة ضربة النيون! النتيجة: $score — ربحت +$coinReward عملة ⚡"
            )
        }
    }

    // Recharge & Progressive Daily Ads (1+2+3+4+5 = 15 coins)
    fun purchaseRechargePackage(pkg: RechargePackage) {
        val totalAdded = pkg.coins + pkg.bonusCoins
        _uiState.update { current ->
            current.copy(
                currentUser = current.currentUser.copy(coins = current.currentUser.coins + totalAdded),
                snackbarMessage = "تم شحن $totalAdded عملة بنجاح ($${pkg.priceUsd}) 💎"
            )
        }
    }

    fun watchNextProgressiveAd() {
        val state = _uiState.value
        val watched = state.currentUser.dailyAdsWatched
        if (watched >= 5) {
            showSnackbar("أكملت جميع الفيديوهات الترويجية اليومية (15/15 عملة)!")
            return
        }
        val nextStep = watched + 1 // 1, 2, 3, 4, 5
        _uiState.update { current ->
            current.copy(
                currentUser = current.currentUser.copy(
                    dailyAdsWatched = nextStep,
                    coins = current.currentUser.coins + nextStep
                ),
                snackbarMessage = "شاهدت الفيديو #$nextStep وحصلت على +$nextStep عملة! 🎬"
            )
        }
    }

    // Agency & 50% Broadcaster System
    fun joinAgencyByCode(rawCode: String) {
        val cleanCode = rawCode.trim().uppercase()
        val matched = _uiState.value.agencies.firstOrNull { it.code.equals(cleanCode, ignoreCase = true) }
        val agencyName = matched?.name ?: "وكالة $cleanCode المعتمدة"
        val codeToUse = matched?.code ?: cleanCode

        if (cleanCode.isEmpty()) {
            showSnackbar("الرجاء إدخال كود الوكالة أولاً")
            return
        }

        val initialLogs = listOf(
            EarningRecord("ear_1", "سهرة القصر الملكي", 400, 200, "اليوم 11:20 م"),
            EarningRecord("ear_2", "تحدي النيون الصوتي", 240, 120, "اليوم 09:45 م"),
            EarningRecord("ear_3", "دعم تاج الملوك", 500, 250, "أمس 10:15 م")
        )
        val totalGross = initialLogs.sumOf { it.giftValueCoins }
        val totalBroadcasterDiamonds = (totalGross * 50) / 100

        _uiState.update { current ->
            current.copy(
                currentUser = current.currentUser.copy(
                    diamonds = current.currentUser.diamonds + totalBroadcasterDiamonds
                ),
                broadcasterStats = BroadcasterStats(
                    isJoined = true,
                    agencyName = agencyName,
                    agencyCode = codeToUse,
                    totalGiftCoinsReceived = totalGross,
                    totalDiamondsEarned = totalBroadcasterDiamonds,
                    sharePercent = 50,
                    monthlyTargetDiamonds = 10000,
                    earningsLog = initialLogs
                ),
                snackbarMessage = "تم قبول انضمامك إلى $agencyName بنسبة مذيع 50%! 🎉"
            )
        }
    }

    fun simulateBroadcasterGiftReceived(giftCoins: Int = 200) {
        val broadcasterShare = (giftCoins * 50) / 100
        _uiState.update { current ->
            val stats = current.broadcasterStats
            val newRecord = EarningRecord(
                id = "ear_${++messageCounter}",
                sourceTitle = "هدية بث مباشر",
                giftValueCoins = giftCoins,
                broadcasterDiamonds = broadcasterShare,
                dateLabel = "الآن"
            )
            current.copy(
                currentUser = current.currentUser.copy(
                    diamonds = current.currentUser.diamonds + broadcasterShare
                ),
                broadcasterStats = stats.copy(
                    totalGiftCoinsReceived = stats.totalGiftCoinsReceived + giftCoins,
                    totalDiamondsEarned = stats.totalDiamondsEarned + broadcasterShare,
                    earningsLog = listOf(newRecord) + stats.earningsLog
                ),
                snackbarMessage = "تم استلام هدية بقيمة $giftCoins عملة — نصيبك 50% (+$broadcasterShare ماسة)"
            )
        }
    }

    // Direct Messaging
    fun sendDirectMessage(conversationId: String, rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        _uiState.update { current ->
            val updated = current.conversations.map { conv ->
                if (conv.id == conversationId) {
                    val userMsg = DirectMessage(
                        id = "dm_${++messageCounter}",
                        senderName = current.currentUser.name,
                        text = text,
                        isFromMe = true,
                        timeLabel = "الآن"
                    )
                    val autoReply = DirectMessage(
                        id = "dm_${++messageCounter}",
                        senderName = conv.peerName,
                        text = "وصلت رسالتك يا غالي! نلتقي في الغرفة الصوتية بعد قليل ✨",
                        isFromMe = false,
                        timeLabel = "الآن"
                    )
                    conv.copy(
                        unreadCount = 0,
                        messages = conv.messages + userMsg + autoReply
                    )
                } else conv
            }
            current.copy(conversations = updated)
        }
    }
}
