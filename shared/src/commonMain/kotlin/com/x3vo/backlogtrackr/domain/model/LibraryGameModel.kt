package com.x3vo.backlogtrackr.domain.model

import com.x3vo.backlogtrackr.room.game_attribute_settings.DefaultGameProgress
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameProgressModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PCStoreModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.toGameProgressModel

data class LibraryGameDetailModel (
    val gameId: Long = 0L,
    val name: String = "",
    val coverUrl: String = "",
    val timeToBeat: String = "",
    val summary: String = "",
    val isOwned: Boolean = false,
    val progressOption: GameProgressModel = DefaultGameProgress.NOT_STARTED.toGameProgressModel(),
    val platforms: Set<PlatformModel> = setOf(),
    val pcStores: Set<PCStoreModel> = setOf(),
    val addedAt: Long = 0L
)