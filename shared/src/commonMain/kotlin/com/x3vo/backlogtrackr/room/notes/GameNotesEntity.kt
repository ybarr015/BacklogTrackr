package com.x3vo.backlogtrackr.room.notes

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameEntity

@Entity(
    tableName = "GameNotes",
    foreignKeys = [
        ForeignKey(
            entity = LibraryGameEntity::class,
            parentColumns = ["gameId"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class GameNotesEntity(
    @PrimaryKey val gameId: Long,
    val notes: String
)
