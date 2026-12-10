package com.x3vo.backlogtrackr.room.game_attribute_settings

import com.x3vo.backlogtrackr.room.BacklogTrackrDBRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameAttributeRepository (
    dbRepo: BacklogTrackrDBRepository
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

    val defaultPlatforms = DefaultPlatformsSet
    val allAvailablePlatforms: Flow<Set<PlatformModel>> = dbRepo.allPlatformsFlow
        .map { dbItems ->
            dbItems + defaultPlatforms
        }
    val customPlatforms: Flow<Set<PlatformModel>> = dbRepo.allPlatformsFlow
    fun isPCPlatform(platformModels: Set<PlatformModel>): Boolean {
        return platformModels.contains(DefaultPlatforms.PC.toPlatformModel())
    }
    fun isPCPlatform(platformModel: PlatformModel): Boolean {
        return platformModel == DefaultPlatforms.PC.toPlatformModel()
    }

    val defaultPcStores = DefaultPCStoresSet
    val allAvailablePCStores: Flow<Set<PCStoreModel>> = dbRepo.allPCStoresFlow
        .map { dbItems ->
            dbItems + defaultPcStores
        }
    val customPCStores: Flow<Set<PCStoreModel>> = dbRepo.allPCStoresFlow

    val defaultGameProgressStates = DefaultGameProgressSet
    val allAvailableProgressStates: Flow<Set<GameProgressModel>> = dbRepo.allGameProgressOptionsFlow
        .map { dbItems ->
            dbItems + defaultGameProgressStates
        }
    val customGameProgressStates: Flow<Set<GameProgressModel>> = dbRepo.allGameProgressOptionsFlow







}