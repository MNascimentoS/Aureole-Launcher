package dev.mnascimentos.aureole.core.data.backup

import android.content.Context
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupManifest
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.data.repository.WallpaperSettings
import java.io.File
import java.io.IOException

/**
 * The copy of the home taken before the database is opened on a new version, in `filesDir/db-backup/`: the database
 * file with its `-wal` and `-shm`, the preferences as JSON, the custom wallpaper when there is one and a manifest.
 * Only the last copy is kept, and the previous one is deleted only after the new one is fully written.
 */
internal class HomeBackupStore(
    private val context: Context,
    private val databaseName: String,
    private val clock: () -> Long = System::currentTimeMillis
) {

    private val root get() = File(context.filesDir, ROOT_DIR)
    private val current get() = File(root, BEFORE_UPDATE_DIR)
    private val staging get() = File(root, "$BEFORE_UPDATE_DIR$STAGING_SUFFIX")
    private val previous get() = File(root, "$BEFORE_UPDATE_DIR$PREVIOUS_SUFFIX")
    private val pendingMarker get() = File(root, RESTORE_PENDING_FILE)

    /** The copied database file, the one a restore reads from. */
    val databaseFile: File
        get() = File(recoveredCurrent(), databaseName)

    /** The manifest of the copy, or null when there is no copy. */
    val manifest: HomeBackupManifest?
        get() = File(recoveredCurrent(), MANIFEST_FILE).takeIf { it.exists() }
            ?.let { HomeBackupManifest.fromJson(it.readText()) }

    /** A restore failed and has not been settled yet (by a later restore or by starting fresh). */
    val isRestorePending: Boolean
        get() = pendingMarker.exists()

    fun markRestorePending() {
        root.mkdirs()
        pendingMarker.writeText(clock().toString())
    }

    fun clearRestorePending() {
        pendingMarker.delete()
    }

    /** Copies the home as it is now, with the database still closed on [databaseVersion]. */
    fun capture(databaseVersion: Int, origin: HomeBackupOrigin) {
        recoveredCurrent()
        staging.deleteRecursively()
        if (!staging.mkdirs()) throw IOException("Could not create the backup folder")
        databaseFiles(context.getDatabasePath(databaseName)).filter { it.exists() }
            .forEach { it.copyTo(File(staging, it.name), overwrite = true) }
        if (!File(staging, databaseName).exists()) throw IOException("The database was not copied")
        File(staging, PREFERENCES_FILE).writeText(PreferencesSnapshot.capture(context))
        val wallpaper = File(context.filesDir, WallpaperSettings.CUSTOM_WALLPAPER_FILE)
        if (wallpaper.exists()) wallpaper.copyTo(File(staging, WALLPAPER_FILE), overwrite = true)
        val manifest = HomeBackupManifest(
            databaseVersion = databaseVersion,
            appVersionCode = appVersionCode(),
            createdAt = clock(),
            origin = origin,
            hasWallpaper = wallpaper.exists()
        )
        File(staging, MANIFEST_FILE).writeText(manifest.toJson())
        swapInStaging()
    }

    private fun swapInStaging() {
        previous.deleteRecursively()
        if (current.exists() && !current.renameTo(previous)) throw IOException("Could not set the old copy aside")
        if (!staging.renameTo(current)) {
            previous.renameTo(current)
            throw IOException("Could not keep the new copy")
        }
        previous.deleteRecursively()
    }

    /** Puts the previous copy back when a swap was cut short between its two renames. */
    private fun recoveredCurrent(): File {
        if (!current.exists() && previous.exists()) previous.renameTo(current)
        return current
    }

    private fun appVersionCode(): Long = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).longVersionCode
    }.getOrDefault(0L)

    companion object {
        const val ROOT_DIR = "db-backup"
        const val BEFORE_UPDATE_DIR = "before-update"
        const val PREFERENCES_FILE = "preferences.json"
        const val WALLPAPER_FILE = "wallpaper.jpg"
        const val MANIFEST_FILE = "manifest.json"
        private const val RESTORE_PENDING_FILE = "restore-pending"
        private const val STAGING_SUFFIX = ".new"
        private const val PREVIOUS_SUFFIX = ".old"
        private val DATABASE_SUFFIXES = listOf("", "-wal", "-shm")

        /** The database file and the `-wal` and `-shm` that go with it. */
        fun databaseFiles(database: File): List<File> =
            DATABASE_SUFFIXES.map { File(database.parentFile, database.name + it) }
    }
}
