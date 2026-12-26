package com.example.data

import com.example.R
import com.example.model.*

object ZeinaSeedData {

    val botChatterLines = listOf(
        "أهلاً بالجميع في سهرتنا الليلة، منورين الغرفة!",
        "ما شاء الله الصوت واضح جداً والجو فخم ✨",
        "مين جاهز لتحدي ضربة النيون بعد شوي؟ ⚡",
        "تحية كبيرة لمضيف الغرفة والمشرفين الغاليين 👑",
        "يا هلا والله باللي دخلوا توهم، تفضلوا على المايك!",
        "أجمل لحظاتنا في زينة لايف دايم غير 💎",
        "ننتظر الهدايا الملكية والانطلاقة القوية 🚀",
        "مساء الخير والسرور، كيف حالكم يا مبدعين؟"
    )

    fun createInitialRooms(): List<VoiceRoom> {
        val roomSpecs = listOf(
            Triple("room_1", "100801", "سهرة القصر الملكي VIP") to Pair(RoomCategory.PARTY, R.drawable.img_room_royal_party),
            Triple("room_2", "100802", "حلبة أبطال النيون والتحدي") to Pair(RoomCategory.GAMES, R.drawable.img_room_neon_arena),
            Triple("room_3", "100803", "مجلس النجوم والسوالف") to Pair(RoomCategory.SOCIAL, R.drawable.img_room_starlight_majlis),
            Triple("room_4", "100804", "ليالي الطرب والأماسـي") to Pair(RoomCategory.HOT, R.drawable.img_room_royal_party),
            Triple("room_5", "100805", "كافيه الأصدقاء والمسابقات") to Pair(RoomCategory.SOCIAL, R.drawable.img_room_starlight_majlis),
            Triple("room_6", "100806", "بطولة الحظ السعيد الكبرى") to Pair(RoomCategory.PARTY, R.drawable.img_room_neon_arena)
        )

        val badges = listOf("Party", "Live", "VIP", "Hot", "Live", "Party")
        val hosts = listOf("السلطان فهد", "ليان القحطاني", "نواف العتيبي", "جود الحربي", "طارق الدوسري", "ريم الشمري")

        // 18 unique realistic Arabic bots (3 bots per room)
        val botGroups = listOf(
            listOf(
                VoiceUser("bot_1", "سارة المنصور", 0xFFFF2E93, 6, "frame_gold", isBot = true, isModerator = true),
                VoiceUser("bot_2", "خالد السبيعي", 0xFF00F0FF, 4, "frame_neon", isBot = true),
                VoiceUser("bot_3", "نورة الغامدي", 0xFF8B5CF6, 7, "frame_gold", isBot = true)
            ),
            listOf(
                VoiceUser("bot_4", "فيصل الزهراني", 0xFF00F0FF, 5, "frame_neon", isBot = true, isModerator = true),
                VoiceUser("bot_5", "مها الشهري", 0xFFFFD166, 3, isBot = true),
                VoiceUser("bot_6", "بندر المطيري", 0xFF10E89D, 8, "frame_royal", isBot = true)
            ),
            listOf(
                VoiceUser("bot_7", "أمل العنزي", 0xFFFF2E93, 4, isBot = true, isModerator = true),
                VoiceUser("bot_8", "سعود الرشيد", 0xFF8B5CF6, 5, "frame_gold", isBot = true),
                VoiceUser("bot_9", "هدى المالكي", 0xFF00F0FF, 6, isBot = true)
            ),
            listOf(
                VoiceUser("bot_10", "ماجد البلوي", 0xFFFFD166, 7, "frame_royal", isBot = true, isModerator = true),
                VoiceUser("bot_11", "دانة السالم", 0xFFFF2E93, 5, isBot = true),
                VoiceUser("bot_12", "وليد الجهني", 0xFF10E89D, 4, isBot = true)
            ),
            listOf(
                VoiceUser("bot_13", "ياسمين الحسن", 0xFF8B5CF6, 6, "frame_neon", isBot = true, isModerator = true),
                VoiceUser("bot_14", "تركي الخالدي", 0xFF00F0FF, 3, isBot = true),
                VoiceUser("bot_15", "شهد العلي", 0xFFFFD166, 5, isBot = true)
            ),
            listOf(
                VoiceUser("bot_16", "عمر الشريف", 0xFF10E89D, 8, "frame_royal", isBot = true, isModerator = true),
                VoiceUser("bot_17", "غادة التميمي", 0xFFFF2E93, 6, isBot = true),
                VoiceUser("bot_18", "سلطان البقمي", 0xFF00F0FF, 4, isBot = true)
            )
        )

        return roomSpecs.mapIndexed { idx, (idPair, catPair) ->
            val (id, displayId, title) = idPair
            val (category, coverRes) = catPair
            val hostUser = VoiceUser(
                id = "host_${idx + 1}",
                name = hosts[idx],
                avatarColorHex = 0xFFFFD166,
                vipLevel = 9,
                frameId = "frame_royal",
                isBot = false,
                isHost = true
            )
            val bots = botGroups[idx]
            val seats = buildInitialSeats(
                seatCountOption = SeatCountOption.EIGHT,
                hostUser = hostUser,
                bots = bots
            )
            val welcomeMessages = listOf(
                RoomChatMessage(
                    id = "${id}_sys_1",
                    senderId = "system",
                    senderName = "النظام",
                    text = "مرحباً بكم في $title! التزموا بالود والاحترام.",
                    isSystem = true
                ),
                RoomChatMessage(
                    id = "${id}_msg_1",
                    senderId = bots[0].id,
                    senderName = bots[0].name,
                    senderBadge = "VIP ${bots[0].vipLevel}",
                    text = "أهلاً بالجميع! السهرة بدأت والمايكات مفتوحة للغاليين ✨"
                ),
                RoomChatMessage(
                    id = "${id}_msg_2",
                    senderId = bots[1].id,
                    senderName = bots[1].name,
                    senderBadge = "VIP ${bots[1].vipLevel}",
                    text = "منورين يا أحلى أعضاء، جاهزين للحماس والهدايا؟ 🎁"
                )
            )

            VoiceRoom(
                id = id,
                displayId = displayId,
                title = title,
                hostName = hosts[idx],
                category = category,
                coverResId = coverRes,
                badgeText = badges[idx],
                memberCount = 42 + idx * 17,
                roomLevel = 12 + idx * 3,
                questProgress = 650 + idx * 80,
                questTarget = 1000,
                seatCountOption = SeatCountOption.EIGHT,
                seats = seats,
                messages = welcomeMessages
            )
        }
    }

