package com.x3vo.backlogtrackr.room

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RenameTable
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.room3.migration.AutoMigrationSpec
import com.x3vo.backlogtrackr.room.LibraryGame.GamePcStoreCrossRef
import com.x3vo.backlogtrackr.room.LibraryGame.GamePlatformCrossRef
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameDao
import com.x3vo.backlogtrackr.room.LibraryGame.LibraryGameEntity
import androidx.room3.DeleteTable
import com.x3vo.backlogtrackr.room.game_attribute_settings.pcstores.PCStoreDAO
import com.x3vo.backlogtrackr.room.game_attribute_settings.pcstores.PCStoreEntity
import com.x3vo.backlogtrackr.room.game_attribute_settings.platforms.PlatformDao
import com.x3vo.backlogtrackr.room.game_attribute_settings.platforms.PlatformEntity
import com.x3vo.backlogtrackr.room.game_history.GameHistoryChangeEntity
import com.x3vo.backlogtrackr.room.game_history.GameHistoryDao
import com.x3vo.backlogtrackr.room.game_history.GameHistoryEntity
import com.x3vo.backlogtrackr.room.notes.GameNotesDao
import com.x3vo.backlogtrackr.room.notes.GameNotesEntity
import com.x3vo.backlogtrackr.room.ratings.GameRatingDao
import com.x3vo.backlogtrackr.room.ratings.GameRatingEntity
import com.x3vo.backlogtrackr.room.up_next.QueueDao
import com.x3vo.backlogtrackr.room.up_next.QueueEntity
import com.x3vo.backlogtrackr.room.up_next.CurrentlyPlayingDao
import com.x3vo.backlogtrackr.room.up_next.CurrentlyPlayingEntity

@RenameTable(fromTableName = "UpNextTable", toTableName = "CurrentlyPlayingTable")
class RenameCurrentlyPlayingTable : AutoMigrationSpec

@DeleteTable(tableName = "GameProgressOptions")
class DeleteGameProgressOptions : AutoMigrationSpec

@Database(
    entities = [
        PlatformEntity::class,
        PCStoreEntity::class,
        LibraryGameEntity::class,
        GamePlatformCrossRef::class,
        GamePcStoreCrossRef::class,
        CurrentlyPlayingEntity::class,
        QueueEntity::class,
        GameRatingEntity::class,
        GameNotesEntity::class,
        GameHistoryEntity::class,
        GameHistoryChangeEntity::class
    ],
    version = 18,
    autoMigrations = [
        AutoMigration(from = 11, to = 12),
        AutoMigration(from = 12, to = 13),
        AutoMigration(from = 13, to = 14, spec = RenameCurrentlyPlayingTable::class),
        AutoMigration(from = 14, to = 15, spec = DeleteGameProgressOptions::class),
        AutoMigration(from = 15, to = 16),
        AutoMigration(from = 16, to = 17),
        AutoMigration(from = 17, to = 18)
    ],
    exportSchema = true
)
@ConstructedBy(AppDataBaseConstructor::class)
abstract class BacklogTrackrDatabase : RoomDatabase() {
    abstract fun getPlatformDao(): PlatformDao
    abstract fun getPCStoreDAO(): PCStoreDAO
    abstract fun getLibraryGameDao(): LibraryGameDao
    abstract fun getCurrentlyPlayingDao(): CurrentlyPlayingDao
    abstract fun getQueueDao(): QueueDao
    abstract fun getGameRatingDao(): GameRatingDao
    abstract fun getGameNotesDao(): GameNotesDao
    abstract fun getGameHistoryDao(): GameHistoryDao

}

@Suppress("KotlinNoActualForExpect")
expect object AppDataBaseConstructor: RoomDatabaseConstructor<BacklogTrackrDatabase> {
    override fun initialize(): BacklogTrackrDatabase
}
