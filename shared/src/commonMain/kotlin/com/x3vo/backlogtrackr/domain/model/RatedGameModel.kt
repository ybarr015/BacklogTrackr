package com.x3vo.backlogtrackr.domain.model

data class RatedGameModel(
    val gameId: Long,
    val name: String,
    val coverUrl: String,
    val rating: Int,
    val ratedAt: Long
)