    fun buildInitialSeats(
        seatCountOption: SeatCountOption,
        hostUser: VoiceUser,
        bots: List<VoiceUser>
    ): List<MicSeat> {
        val total = seatCountOption.count + 1 // +1 host seat
        return (0 until total).map { index ->
            when (index) {
                0 -> MicSeat(index = 0, isHostSeat = true, occupant = hostUser, isSpeaking = true)
                1 -> MicSeat(index = 1, occupant = bots.getOrNull(0), isSpeaking = true)
                2 -> MicSeat(index = 2, occupant = bots.getOrNull(1), isSpeaking = false)
                3 -> MicSeat(index = 3, occupant = bots.getOrNull(2), isSpeaking = true)
                total - 1 -> MicSeat(index = index, isLocked = true)
                else -> MicSeat(index = index)
            }
        }
    }

    val initialStoreItems = listOf(
        StoreEffectItem(
            id = "entry_royal_lightning",
            name = "دخولية البرق الملكي 3D",
            description = "أول تأثير دخولية ثلاثي الأبعاد مجاني لجميع الأعضاء عند دخول الغرف",
            type = StoreItemType.ENTRY_3D,
            priceCoins = 0,
            isFreeStarter = true,
            isOwned = true,
            isEquipped = true,
            accentHex = 0xFF00F0FF,
            symbol = "⚡"
        ),
        StoreEffectItem(
            id = "entry_golden_carriage",
            name = "موكب العرش الذهبي 3D",
            description = "دخولية ملكية فاخرة ببريق ذهبي هادئ وأنيق",
            type = StoreItemType.ENTRY_3D,
            priceCoins = 350,
            isOwned = false,
            accentHex = 0xFFFFD166,
            symbol = "👑"
        ),
        StoreEffectItem(
            id = "entry_cosmic_phoenix",
            name = "عنقاء المجرة 3D",
            description = "تحليق أجنحة نيون بنفسجية عند دخول أي غرفة صوتية",
            type = StoreItemType.ENTRY_3D,
            priceCoins = 600,
            isOwned = false,
            accentHex = 0xFFFF2E93,
            symbol = "🦅"
        ),
        StoreEffectItem(
            id = "frame_gold",
            name = "إطار التاج الذهبي",
            description = "إطار فاخر يحيط بصورتك على المايك وفي الدردشة",
            type = StoreItemType.AVATAR_FRAME,
            priceCoins = 180,
            isOwned = false,
            accentHex = 0xFFFFD166,
            symbol = "✨"
        ),
        StoreEffectItem(
            id = "frame_neon",
            name = "إطار طاقة النيون",
            description = "حلقة سيان متوهجة مستوحاة من ألعاب السايبربانك",
            type = StoreItemType.AVATAR_FRAME,
            priceCoins = 220,
            isOwned = false,
            accentHex = 0xFF00F0FF,
            symbol = "💠"
        ),
        StoreEffectItem(
            id = "frame_royal",
            name = "إطار الياقوت الإمبراطوري",
            description = "هالة أرجوانية ذهبية لكبار الشخصيات",
            type = StoreItemType.AVATAR_FRAME,
            priceCoins = 420,
            isOwned = false,
            accentHex = 0xFF8B5CF6,
            symbol = "🔮"
        )
    )

