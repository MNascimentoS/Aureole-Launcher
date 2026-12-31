package dev.mnascimentos.aureole.core.data.backup

import android.content.Context
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File

/**
 * The widgets the copies of the home kept on this phone still hold. A restore brings a widget back working only while
 * the system keeps its id, so an id a copy holds is not let go when the widget leaves the home.
 */
interface BackupWidgetIds {

    /** Every widget id a copy kept on this phone holds; null when a copy is there but could not be read. */
    suspend fun widgetIdsInCopies(): Set<Int>?

    /** A restore was cut short, or failed and is still to be retried: the home on disk is not the whole home yet. */
    suspend fun isRestorePending(): Boolean = false

    companion object {
        /** No copies: nothing to keep. */
        val None: BackupWidgetIds = object : BackupWidgetIds {
            override suspend fun widgetIdsInCopies(): Set<Int> = emptySet()
        }
    }
}

/**
 * Reads the copies in `filesDir/db-backup/`: the last one, the one taken before an update and a file imported but not
 * restored yet. A copy caught halfway through being replaced reads as unreadable, so nothing is let go then.
 */
class StoredBackupWidgetIds(
    private val context: Context,
    private val databaseName: String = AppDatabase.DATABASE_NAME
) : BackupWidgetIds {

    private val reader = BackupWidgetIdsReader(databaseName, File(context.cacheDir, WORK_DIR))

    override suspend fun widgetIdsInCopies(): Set<Int>? = withContext(Dispatchers.IO) {
        runCatching {
            SLOTS.map { HomeBackupStore(context, databaseName, it).directory }
                .filter { it.isDirectory }
                .flatMap { reader.read(it) }
                .toSet()
        }.onFailure { Timber.tag(TAG).w(it, "Could not read the widgets of the backups") }.getOrNull()
    }

    override suspend fun isRestorePending(): Boolean = withContext(Dispatchers.IO) {
        HomeBackupStore(context, databaseName).isRestorePending || HomeRestoreMarker(context).isPresent
    }

    private companion object {
        const val TAG = "StoredBackupWidgetIds"
        const val WORK_DIR = "backup-widget-ids"
        val SLOTS = listOf(HomeBackupStore.LATEST_DIR, HomeBackupStore.BEFORE_UPDATE_DIR, HomeBackupStore.IMPORTED_DIR)
    }
}
