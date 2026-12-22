package com.x3vo.backlogtrackr.room.game_history

import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class GameHistoryModelTest {

    @Test
    fun formatsGroupedChangesInSavedOrderAndLocalTime() {
        val history = GameHistoryEntity(
            historyId = 1,
            gameId = 101,
            timestamp = Instant.parse("2027-01-05T00:05:00Z").toEpochMilliseconds()
        )
        val rating = GameHistoryChangeEntity(
            changeId = 2,
            historyId = 1,
            changeType = GameHistoryChangeType.RATING_CHANGED,
            previousValue = "5",
            newValue = "9"
        )
        val progress = GameHistoryChangeEntity(
            changeId = 1,
            historyId = 1,
            changeType = GameHistoryChangeType.PROGRESS_CHANGED,
            previousValue = "In Progress",
            newValue = "Finished"
        )
        val entry = GameHistoryWithChanges(history, listOf(rating, progress))
        val model = entry.toModel(TimeZone.of("UTC-08:00"))

        assertEquals("January 4, 2027", model.formattedDate)
        assertEquals("4:05 PM", model.formattedTime)
        assertEquals("12:05 AM", entry.toModel(TimeZone.UTC).formattedTime)
        assertEquals(
            listOf("Changed progress to Finished.", "Updated rating to 9/10."),
            model.changes
        )
    }
}
