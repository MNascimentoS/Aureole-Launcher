package dev.mnascimentos.aureole.core.data.db

import android.content.Context
import androidx.core.content.edit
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
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.GroupSettings
import dev.mnascimentos.aureole.core.telemetry.DefaultTelemetryLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The schema version of [AppDatabase]; every bump needs its `Migration`, exported schema and migration test. */
internal const val DATABASE_VERSION = 10

@Database(
    entities = [
        AppInfoEntity::class,
        ContainerEntity::class,
        ContainerItemEntity::class,
        FavoriteContainerEntity::class,
        ContainerFavoriteItemEntity::class,
        FolderEntity::class,
        FolderItemEntity::class,
        HomeLayoutEntity::class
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
    abstract fun homeLayoutDao(): HomeLayoutDao

    companion object {
        internal const val DATABASE_NAME = "aureole_app_database.db"

        /** Version 1 predates every release with groups, so it is the only one allowed to start empty. */
        private const val FIRST_UNSUPPORTED_VERSION = 1

        /** What the person puts on the home, children first; the list of installed apps is not theirs. */
        private val HOME_TABLES = listOf(
            "home_layouts",
            "container_items",
            "containers",
            "folder_items",
            "folders",
            "container_favorite_items",
            "favorite_containers"
        )

        @Volatile
        private var instance: AppDatabase? = null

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
            val state = guardFor(context.applicationContext).retry(database)
            recoveryState.value = state
            return state
        }

        /**
         * Starts from an empty home and stops retrying the restore; the copy stays on disk. The grid an older version
         * left in the preferences goes too, or it would come back with none of its groups.
         */
        fun startFresh(context: Context) {
            val db = getInstance(context).openHelper.writableDatabase
            db.beginTransaction()
            try {
                HOME_TABLES.forEach { table -> db.execSQL("DELETE FROM `$table`") }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
            guardFor(context.applicationContext).startFresh()
            context.getSharedPreferences(GridRepository.PREFS_NAME, Context.MODE_PRIVATE)
                .edit(commit = true) { GridRepository.LAYOUT_KEYS.forEach { remove(it) } }
            context.getSharedPreferences(GroupSettings.PREFS_NAME, Context.MODE_PRIVATE)
                .edit(commit = true) { remove(GroupSettings.KEY_FAVORITE_APPS) }
            recoveryState.value = DatabaseRecoveryState.Unchanged
        }

        /** A copy of the home was put back by hand: the home shows the "restored" notice once, as after an update. */
        fun markRestored() {
            recoveryState.value = DatabaseRecoveryState.Restored
        }

        /**
         * The whole home was put in place when the app opened: a database that could not be recovered is settled by it.
         * With [isRestored] it is the home of a copy, and the notice shows.
         */
        internal fun settleRecovery(context: Context, isRestored: Boolean) {
            guardFor(context.applicationContext).startFresh()
            if (isRestored) {
                markRestored()
            } else {
                recoveryState.compareAndSet(DatabaseRecoveryState.Failed, DatabaseRecoveryState.Unchanged)
            }
        }

        /** The "restored" notice was shown: the state goes back to [DatabaseRecoveryState.Unchanged]. */
        fun acknowledgeRestored() {
            recoveryState.compareAndSet(DatabaseRecoveryState.Restored, DatabaseRecoveryState.Unchanged)
        }

        /** The guard keeps no state besides the files, so each use builds its own. */
        private fun guardFor(context: Context) =
            DatabaseOpenGuard(context, DATABASE_NAME, DATABASE_VERSION, DefaultTelemetryLogger()) {
                buildDatabase(context, DATABASE_NAME)
            }

        private fun openGuarded(context: Context): AppDatabase {
            val opened = guardFor(context).open()
            recoveryState.value = opened.state
            return opened.database
        }

        internal fun buildDatabase(context: Context, name: String): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, name)
                .addMigrations(
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                    MIGRATION_6_7,
                    MIGRATION_7_8,
                    MIGRATION_8_9,
                    MIGRATION_9_10
                )
                .fallbackToDestructiveMigrationFrom(dropAllTables = true, FIRST_UNSUPPORTED_VERSION)
                .build()
    }
}
