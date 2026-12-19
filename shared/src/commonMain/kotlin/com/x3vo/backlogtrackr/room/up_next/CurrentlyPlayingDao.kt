package com.x3vo.backlogtrackr.room.up_next

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CurrentlyPlayingDao {

    //get games in currently playing list with details
    @Transaction
    @Query("SELECT * FROM CurrentlyPlayingTable ORDER BY position ASC")
    fun getCurrentlyPlayingGames(): Flow<List<CurrentlyPlayingGameWithDetails>>

    //get the count of games in the currently playing list
    @Query("SELECT COUNT(*) FROM CurrentlyPlayingTable")
    suspend fun getGameCount(): Int

    //get the position of where the game is in the currently playing list
    @Query("SELECT position FROM CurrentlyPlayingTable WHERE gameId = :gameId")
    suspend fun getPositionForGame(gameId: Long): Int?


    //insert and delete functions
    @Insert
    suspend fun insertGame(game: CurrentlyPlayingEntity)

    @Query("DELETE FROM CurrentlyPlayingTable WHERE gameId = :gameId")
    suspend fun deleteGame(gameId: Long)


    //helper queries to fix the positions for insertion removal and updates
    @Query("UPDATE CurrentlyPlayingTable SET position = position + 1 WHERE position >= :insertPosition")
    suspend fun shiftPositionsBeforeInsert(insertPosition: Int)

    @Query("UPDATE CurrentlyPlayingTable SET position = position - 1 WHERE position > :removedPosition")
    suspend fun shiftPositionsAfterDelete(removedPosition: Int)

    // Moving down opens a gap at the end of the range.
    @Query("""
        UPDATE CurrentlyPlayingTable SET position = position - 1
        WHERE position > :oldPosition AND position <= :newPosition
    """)
    suspend fun shiftGamesUp(oldPosition: Int, newPosition: Int)

    // Moving up opens a gap at the start of the range.
    @Query("""
        UPDATE CurrentlyPlayingTable SET position = position + 1
        WHERE position >= :newPosition AND position < :oldPosition
    """)
    suspend fun shiftGamesDown(oldPosition: Int, newPosition: Int)

    @Query("UPDATE CurrentlyPlayingTable SET position = :position WHERE gameId = :gameId")
    suspend fun updateGamePosition(gameId: Long, position: Int)


    //add utility
    @Transaction
    suspend fun addGame(gameId: Long, position: Int? = null): Boolean {
        // if the position already exists in the table so we shouldn't add again
        if (getPositionForGame(gameId) != null) return false

        //get the current count in the database
        val count = getGameCount()

        //make sure the position is valid if beyond current size like in a drag and drop, then use last position
        val index = position?.coerceIn(0, count) ?: count
        //if the  position is in the middle of the list update the positions of the games that come after the insertion
        if (index < count) shiftPositionsBeforeInsert(index)
        //insert the game at the specified index
        insertGame(CurrentlyPlayingEntity(gameId, index))
        return true
    }

    //remove utility
    @Transaction
    suspend fun removeGame(gameId: Long): Int? {
        //if the position for the game is not in the list anymore its already been deleted
        val position = getPositionForGame(gameId) ?: return null
        deleteGame(gameId)
        //update the positions of the games after the deleted one
        shiftPositionsAfterDelete(position)
        //return the position for usage in the calling function
        return position
    }

    @Transaction
    suspend fun moveGame(gameId: Long, oldPosition: Int, newPosition: Int) {
        // Ignore a stale drop if the game moved or left the list during the drag.
        if (getPositionForGame(gameId) != oldPosition) return
        val destination = newPosition.coerceIn(0, getGameCount() - 1)
        if (oldPosition == destination) return

        if (oldPosition < destination) {
            shiftGamesUp(oldPosition, destination)
        } else {
            shiftGamesDown(oldPosition, destination)
        }
        updateGamePosition(gameId, destination)
    }
}
