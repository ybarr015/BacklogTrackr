package com.x3vo.backlogtrackr.room.ratings

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.x3vo.backlogtrackr.domain.model.RatedGameModel
import kotlinx.coroutines.flow.Flow

@Dao
interface GameRatingDao {

    @Query("""
        SELECT games.gameId, games.name, games.coverUrl, ratings.rating, ratings.ratedAt
        FROM GameRatings AS ratings
        INNER JOIN LibraryGames AS games ON games.gameId = ratings.gameId
    """)
    fun getRatedGames(): Flow<List<RatedGameModel>>


    @Query("SELECT rating FROM GameRatings WHERE gameId = :gameId")
    suspend fun getGameRating(gameId: Long): Int?

    @Upsert
    suspend fun saveGameRating(gameRating: GameRatingEntity)

    @Query("DELETE FROM GameRatings WHERE gameId = :gameId")
    suspend fun deleteGameRating(gameId: Long)
}
