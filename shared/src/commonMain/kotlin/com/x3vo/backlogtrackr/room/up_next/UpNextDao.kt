package com.x3vo.backlogtrackr.room.up_next

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UpNextDao {

    //need a read to get the list of games from the table
    @Transaction
    @Query("SELECT * FROM UpNextTable ORDER BY position ASC")
    fun getUpNextGames(): Flow<List<UpNextGameWithDetails>>

    @Query("SELECT EXISTS(SELECT 1 FROM LibraryGames)")
    fun hasLibraryGames(): Flow<Boolean>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM LibraryGames
            WHERE gameProgress != :inProgress
              AND gameId NOT IN (SELECT gameId FROM UpNextTable)
        )
    """)
    fun canAddRandom(inProgress: String): Flow<Boolean>

    @Query("""
        SELECT * FROM LibraryGames
        WHERE gameProgress != :inProgress
          AND gameId NOT IN (SELECT gameId FROM UpNextTable)
        ORDER BY RANDOM()
        LIMIT 1
    """)
    suspend fun getRandomGame(inProgress: String): LibraryGameEntity?

    @Transaction
    suspend fun addRandomGame(inProgress: String): String? {
        val game = getRandomGame(inProgress) ?: return null
        markInProgress(game.gameId, inProgress)
        addUpNextGame(game.gameId)
        return game.name
    }

    @Query("UPDATE LibraryGames SET gameProgress = :inProgress WHERE gameId = :gameId")
    suspend fun markInProgress(gameId: Long, inProgress: String)

    //get a count of all items in the list
    @Query("SELECT COUNT(*) FROM UpNextTable")
    suspend fun getUpNextCount():Int

    //get position of a game
    @Query("SELECT position from UpNextTable WHERE gameId = :gameId")
    suspend fun getPositionForGame(gameId: Long): Int?

    //Need a create to add a game into up next if progress is in progress, should be added at the end
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUpNextGame(game: UpNextEntity)

    //need a delete to remove a game from up next if the progress is moved away from in progress
    @Query("DELETE FROM UpNextTable WHERE gameId = :gameId")
    suspend fun deleteUpNextGame(gameId: Long)

    //need a update to change position if the list is reordered in ui.
    @Upsert
    suspend fun upsertGames(newUpNextOrder: List<UpNextEntity>)

    //after deletion update the order numbers from the remaining items
    @Query("UPDATE UpNextTable set position = position - 1 WHERE position > :removedPosition")
    suspend fun shiftPositionsAfterDelete(removedPosition:Int)

    @Transaction
    suspend fun addUpNextGame(gameId:Long) {
        //if the game was already added don't do anything
        if(getPositionForGame(gameId) != null) return

        val nextPosition = getUpNextCount()
        insertUpNextGame(UpNextEntity(gameId = gameId, position = nextPosition))
    }

    @Transaction
    suspend fun removeUpNextGame(gameId: Long) {
        //if the game was already removed dont do anything
        val position = getPositionForGame(gameId) ?: return
        deleteUpNextGame(gameId)
        shiftPositionsAfterDelete(position)
    }

    @Transaction
    suspend fun updatePositions(newGameList: List<Long>) {
        val updatedList = newGameList.mapIndexed { index, gameId ->
            UpNextEntity(gameId = gameId , position = index)
        }
        upsertGames(updatedList)
    }

}