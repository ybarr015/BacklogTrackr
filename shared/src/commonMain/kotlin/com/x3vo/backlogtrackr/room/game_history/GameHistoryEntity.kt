package com.x3vo.backlogtrackr.room.game_history

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameEntity

@Entity(
    tableName = "GameHistory",
    foreignKeys = [
        ForeignKey(
            entity = LibraryGameEntity::class,
            parentColumns = ["gameId"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["gameId", "timestamp"])]
)
data class GameHistoryEntity(
    @PrimaryKey(autoGenerate = true) val historyId: Long = 0,
    val gameId: Long,
    val timestamp: Long
)

data class GameHistoryWithChanges(
    @Embedded val history: GameHistoryEntity,
    @Relation(
        parentColumns = ["historyId"],
        entityColumns = ["historyId"]
    )
    val changes: List<GameHistoryChangeEntity>
)
