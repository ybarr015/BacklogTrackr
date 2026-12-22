package com.x3vo.backlogtrackr.domain.model

data class GameHistoryModel(
    val historyId: Long,
    val formattedDate: String,
    val formattedTime: String,
    val changes: List<String>
)
