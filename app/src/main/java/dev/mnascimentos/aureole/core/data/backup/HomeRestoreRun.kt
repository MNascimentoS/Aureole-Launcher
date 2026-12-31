package dev.mnascimentos.aureole.core.data.backup

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.room.RoomDatabase
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.repository.HomeBackupConfig
import timber.log.Timber
import java.io.File

/** How a restore ended: with the home of the copy, with the home of before, or with neither put in place. */
internal enum class RestoreEnd { Copy, HomeOfBefore, Neither }

/**
 * One restore of the whole home, all of it or nothing. [HomeRestoreMarker] is on disk from before the first change to
 * after the last, so a restore cut short at any point is taken up again by [finish] when the app opens. The copy of the
 * home of before is the one staged in the `latest` slot; it stays there until the marker goes.
 */
internal class HomeRestoreRun(private val context: Context, config: HomeBackupConfig) {

    private val latest =
        HomeBackupStore(context, config.databaseName, HomeBackupStore.LATEST_DIR, config.clock)
    private val imported =
        HomeBackupStore(context, config.databaseName, HomeBackupStore.IMPORTED_DIR, config.clock)
    private val marker = HomeRestoreMarker(context)
    private val restorer = HomeRestorer(
        context = context,
        databaseName = config.databaseName,
        currentVersion = config.databaseVersion,
        isWidgetBound = config.isWidgetBound ?: ::isBoundOnThisPhone,
        build = config.build
    )

    /** Puts the copy in [source] back over the home in [database], whose copy is already staged. */
    fun restore(source: File, database: RoomDatabase): RestoreEnd {
        val isMarked = runCatching { marker.begin(source, latest.staged) }
            .onFailure { Timber.tag(TAG).w(it, "Could not mark the restore") }
            .isSuccess
        if (!isMarked) {
            // Nothing was touched yet.
            marker.clear()
            latest.discardStaged()
            return RestoreEnd.HomeOfBefore
        }
        return putBackOrUndo(source, database)
    }

    /**
     * Ends the restore that was cut short, from its beginning: doing again what was already done changes nothing. When
     * the copy no longer works, the home of before comes back. Null when no restore was running.
     */
    fun finish(database: RoomDatabase): RestoreEnd? {
        val running = marker.read() ?: return null
        val source = running.source
        return when {
            source == null -> undo(database)
            running.isApplied -> RestoreEnd.Copy.also { tidyUp(source) }
            else -> putBackOrUndo(source, database)
        }
    }

    private fun putBackOrUndo(source: File, database: RoomDatabase): RestoreEnd {
        if (!putBack(source, database)) return undo(database)
        // From here on the `latest` slot changes hands, so its copy may no longer be the one that was put back.
        runCatching { marker.markApplied(source) }.onFailure {
            Timber.tag(TAG).w(it, "Could not mark the restore as done")
            marker.clear()
        }
        tidyUp(source)
        return RestoreEnd.Copy
    }

    private fun tidyUp(source: File) {
        keepHomeOfBefore()
        if (source.name == HomeBackupStore.IMPORTED_DIR) imported.delete()
        marker.clear()
    }

    /** Whatever happens the marker goes, so a copy that does not work is not tried again on every launch. */
    private fun undo(database: RoomDatabase): RestoreEnd {
        val isBack = putBack(latest.staged, database)
        marker.clear()
        // When not even that worked, the copy is listed, for the person to try again.
        if (isBack) latest.discardStaged() else keepHomeOfBefore()
        return if (isBack) RestoreEnd.HomeOfBefore else RestoreEnd.Neither
    }

    private fun keepHomeOfBefore() {
        runCatching { latest.commitStaged() }.onFailure { Timber.tag(TAG).w(it, "Could not keep the copy") }
    }

    private fun putBack(directory: File, database: RoomDatabase): Boolean = runCatching {
        val target = database.openHelper.writableDatabase
        restorer.restore(directory, target)
        // Settled on disk before anything says it is done.
        target.query(CHECKPOINT_SQL).use { it.moveToFirst() }
        database.invalidationTracker.refreshAsync()
    }.onFailure { Timber.tag(TAG).w(it, "Could not restore the home") }.isSuccess

    private fun isBoundOnThisPhone(widgetId: Int): Boolean = runCatching {
        AppWidgetManager.getInstance(context).getAppWidgetInfo(widgetId) != null
    }.getOrDefault(false)

    private companion object {
        const val TAG = "HomeRestoreRun"
        const val CHECKPOINT_SQL = "PRAGMA wal_checkpoint(TRUNCATE)"
    }
}

/**
 * Ends a restore of the home cut short the last time the app ran. It must run before anything reads a preference or
 * the grid, so the home only ever shows whole; without such a restore it only looks for a file.
 */
fun finishInterruptedRestore(context: Context) {
    if (!HomeRestoreMarker(context).isPresent) return
    val end = HomeRestoreRun(context, HomeBackupConfig()).finish(AppDatabase.getInstance(context))
    if (end == RestoreEnd.Copy || end == RestoreEnd.HomeOfBefore) {
        AppDatabase.settleRecovery(context, isRestored = end == RestoreEnd.Copy)
    }
}
