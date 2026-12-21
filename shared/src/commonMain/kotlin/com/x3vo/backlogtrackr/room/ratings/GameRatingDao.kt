package com.x3vo.backlogtrackr.room.ratings

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert

@Dao
interface GameRatingDao {

    @Query("SELECT rating FROM GameRatings WHERE gameId = :gameId")
    suspend fun getGameRating(gameId: Long): Int?

    @Upsert
    suspend fun saveGameRating(gameRating: GameRatingEntity)

    @Query("DELETE FROM GameRatings WHERE gameId = :gameId")
    suspend fun deleteGameRating(gameId: Long)
}
