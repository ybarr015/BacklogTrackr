package com.x3vo.backlogtrackr.room

import androidx.room3.withWriteTransaction
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.room.LibraryGame.GamePcStoreCrossRef
import com.x3vo.backlogtrackr.room.LibraryGame.GamePlatformCrossRef
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameEntity
import com.x3vo.backlogtrackr.room.game_attribute_settings.DefaultGameProgress
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameProgressModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PCStoreModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.gameprogress.GameProgressOptionEntity
import com.x3vo.backlogtrackr.room.game_attribute_settings.pcstores.PCStoreEntity
import com.x3vo.backlogtrackr.room.game_attribute_settings.platforms.PlatformEntity
import com.x3vo.backlogtrackr.room.game_attribute_settings.toGameProgressModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.Long
import kotlin.collections.map

class BacklogTrackrDBRepository(
    private val database: BacklogTrackrDatabase
) {
    private val platformDao = database.getPlatformDao()
    private val pcStoreDAO = database.getPCStoreDAO()
    private val gameProgressOptionsDao = database.getGameProgressOptionsDao()
    private val libraryGameDao = database.getLibraryGameDao()
    private val upNextDao = database.getUpNextDao()
    //platforms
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

    //stores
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

    //gameprogress
    val customGameProgressOptionsFlow: Flow<Set<GameProgressModel>> = gameProgressOptionsDao.getGameProgressOptionsFlow()
        .map { entities ->
            entities.map {
                GameProgressModel(
                    progressName = it.progressOption
                )
            }.toSet()
        }

    suspend fun resetGameProgressOptions() {
        gameProgressOptionsDao.deleteAllGameProgressOptions()
    }

    suspend fun addGameProgressOption(progressOption: String) {
        val newEntity = GameProgressOptionEntity(
            progressOption = progressOption
        )
        gameProgressOptionsDao.addGameProgressOption(newEntity)
    }

    suspend fun deleteGameProgressOption(progressOption: String) {
        gameProgressOptionsDao.deleteGameProgressOption(progressOption)
    }

    //library game dao
    suspend fun getLibraryGame(id: Long): LibraryGameDetailModel =
        libraryGameDao.getLibraryGameDetails(id).let {
            LibraryGameDetailModel(
                gameId = it.gameData.gameId,
                name = it.gameData.name,
                coverUrl = it.gameData.coverUrl,
                timeToBeat = it.gameData.timeToBeat,
                summary = it.gameData.summary,
                isOwned = it.gameData.isOwned,
                progressOption = GameProgressModel(it.gameData.gameProgress),
                platforms = it.platforms.map { platformEntity ->  PlatformModel(platformEntity.platformName) }.toSet(),
                pcStores = it.pcStores.map { pcStoreEntity ->  PCStoreModel(pcStoreEntity.pcStoreName) }.toSet(),
                addedAt = it.gameData.addedAt
            )
        }

    val  allLibraryGamesFlow:Flow<List<LibraryGameDetailModel>> = libraryGameDao.getAllLibraryGameDetails()
        .map { gamesList ->
            gamesList.map { game ->

                val gameEntity = game.gameData
                LibraryGameDetailModel(
                    gameId = gameEntity.gameId,
                    name = gameEntity.name,
                    coverUrl = gameEntity.coverUrl,
                    timeToBeat = gameEntity.timeToBeat,
                    summary = gameEntity.summary,
                    isOwned = gameEntity.isOwned,
                    progressOption = GameProgressModel(gameEntity.gameProgress),
                    platforms = game.platforms.map { PlatformModel(it.platformName) }.toSet(),
                    pcStores = game.pcStores.map { PCStoreModel(it.pcStoreName) }.toSet(),
                    addedAt = gameEntity.addedAt
                )

            }
        }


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
        if (game.gameProgress == DefaultGameProgress.IN_PROGRESS.progressName) {
            upNextDao.addUpNextGame(game.gameId)
        }
        true
    }

    suspend fun editLibraryGame(
        gameId: Long,
        newOwnershipState: Boolean,
        newProgressState: GameProgressModel,
        newPlatforms: List<PlatformModel>,
        newStores: List<PCStoreModel>
    ): Boolean = database.withWriteTransaction {
        if (!libraryGameDao.checkIfGameExistsInLibrary(gameId)) return@withWriteTransaction false

        libraryGameDao.editLibraryGame(
            gameId = gameId,
            newOwnershipState = newOwnershipState,
            newProgressState = newProgressState.progressName,
            newPlatforms = newPlatforms.map { GamePlatformCrossRef(gameId, platformName = it.platformName) },
            newStores = newStores.map { GamePcStoreCrossRef(gameId, pcStoreName = it.pcStoreName) }
        )

        if (newProgressState.progressName == DefaultGameProgress.IN_PROGRESS.progressName) {
            upNextDao.addUpNextGame(gameId)
        } else {
            upNextDao.removeUpNextGame(gameId)
        }
        true
    }

    suspend fun deleteLibraryGame(gameId: Long) = database.withWriteTransaction {
        upNextDao.removeUpNextGame(gameId)
        libraryGameDao.deleteLibraryGame(id = gameId)
    }

    val upNextGames = upNextDao.getUpNextGames().map { gameList ->
        gameList.map { game ->
            val gameDetails = game.gameDetails
            LibraryGameDetailModel(
                gameId = gameDetails.gameData.gameId,
                name = gameDetails.gameData.name,
                coverUrl = gameDetails.gameData.coverUrl,
                timeToBeat = gameDetails.gameData.timeToBeat,
                summary = gameDetails.gameData.summary,
                isOwned = gameDetails.gameData.isOwned,
                progressOption = GameProgressModel(gameDetails.gameData.gameProgress),
                platforms = gameDetails.platforms.map { PlatformModel(it.platformName) }.toSet(),
                pcStores = gameDetails.pcStores.map { PCStoreModel(it.pcStoreName) }.toSet(),
                addedAt = gameDetails.gameData.addedAt
            )
        }
    }

    val hasLibraryGames = upNextDao.hasLibraryGames()
    val canAddRandom = upNextDao.canAddRandom(DefaultGameProgress.IN_PROGRESS.progressName)

    suspend fun addRandomUpNextGame(): String? =
        upNextDao.addRandomGame(DefaultGameProgress.IN_PROGRESS.progressName)

    suspend fun updateUpNextOrder(newList: List<Long>) {
        upNextDao.updatePositions(newList)
    }

}