package dev.mnascimentos.aureole.core.data.repository

import android.appwidget.AppWidgetManager
import android.content.Context
import android.net.Uri
import androidx.room.RoomDatabase
import dev.mnascimentos.aureole.core.data.backup.ArchiveReadResult
import dev.mnascimentos.aureole.core.data.backup.HomeBackupArchive
import dev.mnascimentos.aureole.core.data.backup.HomeBackupContentsReader
import dev.mnascimentos.aureole.core.data.backup.HomeBackupStore
import dev.mnascimentos.aureole.core.data.backup.HomeBackups
import dev.mnascimentos.aureole.core.data.backup.HomeRestorer
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackup
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupContents
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupImportResult
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupSource
import dev.mnascimentos.aureole.core.data.backup.model.HomeRestoreResult
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.db.DATABASE_VERSION
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/** The parts of [HomeBackupRepository] that tests replace. */
class HomeBackupConfig(
    val databaseName: String = AppDatabase.DATABASE_NAME,
    val databaseVersion: Int = DATABASE_VERSION,
    val clock: () -> Long = System::currentTimeMillis,
    val isWidgetBound: ((Int) -> Boolean)? = null,
    val build: (Context, String) -> RoomDatabase = { context, name -> AppDatabase.buildDatabase(context, name) }
)

/**
 * The copies of the whole home kept on this phone, and the `.aureole` files they go to and come from.
 *
 * Only the last copy is listed: the one made by hand or before a restore, or the one taken before the last database
 * update when it is newer. The copy taken before an update stays inside until the next update, even when it is not
 * the one listed. A new copy replaces the previous one only once it is fully written; a restore first copies the home
 * in use ("Before restore") and that copy replaces the previous one only once the restore worked.
 * [onRestored] runs after a restore that worked, to reload what the app keeps in memory.
 */
