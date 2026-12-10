package com.x3vo.backlogtrackr.room

import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.room.LibraryGame.GamePcStoreCrossRef
import com.x3vo.backlogtrackr.room.LibraryGame.GamePlatformCrossRef
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameDao
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameEntity
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameProgressModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PCStoreModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.gameprogress.GameProgressOptionEntity
import com.x3vo.backlogtrackr.room.game_attribute_settings.gameprogress.GameProgressOptionsDao
import com.x3vo.backlogtrackr.room.game_attribute_settings.pcstores.PCStoreDAO
import com.x3vo.backlogtrackr.room.game_attribute_settings.pcstores.PCStoreEntity
import com.x3vo.backlogtrackr.room.game_attribute_settings.platforms.PlatformDao
import com.x3vo.backlogtrackr.room.game_attribute_settings.platforms.PlatformEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


class BacklogTrackrDBRepository (
    private val platformDao: PlatformDao,
    private val pcStoreDAO: PCStoreDAO,
    private val gameProgressOptionsDao: GameProgressOptionsDao,
    private val libraryGameDao: LibraryGameDao
) {

    //sort options
    enum class SortOptions(val sortName: String) {
        NAME("Name"),
        TIME_TO_BEAT("Time to beat"),
        ADDED_AT("Added At")
    }
    val defaultSortOptions = SortOptions.entries.toSet()

    enum class OrderOptions {
        ASC,
        DESC
    }
    val defaultOrderOptions = OrderOptions.entries.toSet()



    //platforms
    val allPlatformsFlow: Flow<Set<PlatformModel>> = platformDao.getAllPlatformsFlow()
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
    val allPCStoresFlow: Flow<Set<PCStoreModel>> = pcStoreDAO.getAllPCStoresFlow()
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
    val allGameProgressOptionsFlow: Flow<Set<GameProgressModel>> = gameProgressOptionsDao.getallGameProgressOptionsFlow()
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
                progressOption = GameProgressModel(it.progressOption?.progressOption ?: it.gameData.gameProgress),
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
                    progressOption = GameProgressModel(game.progressOption?.progressOption ?: gameEntity.gameProgress),
                    platforms = game.platforms.map { PlatformModel(it.platformName) }.toSet(),
                    pcStores = game.pcStores.map { PCStoreModel(it.pcStoreName) }.toSet(),
                    addedAt = gameEntity.addedAt
                )

            }
        }


    suspend fun addLibraryGame(game: LibraryGameEntity, platforms: List<String>, stores: List<String>) {
        val platformLinks = platforms.map {
            GamePlatformCrossRef(gameId = game.gameId, platformName = it)
        }
        val storeLinks = stores.map {
            GamePcStoreCrossRef(gameId = game.gameId, pcStoreName = it)
        }

        libraryGameDao.addLibraryGame(game, platformLinks, storeLinks)
    }

    suspend fun editLibraryGame(gameId: Long, newOwnershipState: Boolean, newProgressState: GameProgressModel, newPlatforms: List<PlatformModel>, newStores: List<PCStoreModel> ) {
        libraryGameDao.editLibraryGame(
            gameId = gameId,
            newOwnershipState = newOwnershipState,
            newProgressState = newProgressState.progressName,
            newPlatforms = newPlatforms.map { GamePlatformCrossRef(gameId, platformName = it.platformName) },
            newStores = newStores.map { GamePcStoreCrossRef(gameId, pcStoreName = it.pcStoreName) }
        )
    }

    suspend fun deleteLibraryGame(gameId: Long) = libraryGameDao.deleteLibraryGame(id = gameId)

    suspend fun checkIfGameExistsInLibrary(gameId: Long) = libraryGameDao.checkIfGameExistsInLibrary(gameId)

}