    val initialGifts = listOf(
        GiftItem("gift_rose", "وردة فاخرة", 10, "🌹", 0xFFFF2E93, false),
        GiftItem("gift_coffee", "قهوة عربية", 25, "☕", 0xFFFFD166, false),
        GiftItem("gift_perfume", "عطر العود", 60, "✨", 0xFF8B5CF6, false),
        GiftItem("gift_diamond", "ماسة زينة 3D", 120, "💎", 0xFF00F0FF, true),
        GiftItem("gift_crown", "تاج الملوك 3D", 250, "👑", 0xFFFFD166, true),
        GiftItem("gift_castle", "قصر الأحلام 3D", 500, "🏰", 0xFFFF2E93, true)
    )

    val initialRechargePackages = listOf(
        RechargePackage("pkg_1", "حزمة البداية", 100, 10, 0.99, "عمولة منخفضة 2%"),
        RechargePackage("pkg_2", "حزمة السهرة", 550, 75, 4.99, "خصم 15% + بونص", isBestValue = false),
        RechargePackage("pkg_3", "حزمة الأمراء", 1200, 220, 9.99, "وفر 25% عمولة مخفضة", isBestValue = true),
        RechargePackage("pkg_4", "الحزمة الملكية", 3200, 700, 24.99, "أفضل قيمة + 700 مجاناً"),
        RechargePackage("pkg_5", "حزمة الإمبراطور", 7000, 1800, 49.99, "عمولة 0% + هدية دخولية")
    )

    val initialAgencies = listOf(
        AgencyInfo(
            code = "ZN-101",
            name = "وكالة نجوم الخليج",
            leaderName = "أبو سعود الرسمي",
            memberCount = 148,
            monthlyBonusLabel = "مكافأة شهرية حتى 20%",
            description = "دعم كامل للمذيعين الجدد وتدريب يومي وتغطية حفلات VIP."
        ),
        AgencyInfo(
            code = "ZN-202",
            name = "وكالة ليالي زينة",
            leaderName = "الأميرة ريم",
            memberCount = 96,
            monthlyBonusLabel = "سحب أسبوعي سريع",
            description = "مخصصة لعشاق الغناء والمسابقات التفاعلية والغرف الأدبية."
        ),
        AgencyInfo(
            code = "ZN-303",
            name = "وكالة أبطال النيون",
            leaderName = "كابتن طارق",
            memberCount = 112,
            monthlyBonusLabel = "بونص بطولات الألعاب",
            description = "تجمع محترفي ألعاب زينة وتحديات النيون مع بثوث يومية."
        )
    )

    val initialConversations = listOf(
        DirectConversation(
            id = "conv_1",
            peerName = "سارة المنصور",
            peerVipLevel = 6,
            peerAvatarColorHex = 0xFFFF2E93,
            isOnline = true,
            unreadCount = 2,
            messages = listOf(
                DirectMessage("dm_1", "سارة المنصور", "أهلاً زين! سهرتنا تبدأ بعد قليل في القصر الملكي", false, "10:15 م"),
                DirectMessage("dm_2", "سارة المنصور", "ننتظرك على المايك الأول ✨", false, "10:17 م")
            )
        ),
        DirectConversation(
            id = "conv_2",
            peerName = "فيصل الزهراني",
            peerVipLevel = 5,
            peerAvatarColorHex = 0xFF00F0FF,
            isOnline = true,
            unreadCount = 0,
            messages = listOf(
                DirectMessage("dm_3", "الأمير زين", "كفو والله، نتيجتك في ضربة النيون كانت أسطورية!", true, "09:40 م"),
                DirectMessage("dm_4", "فيصل الزهراني", "تسلم يا غالي، خلنا نتحداك الجولة الجاية ⚡", false, "09:45 م")
            )
        ),
        DirectConversation(
            id = "conv_3",
            peerName = "إدارة وكالة نجوم الخليج",
            peerVipLevel = 9,
            peerAvatarColorHex = 0xFFFFD166,
            isOnline = false,
            unreadCount = 1,
            messages = listOf(
                DirectMessage("dm_5", "إدارة وكالة نجوم الخليج", "يمكنك الانضمام عبر الكود ZN-101 والحصول على نسبة 50% صافية للمذيع.", false, "أمس")
            )
        )
    )