class HomeBackupRepository(
    private val context: Context,
    private val database: RoomDatabase,
    private val onRestored: suspend () -> Unit = {},
    private val config: HomeBackupConfig = HomeBackupConfig()
) : HomeBackups {
    private val lock = Mutex()
    private val beforeUpdate = store(HomeBackupStore.BEFORE_UPDATE_DIR)
    private val latest = store(HomeBackupStore.LATEST_DIR)
    private val imported = store(HomeBackupStore.IMPORTED_DIR)
    private val archive = HomeBackupArchive(config.databaseName)
    private val contentsReader = HomeBackupContentsReader(
        config.databaseName,
        File(context.cacheDir, CONTENTS_WORK_DIR)
    )
    private val restorer = HomeRestorer(
        context = context,
        databaseName = config.databaseName,
        currentVersion = config.databaseVersion,
        isWidgetBound = config.isWidgetBound ?: ::isBoundOnThisPhone,
        build = config.build
    )

    /** The copy the list shows, or null when there is none. */
    override suspend fun latestBackup(): HomeBackup? = withContext(Dispatchers.IO) {
        listOfNotNull(backupOf(beforeUpdate), backupOf(latest)).maxByOrNull { it.createdAt }
    }

    /** Counts what [backup] holds; null when it could not be read. */
    override suspend fun contentsOf(backup: HomeBackup): HomeBackupContents? = locked {
        runCatching { contentsReader.read(backup.directory) }
            .onFailure { Timber.tag(TAG).w(it, "Could not read the backup") }
            .getOrNull()
    }

    /** Copies the home as it is now; null when the copy could not be written (the previous one stays). */
    override suspend fun backUpNow(): HomeBackup? = locked {
        runCatching {
            withWritesHeld { latest.stage(config.databaseVersion, HomeBackupOrigin.MANUAL) }
            latest.commitStaged()
            backupOf(latest)
        }.onFailure {
            latest.discardStaged()
            Timber.tag(TAG).w(it, "Could not back up the home")
        }.getOrNull()
    }

    /**
     * Puts [backup] back as the whole home. The home in use is copied first ("Before restore"); without that copy
     * nothing is touched. When the restore fails halfway, that copy is put back.
     */
    override suspend fun restore(backup: HomeBackup): HomeRestoreResult = locked {
        val safety = runCatching {
            withWritesHeld { latest.stage(config.databaseVersion, HomeBackupOrigin.BEFORE_RESTORE) }
        }.onFailure { Timber.tag(TAG).w(it, "Could not copy the home before restoring") }.getOrNull()
        when {
            safety == null -> HomeRestoreResult.Failed.also { latest.discardStaged() }
            putBack(backup.directory) -> {
                runCatching { latest.commitStaged() }.onFailure { Timber.tag(TAG).w(it, "Could not keep the copy") }
                if (backup.source == HomeBackupSource.IMPORTED) imported.delete()
                onRestored()
                HomeRestoreResult.Restored
            }
            else -> {
                putBack(safety)
                latest.discardStaged()
                HomeRestoreResult.Failed
            }
        }
    }

    /** Writes [backup] as a `.aureole` file to [output]; false when it could not be written. */
    suspend fun export(backup: HomeBackup, output: OutputStream): Boolean = withContext(Dispatchers.IO) {
        runCatching { archive.write(backup.directory, output) }
            .onFailure { Timber.tag(TAG).w(it, "Could not export the backup") }
            .isSuccess
    }

    /** Writes [backup] to the file the user picked ([uri], from `CreateDocument`). */
    suspend fun export(backup: HomeBackup, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        val output = runCatching { context.contentResolver.openOutputStream(uri, WRITE_TRUNCATE) }.getOrNull()
        output?.use { export(backup, it) } ?: false
    }

    /** Reads a `.aureole` file; a valid one is kept aside, ready for [restore]. */
    suspend fun import(input: InputStream): HomeBackupImportResult = locked {
        val work = File(context.cacheDir, IMPORT_WORK_DIR)
        work.deleteRecursively()
        try {
            if (!work.mkdirs()) throw IOException("Could not create the import folder")
            when (archive.read(input, work, config.databaseVersion)) {
                ArchiveReadResult.NotABackup -> HomeBackupImportResult.NotAureoleBackup
                ArchiveReadResult.Newer -> HomeBackupImportResult.NewerVersion
                is ArchiveReadResult.Valid -> {
                    imported.adoptStaged { staged -> work.listFiles()?.forEach { it.copyTo(File(staged, it.name)) } }
                    backupOf(imported, HomeBackupSource.IMPORTED)?.let { HomeBackupImportResult.Ready(it) }
                        ?: HomeBackupImportResult.NotAureoleBackup
                }
            }
        } catch (error: IOException) {
            Timber.tag(TAG).w(error, "Could not import the backup")
            HomeBackupImportResult.NotAureoleBackup
        } finally {
            work.deleteRecursively()
        }
    }

    override suspend fun exportTo(backup: HomeBackup, uri: String): Boolean = export(backup, Uri.parse(uri))

    override suspend fun importFrom(uri: String): HomeBackupImportResult = import(Uri.parse(uri))

    /** Reads the file the user picked ([uri], from `OpenDocument`). */
    suspend fun import(uri: Uri): HomeBackupImportResult {
        val input = withContext(Dispatchers.IO) {
            runCatching { context.contentResolver.openInputStream(uri) }.getOrNull()
        } ?: return HomeBackupImportResult.NotAureoleBackup
        return input.use { import(it) }
    }

    private fun putBack(directory: File): Boolean = runCatching {
        restorer.restore(directory, database.openHelper.writableDatabase)
        database.invalidationTracker.refreshAsync()
    }.onFailure { Timber.tag(TAG).w(it, "Could not restore the home") }.isSuccess

    /**
     * Runs [block] with the database files settled: the WAL is folded into the main file and other writers wait
     * until [block] ends, so the copied files hold one consistent moment.
     */
    private fun <T> withWritesHeld(block: () -> T): T {
        val db = database.openHelper.writableDatabase
        db.query(CHECKPOINT_SQL).use { it.moveToFirst() }
        db.beginTransaction()
        try {
            return block()
        } finally {
            db.endTransaction()
        }
    }

    private fun backupOf(store: HomeBackupStore, source: HomeBackupSource = HomeBackupSource.ON_PHONE): HomeBackup? =
        store.manifest?.let { HomeBackup(it, source, store.directory) }

    private suspend fun <T> locked(block: suspend () -> T): T =
        lock.withLock { withContext(Dispatchers.IO) { block() } }

    private fun store(slot: String) = HomeBackupStore(context, config.databaseName, slot, config.clock)

    private fun isBoundOnThisPhone(widgetId: Int): Boolean = runCatching {
        AppWidgetManager.getInstance(context).getAppWidgetInfo(widgetId) != null
    }.getOrDefault(false)

    private companion object {
        const val TAG = "HomeBackupRepository"
        const val IMPORT_WORK_DIR = "backup-import"
        const val CONTENTS_WORK_DIR = "backup-contents"
        const val WRITE_TRUNCATE = "wt"
        const val CHECKPOINT_SQL = "PRAGMA wal_checkpoint(TRUNCATE)"
    }
}
