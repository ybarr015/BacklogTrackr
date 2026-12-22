package com.x3vo.backlogtrackr.room.notes

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert

@Dao
interface GameNotesDao {

    @Query("SELECT notes FROM GameNotes WHERE gameId = :gameId")
    suspend fun getGameNotes(gameId: Long): String?

    @Upsert
    suspend fun saveGameNotes(gameNotes: GameNotesEntity)

    @Query("DELETE FROM GameNotes WHERE gameId = :gameId")
    suspend fun deleteGameNotes(gameId: Long)
}