    val initialManagedUsers = listOf(
        ManagedUserAccount(
            id = "me_7710",
            name = "الأمير زين",
            email = AdminSecurityConfig.AUTHORIZED_ADMIN_EMAIL,
            coins = 480,
            diamonds = 1250,
            vipLevel = 5,
            status = AccountStatus.ACTIVE,
            isBroadcaster = true
        ),
        ManagedUserAccount(
            id = "u_201",
            name = "سارة المنصور",
            email = "sara.mansour@zeina.app",
            coins = 1420,
            diamonds = 3800,
            vipLevel = 6,
            status = AccountStatus.ACTIVE,
            isBroadcaster = true
        ),
        ManagedUserAccount(
            id = "u_202",
            name = "فيصل الزهراني",
            email = "faisal.z@zeina.app",
            coins = 890,
            diamonds = 940,
            vipLevel = 5,
            status = AccountStatus.ACTIVE,
            isBroadcaster = false
        ),
        ManagedUserAccount(
            id = "u_203",
            name = "نواف العتيبي",
            email = "nawaf.o@zeina.app",
            coins = 210,
            diamonds = 150,
            vipLevel = 3,
            status = AccountStatus.FROZEN,
            isBroadcaster = false
        ),
        ManagedUserAccount(
            id = "u_204",
            name = "ريم الشمري",
            email = "reem.sh@zeina.app",
            coins = 3100,
            diamonds = 6200,
            vipLevel = 8,
            status = AccountStatus.ACTIVE,
            isBroadcaster = true
        )
    )

    val initialReports = listOf(
        ModerationReport(
            id = "rep_1",
            reporterName = "ليان القحطاني",
            targetTitle = "مستخدم #u_203 (نواف العتيبي)",
            reason = "مخالفة آداب الدردشة الصوتية",
            timestampLabel = "منذ 15 دقيقة",
            isResolved = false
        ),
        ModerationReport(
            id = "rep_2",
            reporterName = "سعود الرشيد",
            targetTitle = "غرفة #100805 (كافيه الأصدقاء)",
            reason = "بلاغ تجريبي للتحقق من مراقبة الغرف",
            timestampLabel = "منذ ساعة",
            isResolved = true,
            resolutionNote = "تم الفحص — الغرفة ملتزمة"
        )
    )

    val initialPendingAgencyRequests = listOf(
        PendingAgencyRequest(
            id = "ag_req_1",
            applicantName = "طارق الدوسري",
            applicantId = "u_208",
            agencyName = "وكالة قمة المبدعين",
            agencyCode = "ZN-404",
            submittedAt = "اليوم 11:10 ص"
        ),
        PendingAgencyRequest(
            id = "ag_req_2",
            applicantName = "جود الحربي",
            applicantId = "u_212",
            agencyName = "وكالة أضواء الليل",
            agencyCode = "ZN-505",
            submittedAt = "أمس 08:40 م"
        )
    )

    val initialAuditLogs = listOf(
        AuditTransaction(
            id = "tx_1001",
            type = TransactionType.RECHARGE,
            actorEmail = "sara.mansour@zeina.app",
            targetUserId = "u_201",
            targetName = "سارة المنصور",
            amountCoins = 1420,
            note = "شحن حزمة الأمراء ($9.99)",
            timestampLabel = "اليوم 09:30 ص"
        ),
        AuditTransaction(
            id = "tx_1002",
            type = TransactionType.WITHDRAWAL,
            actorEmail = "reem.sh@zeina.app",
            targetUserId = "u_204",
            targetName = "ريم الشمري",
            amountCoins = 1500,
            note = "سحب أرباح المذيع الشهرية (50%)",
            timestampLabel = "أمس 06:15 م"
        )
    )
}
