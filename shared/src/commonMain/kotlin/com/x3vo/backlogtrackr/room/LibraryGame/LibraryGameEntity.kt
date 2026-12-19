package com.x3vo.backlogtrackr.room.LibraryGame

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation
import com.x3vo.backlogtrackr.domain.model.LibraryGameDetailModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.GameProgressModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PCStoreModel
import com.x3vo.backlogtrackr.room.game_attribute_settings.PlatformModel

@Entity(
    tableName = "LibraryGames",
    indices = [Index(value = ["gameProgress"])]
)
data class LibraryGameEntity(
    @PrimaryKey val gameId:Long = 0,
    val name: String,
    val coverUrl: String,
    val timeToBeat: String,
    val summary: String,
    val isOwned: Boolean,
    val gameProgress: String,
    val addedAt: Long
)

@Entity(
    tableName = "game_platform_cross_ref",
    primaryKeys = ["gameId", "platformName"],
    foreignKeys = [
        ForeignKey(
            entity = LibraryGameEntity::class,
            parentColumns = ["gameId"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["platformName"])]
)
data class GamePlatformCrossRef(
    val gameId: Long,
    val platformName: String
)

@Entity(
    tableName = "game_pc_store_cross_ref",
    primaryKeys = ["gameId", "pcStoreName"],
    foreignKeys = [
        ForeignKey(
            entity = LibraryGameEntity::class,
            parentColumns = ["gameId"],
            childColumns =  ["gameId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["pcStoreName"])]
)
data class GamePcStoreCrossRef(
    val gameId: Long,
    val pcStoreName: String
)

data class GameWithDetails(
    @Embedded val gameData: LibraryGameEntity,

    @Relation(
        parentColumns = ["gameId"],
        entityColumns = ["gameId"],
    )
    val platforms: List<GamePlatformCrossRef>,

    @Relation(
        parentColumns = ["gameId"],
        entityColumns = ["gameId"],
    )
    val pcStores: List<GamePcStoreCrossRef>

)

fun GameWithDetails.toModel() = LibraryGameDetailModel(
    gameId = gameData.gameId,
    name = gameData.name,
    coverUrl = gameData.coverUrl,
    timeToBeat = gameData.timeToBeat,
    summary = gameData.summary,
    isOwned = gameData.isOwned,
    progressOption = GameProgressModel(gameData.gameProgress),
    platforms = platforms.map { PlatformModel(it.platformName) }.toSet(),
    pcStores = pcStores.map { PCStoreModel(it.pcStoreName) }.toSet(),
    addedAt = gameData.addedAt
)


