package com.x3vo.backlogtrackr.room

import androidx.room3.withWriteTransaction
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.domain.model.RatedGameModel
import com.x3vo.backlogtrackr.room.LibraryGame.GamePcStoreCrossRef
import com.x3vo.backlogtrackr.room.LibraryGame.GamePlatformCrossRef
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameEntity
import com.x3vo.backlogtrackr.room.LibraryGame.toModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.DefaultGameProgress
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameProgressModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PCStoreModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.pcstores.PCStoreEntity
import com.x3vo.backlogtrackr.room.game_attribute_settings.platforms.PlatformEntity
import com.x3vo.backlogtrackr.room.notes.GameNotesEntity
import com.x3vo.backlogtrackr.room.ratings.GameRatingEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

class BacklogTrackrDBRepository(
    private val database: BacklogTrackrDatabase
) {

    //Dao Definitions
    private val platformDao = database.getPlatformDao()
    private val pcStoreDAO = database.getPCStoreDAO()
    private val libraryGameDao = database.getLibraryGameDao()
    private val currentlyPlayingDao = database.getCurrentlyPlayingDao()
    private val queueDao = database.getQueueDao()
    private val gameRatingDao = database.getGameRatingDao()
    private val gameNotesDao = database.getGameNotesDao()

    //platform utilities
    val customPlatformsFlow: Flow<Set<PlatformModel>> = platformDao.getPlatformsFlow()
        .map { entities ->
            entities.map {
                PlatformModel(
                    platformName = it.platformName
                )
            }.toSet()
        }

    suspend fun resetPlatforms() {
        platformDao.deleteAllPlatforms()
    }

    suspend fun addPlatform(platformName: String)  {
        val newEntity = PlatformEntity(
            platformName = platformName
        )
        platformDao.addPlatform(newEntity)
    }

    suspend fun deletePlatform(platformName: String)  {
        platformDao.deletePlatform(platformName)
    }

    //store utilities
    val customPCStoresFlow: Flow<Set<PCStoreModel>> = pcStoreDAO.getPCStoresFlow()
        .map { entities ->
            entities.map {
                PCStoreModel(
                    pcStoreName = it.pcStoreName
                )
            }.toSet()
        }

    suspend fun resetPCStores() {
        pcStoreDAO.deleteAllPCStores()
    }

    suspend fun addPCStore(storeName: String) {
        val newEntity = PCStoreEntity(
            pcStoreName = storeName
        )
        pcStoreDAO.addPCStore(newEntity)
    }

    suspend fun deletePCStore(storeName: String) {
        pcStoreDAO.deletePCStore(storeName)
    }

    //Game Rating Functions
    val ratedGamesFlow: Flow<List<RatedGameModel>> = gameRatingDao.getRatedGames()

    suspend fun getGameRating(gameId: Long): Int? = gameRatingDao.getGameRating(gameId)

    suspend fun saveGameRating(gameId: Long, rating: Int) {
        val ratedAt = Clock.System.now().toEpochMilliseconds()
        val gameRating = GameRatingEntity(gameId, rating, ratedAt)
        gameRatingDao.saveGameRating(gameRating)
    }

    suspend fun deleteGameRating(gameId: Long) {
        gameRatingDao.deleteGameRating(gameId)
    }

    //Game Notes Functions
    suspend fun getGameNotes(gameId: Long): String? = gameNotesDao.getGameNotes(gameId)

    suspend fun saveGameNotes(gameId: Long, notes: String) {
        if (notes.isBlank()) {
            deleteGameNotes(gameId)
        } else {
            gameNotesDao.saveGameNotes(GameNotesEntity(gameId, notes))
        }
    }

    suspend fun deleteGameNotes(gameId: Long) {
        gameNotesDao.deleteGameNotes(gameId)
    }

    //Library Game Functions


    //variable stores name of in progress state for use in the rest of the file
    private val inProgress = DefaultGameProgress.IN_PROGRESS.progressName

    //get one library game
    suspend fun getLibraryGame(id: Long): LibraryGameDetailModel =
        libraryGameDao.getLibraryGameDetails(id).toModel()

    //get all library games
    val allLibraryGamesFlow = libraryGameDao.getAllLibraryGameDetails()
        .map { games -> games.map { it.toModel() } }

    suspend fun addLibraryGame(
        game: LibraryGameEntity,
        platforms: List<String>,
        stores: List<String>
    ): Boolean = database.withWriteTransaction {
        if (libraryGameDao.checkIfGameExistsInLibrary(game.gameId)) return@withWriteTransaction false

        libraryGameDao.addLibraryGame(
            game,
            platforms.map { GamePlatformCrossRef(game.gameId, it) },
            stores.map { GamePcStoreCrossRef(game.gameId, it) }
        )
        if (game.gameProgress == inProgress) {
            currentlyPlayingDao.addGame(game.gameId)
        }
        true
    }

    suspend fun editLibraryGame(
        gameId: Long,
        newOwnershipState: Boolean,
        newProgressState: GameProgressModel,
        newPlatforms: List<PlatformModel>,
        newStores: List<PCStoreModel>,
        newRating: Int?,
        isQueued: Boolean,
        newNotes: String? = null
    ): Boolean = database.withWriteTransaction {
        if (!libraryGameDao.checkIfGameExistsInLibrary(gameId)) return@withWriteTransaction false

        libraryGameDao.editLibraryGame(
            gameId = gameId,
            newOwnershipState = newOwnershipState,
            newProgressState = newProgressState.progressName,
            newPlatforms = newPlatforms.map { GamePlatformCrossRef(gameId, platformName = it.platformName) },
            newStores = newStores.map { GamePcStoreCrossRef(gameId, pcStoreName = it.pcStoreName) }
        )

        if (newNotes != null && newNotes != getGameNotes(gameId).orEmpty()) {
            saveGameNotes(gameId, newNotes)
        }

        if (newRating != getGameRating(gameId)) {
            if (newRating == null) {
                deleteGameRating(gameId)
            } else {
                saveGameRating(gameId, newRating)
            }
        }

        if (newProgressState.progressName == inProgress) {
            queueDao.removeGame(gameId)
            currentlyPlayingDao.addGame(gameId)
        } else {
            currentlyPlayingDao.removeGame(gameId)
            if (isQueued) {
                queueDao.addGame(gameId)
            } else {
                queueDao.removeGame(gameId)
            }
        }
        true
    }

    suspend fun deleteLibraryGame(gameId: Long) = database.withWriteTransaction {
        // Close any gaps in the ordering before the foreign key cascade removes the rows.
        currentlyPlayingDao.removeGame(gameId)
        queueDao.removeGame(gameId)
        libraryGameDao.deleteLibraryGame(id = gameId)
    }

    val hasLibraryGames = libraryGameDao.hasLibraryGames()

    //Currently Playing Games
    val currentlyPlayingGames = currentlyPlayingDao.getCurrentlyPlayingGames()
        .map { games -> games.map { it.gameDetails.toModel() } }

    suspend fun moveCurrentlyPlayingGame(gameId: Long, oldPosition: Int, newPosition: Int) =
        currentlyPlayingDao.moveGame(gameId, oldPosition, newPosition)


    //Queued Games
    val queueGames = queueDao.getQueueGames()
        .map { games -> games.map { it.gameDetails.toModel() } }

    fun isQueued(gameId: Long) = queueDao.isQueued(gameId)

    suspend fun addToQueue(gameId: Long, position: Int? = null) = database.withWriteTransaction {
        val progress = libraryGameDao.getProgress(gameId) ?: return@withWriteTransaction false
        if (progress == inProgress || currentlyPlayingDao.getPositionForGame(gameId) != null) return@withWriteTransaction false
        queueDao.addGame(gameId, position)
    }

    suspend fun removeFromQueue(gameId: Long): Int? = queueDao.removeGame(gameId)

    suspend fun moveQueueGame(gameId: Long, oldPosition: Int, newPosition: Int) =
        queueDao.moveGame(gameId, oldPosition, newPosition)



    //Random game added to queue

    val canAddRandom = queueDao.canAddRandom(inProgress)

    suspend fun addRandomQueueGame(): String? = database.withWriteTransaction {
        val game = queueDao.getRandomGame(inProgress) ?: return@withWriteTransaction null
        queueDao.addGame(game.gameId)
        game.name
    }

    //shuffle queue

    suspend fun shuffleQueue() = database.withWriteTransaction {
        val ids = queueDao.getQueueIds()
        if (ids.size < 2) return@withWriteTransaction
        val shuffled = ids.toMutableList()
        do {
            shuffled.shuffle()
        } while (shuffled == ids)
        queueDao.applyShuffledOrder(shuffled)
    }

    // Transfers update both tables and library progress in one transaction.

    suspend fun moveFromQueueToCurrentlyPlaying(gameId: Long, position: Int): Boolean =
        database.withWriteTransaction {
            queueDao.removeGame(gameId) ?: return@withWriteTransaction false

            currentlyPlayingDao.addGame(gameId, position)
            libraryGameDao.editProgressState(inProgress, gameId)
            true
        }

    suspend fun moveFromCurrentlyPlayingToQueue(gameId: Long, position: Int): Boolean =
        database.withWriteTransaction {
            currentlyPlayingDao.removeGame(gameId) ?: return@withWriteTransaction false

            queueDao.addGame(gameId, position)
            val paused = DefaultGameProgress.PAUSED.progressName
            libraryGameDao.editProgressState(paused, gameId)
            true
        }
}
