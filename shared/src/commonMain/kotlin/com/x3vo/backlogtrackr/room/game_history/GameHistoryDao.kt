package com.x3vo.backlogtrackr.room.game_history

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface GameHistoryDao {

    @Insert
    suspend fun insertGameHistory(history: GameHistoryEntity): Long

    @Insert
    suspend fun insertGameHistoryChanges(changes: List<GameHistoryChangeEntity>)

    @Transaction
    @Query("SELECT * FROM GameHistory WHERE gameId = :gameId ORDER BY timestamp DESC, historyId DESC")
    fun getGameHistory(gameId: Long): Flow<List<GameHistoryWithChanges>>
}
