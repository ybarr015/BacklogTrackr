package com.x3vo.backlogtrackr.room

import androidx.room3.withWriteTransaction
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.domain.model.LibraryGameSelections
import com.x3vo.backlogtrackr.domain.model.RatedGameModel
import com.x3vo.backlogtrackr.room.LibraryGame.GamePcStoreCrossRef
import com.x3vo.backlogtrackr.room.LibraryGame.GamePlatformCrossRef
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameEntity
import com.x3vo.backlogtrackr.room.LibraryGame.toModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.DefaultGameProgress
import com.x3vo.backlogtrackr.room.game_attribute_settings.PCStoreModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.pcstores.PCStoreEntity
import com.x3vo.backlogtrackr.room.game_attribute_settings.platforms.PlatformEntity
import com.x3vo.backlogtrackr.room.game_history.GameHistoryChange
import com.x3vo.backlogtrackr.room.game_history.GameHistoryChangeType
import com.x3vo.backlogtrackr.room.game_history.GameHistoryRepository
import com.x3vo.backlogtrackr.room.game_history.getGameHistoryChanges
import com.x3vo.backlogtrackr.room.notes.GameNotesEntity
import com.x3vo.backlogtrackr.room.ratings.GameRatingEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

class BacklogTrackrDBRepository(
    private val database: BacklogTrackrDatabase,
    private val gameHistoryRepository: GameHistoryRepository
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
        gameHistoryRepository.saveGameHistory(
            gameId = game.gameId,
            changes = listOf(GameHistoryChange(GameHistoryChangeType.GAME_ADDED))
        )
        true
    }

    suspend fun getLibraryGameSelections(game: LibraryGameDetailModel) = LibraryGameSelections(
        isOwned = game.isOwned,
        platforms = game.platforms,
        stores = game.pcStores,
        progress = game.progressOption,
        rating = getGameRating(game.gameId),
        notes = getGameNotes(game.gameId).orEmpty(),
        isQueued = queueDao.getPositionForGame(game.gameId) != null
    )

    suspend fun editLibraryGame(
        gameId: Long,
        selections: LibraryGameSelections
    ): Boolean = database.withWriteTransaction {
        if (!libraryGameDao.checkIfGameExistsInLibrary(gameId)) return@withWriteTransaction false

        val saved = getLibraryGameSelections(getLibraryGame(gameId))
        val changes = getGameHistoryChanges(saved, selections)
        if (changes.isEmpty()) return@withWriteTransaction true

        libraryGameDao.editLibraryGame(
            gameId = gameId,
            newOwnershipState = selections.isOwned,
            newProgressState = selections.progress.progressName,
            newPlatforms = selections.platforms.map { GamePlatformCrossRef(gameId, it.platformName) },
            newStores = selections.stores.map { GamePcStoreCrossRef(gameId, it.pcStoreName) }
        )

        if (selections.notes != saved.notes) {
            saveGameNotes(gameId, selections.notes)
        }

        if (selections.rating != saved.rating) {
            if (selections.rating == null) {
                deleteGameRating(gameId)
            } else {
                saveGameRating(gameId, selections.rating)
            }
        }

        if (selections.progress.progressName == inProgress) {
            queueDao.removeGame(gameId)
            currentlyPlayingDao.addGame(gameId)
        } else {
            currentlyPlayingDao.removeGame(gameId)
            if (selections.isQueued) {
                queueDao.addGame(gameId)
            } else {
                queueDao.removeGame(gameId)
            }
        }
        gameHistoryRepository.saveGameHistory(gameId, changes)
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
        if (!queueDao.addGame(gameId, position)) return@withWriteTransaction false

        gameHistoryRepository.saveGameHistory(
            gameId = gameId,
            changes = listOf(GameHistoryChange(GameHistoryChangeType.QUEUE_ADDED))
        )
        true
    }

    suspend fun removeFromQueue(gameId: Long): Int? = database.withWriteTransaction {
        val removedPosition = queueDao.removeGame(gameId) ?: return@withWriteTransaction null
        gameHistoryRepository.saveGameHistory(
            gameId = gameId,
            changes = listOf(GameHistoryChange(GameHistoryChangeType.QUEUE_REMOVED))
        )
        removedPosition
    }

    suspend fun moveQueueGame(gameId: Long, oldPosition: Int, newPosition: Int) =
        queueDao.moveGame(gameId, oldPosition, newPosition)



    //Random game added to queue

    val canAddRandom = queueDao.canAddRandom(inProgress)

    suspend fun addRandomQueueGame(): String? = database.withWriteTransaction {
        val game = queueDao.getRandomGame(inProgress) ?: return@withWriteTransaction null
        if (addToQueue(game.gameId)) game.name else null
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
            val previousProgress = libraryGameDao.getProgress(gameId) ?: return@withWriteTransaction false
            if (currentlyPlayingDao.getPositionForGame(gameId) != null) return@withWriteTransaction false
            queueDao.removeGame(gameId) ?: return@withWriteTransaction false

            currentlyPlayingDao.addGame(gameId, position)
            libraryGameDao.editProgressState(inProgress, gameId)
            gameHistoryRepository.saveQueueTransfer(
                gameId = gameId,
                previousProgress = previousProgress,
                newProgress = inProgress,
                queueChange = GameHistoryChangeType.QUEUE_REMOVED
            )
            true
        }

    suspend fun moveFromCurrentlyPlayingToQueue(gameId: Long, position: Int): Boolean =
        database.withWriteTransaction {
            val previousProgress = libraryGameDao.getProgress(gameId) ?: return@withWriteTransaction false
            if (queueDao.getPositionForGame(gameId) != null) return@withWriteTransaction false
            currentlyPlayingDao.removeGame(gameId) ?: return@withWriteTransaction false

            queueDao.addGame(gameId, position)
            val paused = DefaultGameProgress.PAUSED.progressName
            libraryGameDao.editProgressState(paused, gameId)
            gameHistoryRepository.saveQueueTransfer(
                gameId = gameId,
                previousProgress = previousProgress,
                newProgress = paused,
                queueChange = GameHistoryChangeType.QUEUE_ADDED
            )
            true
        }
}
