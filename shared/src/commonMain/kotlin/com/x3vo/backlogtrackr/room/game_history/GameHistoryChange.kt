package com.x3vo.backlogtrackr.room.game_history

data class GameHistoryChange(
    val changeType: GameHistoryChangeType,
    val previousValue: String? = null,
    val newValue: String? = null
)
