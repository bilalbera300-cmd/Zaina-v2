package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.model.AccountStatus
import com.example.model.AdminSecurityConfig
import com.example.model.TransactionType
import com.example.viewmodel.ZeinaViewModel
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `viewModel initializes safely without google-services json and enforces progressive ads and 50 percent agency share`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = ZeinaViewModel(app)

        val initial = vm.uiState.value
        assertEquals(6, initial.rooms.size)
        assertFalse(initial.isFirebaseCloudConnected) // Local fallback active

        val startingCoins = initial.currentUser.coins
        repeat(5) { vm.watchNextProgressiveAd() }
        val afterAds = vm.uiState.value
        assertEquals(5, afterAds.currentUser.dailyAdsWatched)
        assertEquals(startingCoins + 15, afterAds.currentUser.coins)

        vm.joinAgencyByCode("ZN-101")
        val afterAgency = vm.uiState.value
        assertTrue(afterAgency.broadcasterStats.isJoined)
        assertEquals(50, afterAgency.broadcasterStats.sharePercent)

        val diamondsBefore = afterAgency.broadcasterStats.totalDiamondsEarned
        vm.simulateBroadcasterGiftReceived(200)
        assertEquals(diamondsBefore + 100, vm.uiState.value.broadcasterStats.totalDiamondsEarned)
    }

    @Test
    fun `admin panel strictly enforces single email lock and logs coin generation`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = ZeinaViewModel(app)

        assertTrue(vm.uiState.value.isAuthorizedAdmin)
        val initialTargetCoins = vm.uiState.value.managedUsers.first { it.id == "u_201" }.coins

        // Authorized admin generates 1000 coins
        vm.adminGenerateOrDeductCoins("u_201", 1000, isDeduct = false, note = "مكافأة مسابقة")
        val afterGen = vm.uiState.value.managedUsers.first { it.id == "u_201" }.coins
        assertEquals(initialTargetCoins + 1000, afterGen)
        assertEquals(TransactionType.ADMIN_GENERATE, vm.uiState.value.auditLogs.first().type)

        // Ban & freeze check
        vm.adminToggleUserStatus("u_202", AccountStatus.BANNED)
        assertEquals(AccountStatus.BANNED, vm.uiState.value.managedUsers.first { it.id == "u_202" }.status)

        // Switch to unauthorized email -> Admin Panel must lock & reject coin generation
        vm.switchDemoAccountEmail("hacker@evil.com")
        assertFalse(vm.uiState.value.isAuthorizedAdmin)
        vm.adminGenerateOrDeductCoins("u_201", 99999, isDeduct = false, note = "Unauthorized attempt")
        assertEquals(afterGen, vm.uiState.value.managedUsers.first { it.id == "u_201" }.coins)

        // Switch back to authorized email
        vm.switchDemoAccountEmail(AdminSecurityConfig.AUTHORIZED_ADMIN_EMAIL)
        assertTrue(vm.uiState.value.isAuthorizedAdmin)
    }

    @Test
    fun `high speed neon strike grants accelerated coin rewards`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = ZeinaViewModel(app)

        val before = vm.uiState.value.currentUser.coins
        vm.finishNeonStrikeMatch(500)
        assertEquals(before + 100, vm.uiState.value.currentUser.coins)
        assertEquals(500, vm.uiState.value.currentUser.neonHighScore)
    }
}
