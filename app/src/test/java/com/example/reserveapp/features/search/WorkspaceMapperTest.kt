package com.example.reserveapp.features.search

import com.example.reserveapp.features.search.data.WorkspaceCategory
import com.example.reserveapp.features.search.data.workspaceFromValues
import com.example.reserveapp.features.search.presentation.hourlyPriceLabel
import org.junit.Assert.*
import org.junit.Test

class WorkspaceMapperTest {
    private val record = mapOf(
        "name" to "The Green Room", "category" to "meeting_room",
        "description" to "A bright meeting room.", "capacity" to 8L, "hourlyRate" to 12000L,
        "currency" to "JOD", "openingTime" to "08:00", "closingTime" to "18:00",
        "timeZone" to "Asia/Amman", "address" to "Abdoun, Amman",
        "imageUrls" to listOf("https://example.com/room.jpg"),
        "amenities" to listOf("Wi-Fi", "Projector"), "isActive" to true,
        "createdAt" to "2026-12-01T09:00:00Z",
    )

    @Test fun mapsFlatJsonIntoGroupedModelWithDatabaseKey() {
        val workspace = workspaceFromValues("workspace_001", record)
        assertEquals("workspace_001", workspace.id)
        assertEquals(8, workspace.schedule.capacity)
        assertEquals(listOf("Wi-Fi", "Projector"), workspace.promotionalInfo.amenities)
        assertEquals("Abdoun, Amman", workspace.promotionalInfo.address)
        assertEquals("2026-12-01T09:00:00Z", workspace.createdAt)
    }

    @Test fun supportsExistingConferenceRoomsAndMissingOptionalLists() {
        val workspace = workspaceFromValues("room", record - "amenities" - "imageUrls" + ("category" to "conference_room"))
        assertEquals(WorkspaceCategory.conference_room, workspace.category)
        assertTrue(workspace.promotionalInfo.amenities.isEmpty())
    }

    @Test fun priceUsesCurrencyFractionDigitsWithoutFloatingPointRounding() {
        assertEquals("12 JOD/hr", workspaceFromValues("room", record).hourlyPriceLabel())
        assertEquals("2.75 JOD/hr", workspaceFromValues("room", record + ("hourlyRate" to 2750L)).hourlyPriceLabel())
        assertEquals("12 USD/hr", workspaceFromValues("room", record + ("currency" to "USD") + ("hourlyRate" to 1200L)).hourlyPriceLabel())
    }

    @Test fun priceCapacityAndActiveChangesParticipateInEquality() {
        val original = workspaceFromValues("room", record)
        assertNotEquals(original, original.copy(schedule = original.schedule.copy(hourlyRate = 15000)))
        assertNotEquals(original, original.copy(schedule = original.schedule.copy(capacity = 10)))
        assertNotEquals(original, original.copy(isActive = false))
    }

    @Test fun malformedRecordsAreRejectedInsteadOfInventingData() {
        for (invalid in listOf(
            record + ("category" to "unknown"), record + ("capacity" to -1L),
            record + ("hourlyRate" to 2.5), record + ("hourlyRate" to -1L),
            record + ("name" to ""), record + ("amenities" to listOf(3L)),
            record + ("currency" to "invalid"),
        )) {
            assertThrows(RuntimeException::class.java) { workspaceFromValues("bad", invalid) }
        }
    }
}
