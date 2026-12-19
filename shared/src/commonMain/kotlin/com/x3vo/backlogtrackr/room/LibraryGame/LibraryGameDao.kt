package com.x3vo.backlogtrackr.room.LibraryGame

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryGameDao {
    //checks if the library has games at all
    @Query("SELECT EXISTS(SELECT 1 FROM LibraryGames)")
    fun hasLibraryGames(): Flow<Boolean>

    //gets the progress of the game selected
    @Query("SELECT gameProgress FROM LibraryGames WHERE gameId = :gameId")
    suspend fun getProgress(gameId: Long): String?

    //get one library game details
    @Transaction
    @Query("SELECT * FROM LibraryGames WHERE gameId = :id")
    suspend fun getLibraryGameDetails(id: Long): GameWithDetails

    //get all stored library game details
    @Transaction
    @Query("SELECT * FROM LibraryGames")
    fun getAllLibraryGameDetails(): Flow<List<GameWithDetails>>

    //add a library game
    @Transaction
    suspend fun addLibraryGame(
        game:LibraryGameEntity,
        platforms: List<GamePlatformCrossRef>,
        stores: List<GamePcStoreCrossRef>
    ) {
        insertLibraryGame(game)


        insertPlatformsForGame(platforms)


        insertStoresForGame(stores)

    }

    //insert functions for game, platforms, and stores

    @Upsert
    suspend fun insertLibraryGame(game: LibraryGameEntity)

    @Insert
    suspend fun insertPlatformsForGame(platforms: List<GamePlatformCrossRef>)

    @Insert
    suspend fun insertStoresForGame(stores: List<GamePcStoreCrossRef>)

    //modify the library game
    @Transaction
    suspend fun editLibraryGame(
        gameId: Long,
        newOwnershipState: Boolean,
        newProgressState: String,
        newPlatforms: List<GamePlatformCrossRef>,
        newStores: List<GamePcStoreCrossRef>
    ) {

        deletePlatforms(gameId)
        deletePcStores(gameId)

        editOwnership(newOwnershipState,gameId)
        editProgressState(newProgressState,gameId)

        insertPlatformsForGame(newPlatforms)
        insertStoresForGame(newStores)
    }

    //edit and delete operations
    @Query("UPDATE LibraryGames set isOwned = :updatedValue WHERE gameId = :gameId ")
    suspend fun editOwnership(updatedValue: Boolean, gameId: Long)

    @Query("UPDATE LibraryGames set gameProgress = :updatedValue WHERE gameId = :gameId ")
    suspend fun editProgressState(updatedValue: String, gameId: Long)

    @Query("DELETE FROM game_platform_cross_ref WHERE gameId = :gameId ")
    suspend fun deletePlatforms(gameId: Long)

    @Query("DELETE FROM game_pc_store_cross_ref WHERE gameId = :gameId ")
    suspend fun deletePcStores(gameId: Long)

    @Query("DELETE FROM LibraryGames WHERE gameId = :id")
    suspend fun deleteLibraryGame(id: Long)

    //check if the game is in the database
    @Query("SELECT EXISTS(SELECT 1 FROM LibraryGames WHERE gameId = :gameId)")
    suspend fun checkIfGameExistsInLibrary(gameId: Long): Boolean
}