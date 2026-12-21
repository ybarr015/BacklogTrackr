package com.x3vo.backlogtrackr.room.ratings

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameEntity

@Entity(
    tableName = "GameRatings",
    foreignKeys = [
        ForeignKey(
            entity = LibraryGameEntity::class,
            parentColumns = ["gameId"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class GameRatingEntity(
    @PrimaryKey val gameId: Long,
    val rating: Int,
    val ratedAt: Long
)
