package com.x3vo.backlogtrackr.room.game_history

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "GameHistoryChanges",
    foreignKeys = [
        ForeignKey(
            entity = GameHistoryEntity::class,
            parentColumns = ["historyId"],
            childColumns = ["historyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["historyId"])]
)
data class GameHistoryChangeEntity(
    @PrimaryKey(autoGenerate = true) val changeId: Long = 0,
    val historyId: Long,
    val changeType: GameHistoryChangeType,
    val previousValue: String? = null,
    val newValue: String? = null
)
