package com.x3vo.backlogtrackr.domain.model

import com.x3vo.backlogtrackr.room.game_attribute_settings.DefaultGameProgress
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameProgressModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PCStoreModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.toGameProgressModel

data class LibraryGameSelections(
    val isOwned: Boolean = true,
    val platforms: Set<PlatformModel> = emptySet(),
    val stores: Set<PCStoreModel> = emptySet(),
    val progress: GameProgressModel = DefaultGameProgress.IN_PROGRESS.toGameProgressModel(),
    val rating: Int? = null,
    val notes: String = "",
    val isQueued: Boolean = false
) {
    val showQueueOption: Boolean
        get() = progress.progressName != DefaultGameProgress.IN_PROGRESS.progressName
}
