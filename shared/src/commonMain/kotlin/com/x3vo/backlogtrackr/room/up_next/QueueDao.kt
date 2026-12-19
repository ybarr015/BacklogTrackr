package com.x3vo.backlogtrackr.room.up_next

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QueueDao {

    //get queue games
    @Transaction
    @Query("SELECT * FROM QueueTable ORDER BY position ASC")
    fun getQueueGames(): Flow<List<QueueGameWithDetails>>


    //check if random can be pulled if it doesn't exist in either table yet
    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM LibraryGames
            WHERE gameProgress != :inProgress
              AND gameId NOT IN (SELECT gameId FROM CurrentlyPlayingTable)
              AND gameId NOT IN (SELECT gameId FROM QueueTable)
            LIMIT 1
        )
    """)
    fun canAddRandom(inProgress: String): Flow<Boolean>

    @Query("""
        SELECT * FROM LibraryGames
        WHERE gameProgress != :inProgress
          AND gameId NOT IN (SELECT gameId FROM CurrentlyPlayingTable)
          AND gameId NOT IN (SELECT gameId FROM QueueTable)
        ORDER BY RANDOM()
        LIMIT 1
    """)
    suspend fun getRandomGame(inProgress: String): LibraryGameEntity?

    //check if a game is queued
    @Query("SELECT EXISTS(SELECT 1 FROM QueueTable WHERE gameId = :gameId)")
    fun isQueued(gameId: Long): Flow<Boolean>


    //get the ids for games in the queue
    @Query("SELECT gameId FROM QueueTable ORDER BY position")
    suspend fun getQueueIds(): List<Long>

    //get count of games in the queue table
    @Query("SELECT COUNT(*) FROM QueueTable")
    suspend fun getGameCount(): Int

    //get the position for a game in the queue table
    @Query("SELECT position FROM QueueTable WHERE gameId = :gameId")
    suspend fun getPositionForGame(gameId: Long): Int?

    //insert and deletion functions
    @Insert
    suspend fun insertGame(game: QueueEntity)

    @Query("DELETE FROM QueueTable WHERE gameId = :gameId")
    suspend fun deleteGame(gameId: Long)

    //update positions function
    @Query("UPDATE QueueTable SET position = position + 1 WHERE position >= :insertPosition")
    suspend fun shiftPositionsBeforeInsert(insertPosition: Int)

    @Query("UPDATE QueueTable SET position = position - 1 WHERE position > :removedPosition")
    suspend fun shiftPositionsAfterDelete(removedPosition: Int)

    // Moving down opens a gap at the end of the range.
    @Query("""
        UPDATE QueueTable SET position = position - 1
        WHERE position > :oldPosition AND position <= :newPosition
    """)
    suspend fun shiftGamesUp(oldPosition: Int, newPosition: Int)

    // Moving up opens a gap at the start of the range.
    @Query("""
        UPDATE QueueTable SET position = position + 1
        WHERE position >= :newPosition AND position < :oldPosition
    """)
    suspend fun shiftGamesDown(oldPosition: Int, newPosition: Int)

    @Query("UPDATE QueueTable SET position = :position WHERE gameId = :gameId")
    suspend fun updateGamePosition(gameId: Long, position: Int)

    @Transaction
    suspend fun addGame(gameId: Long, position: Int? = null): Boolean {
        //check that the game isn't already added
        if (getPositionForGame(gameId) != null) return false

        val count = getGameCount()
        // Append by default. Undo may refer to a position beyond the current list.
        val index = position?.coerceIn(0, count) ?: count

        //shift positions and insert
        if (index < count) shiftPositionsBeforeInsert(index)
        insertGame(QueueEntity(gameId, index))
        return true
    }

    @Transaction
    suspend fun removeGame(gameId: Long): Int? {
        //check that the game wans't already removed
        val position = getPositionForGame(gameId) ?: return null
        //delete and update positions
        deleteGame(gameId)
        shiftPositionsAfterDelete(position)
        return position // return where the game was deleted from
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

    // Shuffle can move multiple games independently.
    @Transaction
    suspend fun applyShuffledOrder(gameIds: List<Long>) {
        //verify the ui and data base match and update games accordingly
        val current = getQueueIds()
        // A stale shuffle must not add, duplicate or remove games.
        if (gameIds.size != current.size || gameIds.toSet() != current.toSet()) return

        gameIds.forEachIndexed { position, gameId ->
            if (current[position] != gameId) updateGamePosition(gameId, position)
        }
    }
}
