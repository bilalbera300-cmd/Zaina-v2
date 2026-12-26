package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MainTab
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.ZeinaViewModel

private enum class SecondaryRoute {
    NONE,
    RECHARGE_STORE,
    EFFECTS_STORE,
    AGENCY_DASHBOARD,
    ADMIN_PANEL
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZeinaLiveTheme {
                ZeinaAppRoot()
            }
        }
    }
}

@Composable
fun ZeinaAppRoot(
    viewModel: ZeinaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(MainTab.ROOMS) }
    var secondaryRoute by remember { mutableStateOf(SecondaryRoute.NONE) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        viewModel.clearSnackbar()
    }

    // Automatically close Admin Panel if email changes to an unauthorized email
    LaunchedEffect(uiState.isAuthorizedAdmin, secondaryRoute) {
        if (secondaryRoute == SecondaryRoute.ADMIN_PANEL && !uiState.isAuthorizedAdmin) {
            secondaryRoute = SecondaryRoute.NONE
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ZeinaBackgroundBrush)
    ) {
        when {
            // Priority 1: Full-Screen High-Speed Neon Strike Game
            uiState.isNeonStrikeFullScreen -> {
                NeonStrikeGameScreen(
                    highScore = uiState.currentUser.neonHighScore,
                    onMatchFinished = { score -> viewModel.finishNeonStrikeMatch(score) },
                    onExit = { viewModel.setNeonStrikeFullScreen(false) }
                )
            }

            // Priority 2: Full-Screen Active Voice Room
            uiState.activeRoom != null -> {
                val activeRoom = uiState.activeRoom!!
                VoiceRoomScreen(
                    room = activeRoom,
                    uiState = uiState,
                    onLeaveRoom = { viewModel.leaveRoom() },
                    onSeatClicked = { index -> viewModel.onSeatClicked(index) },
                    onToggleMicMute = { viewModel.toggleUserMicMute() },
                    onSendChat = { msg -> viewModel.sendRoomChatMessage(msg) },
                    onSendGift = { gift, recipient -> viewModel.sendGiftInRoom(gift, recipient) },
                    onChangeSeatCount = { opt -> viewModel.changeSeatCount(opt) },
                    onToggleSeatLock = { idx -> viewModel.toggleSeatLock(idx) },
                    onToggleChatLock = { viewModel.toggleRoomChatLock() },
                    onToggleModerator = { uid -> viewModel.toggleModerator(uid) },
                    onToggleMuteOccupant = { uid -> viewModel.toggleMuteOccupant(uid) },
                    onKickAndBanUser = { uid -> viewModel.kickAndBanUser(uid) },
                    onDismissVisualEffect = { viewModel.dismissVisualEffect() },
                    onOpenNeonStrike = { viewModel.setNeonStrikeFullScreen(true) },
                    onQuickDice = { viewModel.playQuickDiceGame() },
                    onQuickWheel = { viewModel.spinLuckyWheel() },
                    onShareRoom = {
                        viewModel.showSnackbar("تم نسخ رابط الدعوة لغرفة ${activeRoom.title} (ID: ${activeRoom.displayId}) 🔗")
                    },
                    onReportRoom = {
                        viewModel.submitRoomReport(activeRoom)
                    }
                )
            }

            // Priority 3: Main Shell (Bottom Navigation + Secondary Flows)
            else -> {
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (secondaryRoute == SecondaryRoute.NONE) {
                            NavigationBar(
                                containerColor = NightBgElevated.copy(alpha = 0.96f),
                                tonalElevation = 6.dp
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    val icon = when (tab) {
                                        MainTab.ROOMS -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
                                        MainTab.GAMES -> if (selected) Icons.Filled.SportsEsports else Icons.Outlined.SportsEsports
                                        MainTab.MESSAGES -> if (selected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline
                                        MainTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.PersonOutline
                                    }
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = { Icon(icon, contentDescription = tab.labelAr) },
                                        label = { Text(tab.labelAr) },
                                        modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = RoyalGold,
                                            selectedTextColor = RoyalGold,
                                            indicatorColor = RoyalGold.copy(alpha = 0.16f),
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (secondaryRoute) {
                            SecondaryRoute.RECHARGE_STORE -> {
                                RechargeStoreScreen(
                                    uiState = uiState,
                                    onPurchasePackage = { pkg -> viewModel.purchaseRechargePackage(pkg) },
                                    onWatchDailyAdComplete = { viewModel.watchNextProgressiveAd() },
                                    onBack = { secondaryRoute = SecondaryRoute.NONE }
                                )
                            }
                            SecondaryRoute.EFFECTS_STORE -> {
                                EffectsStoreScreen(
                                    uiState = uiState,
                                    onBuyOrEquip = { id -> viewModel.purchaseOrEquipStoreItem(id) },
                                    onBack = { secondaryRoute = SecondaryRoute.NONE }
                                )
                            }
                            SecondaryRoute.AGENCY_DASHBOARD -> {
                                AgencyDashboardScreen(
                                    uiState = uiState,
                                    onJoinAgencyByCode = { code -> viewModel.joinAgencyByCode(code) },
                                    onSimulateGiftEarnings = { coins -> viewModel.simulateBroadcasterGiftReceived(coins) },
                                    onBack = { secondaryRoute = SecondaryRoute.NONE }
                                )
                            }
                            SecondaryRoute.ADMIN_PANEL -> {
                                AdminPanelScreen(
                                    uiState = uiState,
                                    onGenerateOrDeductCoins = { target, qty, deduct, note ->
                                        viewModel.adminGenerateOrDeductCoins(target, qty, deduct, note)
                                    },
                                    onToggleUserStatus = { uid, st -> viewModel.adminToggleUserStatus(uid, st) },
                                    onResolveReport = { rid, note -> viewModel.adminResolveReport(rid, note) },
                                    onReviewAgency = { reqId, ok -> viewModel.adminReviewAgencyRequest(reqId, ok) },
                                    onUpdateWelcomeBonus = { v -> viewModel.adminUpdateWelcomeBonus(v) },
                                    onToggleMaintenance = { viewModel.adminToggleMaintenanceMode() },
                                    onTriggerBackup = { viewModel.adminTriggerBackupSnapshot() },
                                    onBack = { secondaryRoute = SecondaryRoute.NONE }
                                )
                            }
                            SecondaryRoute.NONE -> {
                                Crossfade(targetState = currentTab, label = "main_tabs") { tab ->
                                    when (tab) {
                                        MainTab.ROOMS -> RoomsLobbyScreen(
                                            uiState = uiState,
                                            onSelectCategory = { cat -> viewModel.selectCategory(cat) },
                                            onSearchChange = { q -> viewModel.updateSearchQuery(q) },
                                            onEnterRoom = { id -> viewModel.enterRoom(id) },
                                            onOpenRecharge = { secondaryRoute = SecondaryRoute.RECHARGE_STORE },
                                            onOpenEffectsStore = { secondaryRoute = SecondaryRoute.EFFECTS_STORE }
                                        )
                                        MainTab.GAMES -> GamesHubScreen(
                                            uiState = uiState,
                                            onLaunchNeonStrike = { viewModel.setNeonStrikeFullScreen(true) },
                                            onRollDice = { viewModel.playQuickDiceGame() },
                                            onSpinWheel = { viewModel.spinLuckyWheel() }
                                        )
                                        MainTab.MESSAGES -> MessagesScreen(
                                            uiState = uiState,
                                            onSendDirectMessage = { convId, text ->
                                                viewModel.sendDirectMessage(convId, text)
                                            }
                                        )
                                        MainTab.PROFILE -> ProfileScreen(
                                            uiState = uiState,
                                            onOpenRecharge = { secondaryRoute = SecondaryRoute.RECHARGE_STORE },
                                            onOpenEffectsStore = { secondaryRoute = SecondaryRoute.EFFECTS_STORE },
                                            onOpenAgency = { secondaryRoute = SecondaryRoute.AGENCY_DASHBOARD },
                                            onOpenNeonStrike = { viewModel.setNeonStrikeFullScreen(true) },
                                            onOpenAdminPanel = {
                                                if (uiState.isAuthorizedAdmin) {
                                                    secondaryRoute = SecondaryRoute.ADMIN_PANEL
                                                } else {
                                                    viewModel.showSnackbar("تم رفض الوصول: لوحة الإدارة محمية ببريد المدير فقط ⛔")
                                                }
                                            },
                                            onSwitchEmail = { email -> viewModel.switchDemoAccountEmail(email) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Snackbar overlay when inside full-screen Voice Room or Game
        if (uiState.activeRoom != null || uiState.isNeonStrikeFullScreen) {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 58.dp)
            )
        }
    }
}
