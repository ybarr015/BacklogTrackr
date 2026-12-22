package com.x3vo.backlogtrackr.room.game_history

import androidx.room3.withWriteTransaction
import com.x3vo.backlogtrackr.domain.model.GameHistoryModel
import com.x3vo.backlogtrackr.room.BacklogTrackrDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

class GameHistoryRepository(
    private val database: BacklogTrackrDatabase
) {
    private val gameHistoryDao = database.getGameHistoryDao()

    suspend fun saveQueueTransfer(
        gameId: Long,
        previousProgress: String,
        newProgress: String,
        queueChange: GameHistoryChangeType
    ) {
        val changes = buildList {
            if (previousProgress != newProgress) {
                add(
                    GameHistoryChange(
                        changeType = GameHistoryChangeType.PROGRESS_CHANGED,
                        previousValue = previousProgress,
                        newValue = newProgress
                    )
                )
            }
            add(GameHistoryChange(queueChange))
        }
        saveGameHistory(gameId, changes)
    }

    suspend fun saveGameHistory(gameId: Long, changes: List<GameHistoryChange>) {
        if (changes.isEmpty()) return

        database.withWriteTransaction {
            val history = GameHistoryEntity(
                gameId = gameId,
                timestamp = Clock.System.now().toEpochMilliseconds()
            )
            val historyId = gameHistoryDao.insertGameHistory(history)
            val historyChanges = changes.map { change ->
                GameHistoryChangeEntity(
                    historyId = historyId,
                    changeType = change.changeType,
                    previousValue = change.previousValue,
                    newValue = change.newValue
                )
            }
            gameHistoryDao.insertGameHistoryChanges(historyChanges)
        }
    }

    fun getGameHistory(gameId: Long): Flow<List<GameHistoryModel>> =
        gameHistoryDao.getGameHistory(gameId).map { entries ->
            val timeZone = TimeZone.currentSystemDefault()
            entries.map { it.toModel(timeZone) }
        }
}

private val historyDateFormat = LocalDate.Format {
    monthName(MonthNames.ENGLISH_FULL)
    char(' ')
    day(Padding.NONE)
    chars(", ")
    year()
}

private val historyTimeFormat = LocalTime.Format {
    amPmHour(Padding.NONE)
    char(':')
    minute()
    char(' ')
    amPmMarker("AM", "PM")
}

internal fun GameHistoryWithChanges.toModel(timeZone: TimeZone): GameHistoryModel {
    val localTime = Instant.fromEpochMilliseconds(history.timestamp).toLocalDateTime(timeZone)
    return GameHistoryModel(
        historyId = history.historyId,
        formattedDate = historyDateFormat.format(localTime.date),
        formattedTime = historyTimeFormat.format(localTime.time),
        changes = changes.sortedBy { it.changeId }.map { it.description() }
    )
}

private fun GameHistoryChangeEntity.description(): String {
    return when (changeType) {
        GameHistoryChangeType.GAME_ADDED -> "Added game to library."
        GameHistoryChangeType.PROGRESS_CHANGED -> "Changed progress to $newValue."
        GameHistoryChangeType.OWNERSHIP_CHANGED -> {
            val ownership = if (newValue.toBoolean()) "Owned" else "Wishlist"
            "Updated ownership to $ownership."
        }
        GameHistoryChangeType.PLATFORM_ADDED -> "Added $newValue as a platform."
        GameHistoryChangeType.PLATFORM_REMOVED -> "Removed $previousValue as a platform."
        GameHistoryChangeType.PC_STORE_ADDED -> "Added $newValue as a PC store."
        GameHistoryChangeType.PC_STORE_REMOVED -> "Removed $previousValue as a PC store."
        GameHistoryChangeType.RATING_ADDED -> "Rated the game $newValue/10."
        GameHistoryChangeType.RATING_CHANGED -> "Updated rating to $newValue/10."
        GameHistoryChangeType.RATING_REMOVED -> "Removed rating."
        GameHistoryChangeType.NOTES_ADDED -> "Added notes."
        GameHistoryChangeType.NOTES_UPDATED -> "Updated notes."
        GameHistoryChangeType.NOTES_REMOVED -> "Removed notes."
        GameHistoryChangeType.QUEUE_ADDED -> "Added game to queue."
        GameHistoryChangeType.QUEUE_REMOVED -> "Removed game from queue."
    }
}
