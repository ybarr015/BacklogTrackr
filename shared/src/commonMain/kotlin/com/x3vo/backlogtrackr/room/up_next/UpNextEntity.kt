package com.x3vo.backlogtrackr.room.up_next

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey
import androidx.room3.Relation
import com.x3vo.backlogtrackr.room.LibraryGame.GameWithDetails
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameEntity

@Entity(
    tableName = "UpNextTable",
    foreignKeys = [
        ForeignKey(
            entity = LibraryGameEntity::class,
            parentColumns = ["gameId"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class UpNextEntity(
    @PrimaryKey val gameId: Long = 0,
    val position: Int = 0
)

data class UpNextGameWithDetails(
    @Embedded val upNext: UpNextEntity,
    @Relation(
        entity = LibraryGameEntity::class,
        parentColumns = ["gameId"],
        entityColumns = ["gameId"]
    )
    val gameDetails: GameWithDetails
)
