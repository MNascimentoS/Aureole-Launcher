package dev.mnascimentos.aureole.core.data.backup

import android.content.Context
import androidx.room.RoomDatabase
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryEvent
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import java.io.File

/** A database ready to use and how it came up. */
internal data class GuardedDatabase<T : RoomDatabase>(val database: T, val state: DatabaseRecoveryState)

/**
 * Opens the home database without ever losing the user's groups, folders and favorites to a migration.
 * When the file on disk is on an older version, the whole home is copied first; then the migration is forced
 * right away. If it fails, the old file is replaced by an empty database on the current schema and the rows come
 * back from the copy, column by column. If even that fails, the copy stays on disk and the restore is retried on
 * the next launch until it works or the user starts fresh.
 */
internal class DatabaseOpenGuard<T : RoomDatabase>(
    private val context: Context,
    private val databaseName: String,
    private val targetVersion: Int,
    private val telemetry: TelemetryLogger,
    private val store: HomeBackupStore = HomeBackupStore(context, databaseName),
    private val build: () -> T
) {

    private val databaseFile get() = context.getDatabasePath(databaseName)
    private val workDir get() = File(context.cacheDir, RESTORE_WORK_DIR)

    fun open(): GuardedDatabase<T> {
        val diskVersion = DatabaseFiles.readVersion(databaseFile)
        return when {
            store.isRestorePending -> build().let { database ->
                GuardedDatabase(database, restoreInto(database, store.manifest?.databaseVersion ?: diskVersion))
            }
            diskVersion == null || diskVersion == targetVersion || diskVersion < FIRST_KEPT_VERSION ->
                GuardedDatabase(build(), DatabaseRecoveryState.Unchanged)
            else -> openChangedVersion(diskVersion)
        }
    }

    private fun openChangedVersion(diskVersion: Int): GuardedDatabase<T> {
        val backedUp = diskVersion < targetVersion && backUp(diskVersion)
        val database = build()
        val error = runCatching { database.openHelper.writableDatabase }.exceptionOrNull()
        return if (error == null) {
            GuardedDatabase(database, DatabaseRecoveryState.Unchanged)
        } else {
            recover(database, diskVersion, backedUp, error)
        }
    }

    private fun recover(database: T, diskVersion: Int, backedUp: Boolean, error: Throwable): GuardedDatabase<T> {
        database.close()
        telemetry.logDatabaseRecovery(DatabaseRecoveryEvent.MIGRATION_FAILED, diskVersion, targetVersion, error)
        // Without a copy of this very file the old database is the only one left: keep it and fail as before.
        if (!backedUp && !backUp(diskVersion)) throw error
        store.markRestorePending()
        context.deleteDatabase(databaseName)
        val fresh = build()
        return GuardedDatabase(fresh, restoreInto(fresh, diskVersion))
    }

    /** Tries the restore again into the database in use, for the "Try again" of the error screen. */
    fun retry(database: T): DatabaseRecoveryState = restoreInto(database, store.manifest?.databaseVersion)

    /** Stops retrying the restore and keeps the database as it is; the copy itself is not deleted. */
    fun startFresh() {
        store.clearRestorePending()
    }

    private fun backUp(diskVersion: Int): Boolean = runCatching {
        store.capture(diskVersion, HomeBackupOrigin.BEFORE_UPDATE)
    }.onFailure { error ->
        telemetry.logDatabaseRecovery(DatabaseRecoveryEvent.BACKUP_FAILED, diskVersion, targetVersion, error)
    }.isSuccess

    private fun restoreInto(database: T, fromVersion: Int?): DatabaseRecoveryState {
        store.markRestorePending()
        val result = runCatching {
            DatabaseRowRestorer.restore(database.openHelper.writableDatabase, store.databaseFile, workDir)
        }
        val from = fromVersion ?: UNKNOWN_VERSION
        return result.fold(
            onSuccess = {
                store.clearRestorePending()
                database.invalidationTracker.refreshAsync()
                telemetry.logDatabaseRecovery(DatabaseRecoveryEvent.RESTORE_SUCCEEDED, from, targetVersion, null)
                DatabaseRecoveryState.Restored
            },
            onFailure = { error ->
                telemetry.logDatabaseRecovery(DatabaseRecoveryEvent.RESTORE_FAILED, from, targetVersion, error)
                DatabaseRecoveryState.Failed
            }
        )
    }

    private companion object {
        /** Version 1 predates every release with groups; Room may still start it empty. */
        const val FIRST_KEPT_VERSION = 2
        const val UNKNOWN_VERSION = -1
        const val RESTORE_WORK_DIR = "db-restore"
    }
}
