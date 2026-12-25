package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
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
}
