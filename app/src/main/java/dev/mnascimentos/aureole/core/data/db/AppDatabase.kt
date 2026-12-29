package dev.mnascimentos.aureole.core.data.db

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.mnascimentos.aureole.core.data.backup.DatabaseOpenGuard
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import dev.mnascimentos.aureole.core.data.model.ContainerEntity
import dev.mnascimentos.aureole.core.data.model.ContainerItemEntity
import dev.mnascimentos.aureole.core.data.model.FolderEntity
import dev.mnascimentos.aureole.core.data.model.FolderItemEntity
import dev.mnascimentos.aureole.core.telemetry.DefaultTelemetryLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The schema version of [AppDatabase]; every bump needs its `Migration`, exported schema and migration test. */
internal const val DATABASE_VERSION = 9

@Database(
    entities = [
        AppInfoEntity::class,
        ContainerEntity::class,
        ContainerItemEntity::class,
        FavoriteContainerEntity::class,
        ContainerFavoriteItemEntity::class,
        FolderEntity::class,
        FolderItemEntity::class
    ],
    version = DATABASE_VERSION,
    exportSchema = true
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun appInfoDao(): AppInfoDao
    abstract fun containerDao(): ContainerDao
    abstract fun favoriteContainerDao(): FavoriteContainerDao
    abstract fun folderDao(): FolderDao

    companion object {
        internal const val DATABASE_NAME = "aureole_app_database.db"

        /** Version 1 predates every release with groups, so it is the only one allowed to start empty. */
        private const val FIRST_UNSUPPORTED_VERSION = 1

        @Volatile
        private var instance: AppDatabase? = null

        @Volatile
        private var guard: DatabaseOpenGuard<AppDatabase>? = null

        private val recoveryState = MutableStateFlow(DatabaseRecoveryState.Unchanged)

        /** How the database came up on this launch: as it was, restored from the copy, or not even that. */
        val recovery: StateFlow<DatabaseRecoveryState> = recoveryState.asStateFlow()

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: openGuarded(context.applicationContext).also { instance = it }
            }
        }

        /** Tries the restore from the copy again into the database in use. */
        fun retryRestore(context: Context): DatabaseRecoveryState {
            val database = getInstance(context)
            val state = guard?.retry(database) ?: DatabaseRecoveryState.Unchanged
            recoveryState.value = state
            return state
        }

        /** Keeps the empty database and stops retrying the restore; the copy stays on disk. */
        fun startFresh(context: Context) {
            getInstance(context)
            guard?.startFresh()
            recoveryState.value = DatabaseRecoveryState.Unchanged
        }

        /** A copy of the home was put back by hand: the home shows the "restored" notice once, as after an update. */
        fun markRestored() {
            recoveryState.value = DatabaseRecoveryState.Restored
        }

        /** The "restored" notice was shown: the state goes back to [DatabaseRecoveryState.Unchanged]. */
        fun acknowledgeRestored() {
            recoveryState.compareAndSet(DatabaseRecoveryState.Restored, DatabaseRecoveryState.Unchanged)
        }

        private fun openGuarded(context: Context): AppDatabase {
            val opener = DatabaseOpenGuard(context, DATABASE_NAME, DATABASE_VERSION, DefaultTelemetryLogger()) {
                buildDatabase(context, DATABASE_NAME)
            }
            guard = opener
            val opened = opener.open()
            recoveryState.value = opened.state
            return opened.database
        }

        @VisibleForTesting
        internal fun buildDatabase(context: Context, name: String): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, name)
                .addMigrations(
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                    MIGRATION_6_7,
                    MIGRATION_7_8,
                    MIGRATION_8_9
                )
                .fallbackToDestructiveMigrationFrom(dropAllTables = true, FIRST_UNSUPPORTED_VERSION)
                .build()
    }
}
