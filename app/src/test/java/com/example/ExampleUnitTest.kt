package com.example

import com.example.data.ZeinaSeedData
import com.example.model.StoreItemType
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun seedData_hasSixRoomsAndEighteenBots() {
        val rooms = ZeinaSeedData.createInitialRooms()
        assertEquals(6, rooms.size)
        rooms.forEach { room ->
            val bots = room.seats.mapNotNull { it.occupant }.filter { it.isBot }
            assertEquals("Room ${room.id} must have 3 active bots", 3, bots.size)
        }
    }

    @Test
    fun storeItems_firstEntryEffectIsFreeStarter() {
        val firstEntry = ZeinaSeedData.initialStoreItems.first { it.type == StoreItemType.ENTRY_3D }
        assertTrue(firstEntry.isFreeStarter)
        assertTrue(firstEntry.isOwned)
        assertEquals(0, firstEntry.priceCoins)
    }
}
