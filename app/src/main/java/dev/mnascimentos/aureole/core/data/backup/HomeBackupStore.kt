package dev.mnascimentos.aureole.core.data.backup

import android.content.Context
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupManifest
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.data.repository.WallpaperSettings
import java.io.File
import java.io.IOException

/**
 * A copy of the home in `filesDir/db-backup/<slot>/`: the database file with its `-wal` and `-shm`, the preferences
 * as JSON, the custom wallpaper when there is one and a manifest. Each slot keeps only its last copy, and the previous
 * one is deleted only after the new one is fully written. The [BEFORE_UPDATE_DIR] slot holds the copy taken before
 * the database is opened on a new version; [LATEST_DIR] the one made by hand or before a restore.
 */
internal class HomeBackupStore(
    private val context: Context,
    private val databaseName: String,
    private val slot: String = BEFORE_UPDATE_DIR,
    private val clock: () -> Long = System::currentTimeMillis
) {

    private val root get() = File(context.filesDir, ROOT_DIR)
    private val current get() = File(root, slot)
    private val staging get() = File(root, "$slot$STAGING_SUFFIX")
    private val previous get() = File(root, "$slot$PREVIOUS_SUFFIX")
    private val pendingMarker get() = File(root, RESTORE_PENDING_FILE)

    /** The folder of the copy in this slot (it may not exist). */
    val directory: File
        get() = recoveredCurrent()

    /** The copied database file, the one a restore reads from. */
    val databaseFile: File
        get() = File(recoveredCurrent(), databaseName)

    /** The folder [stage] writes to (it may not exist). */
    val staged: File
        get() = staging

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

    /** Copies the home as it is now, with the database files settled on [databaseVersion]. */
    fun capture(databaseVersion: Int, origin: HomeBackupOrigin) {
        stage(databaseVersion, origin)
        commitStaged()
    }

    /**
     * Writes a copy of the home as it is now beside the current one, without replacing it yet: [commitStaged] makes it
     * the copy of the slot, [discardStaged] drops it. Returns the folder of the staged copy.
     */
    fun stage(databaseVersion: Int, origin: HomeBackupOrigin): File {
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
        return staging
    }

    /** Puts files already written to the staging folder in place as the copy of the slot. */
    fun adoptStaged(write: (File) -> Unit) {
        recoveredCurrent()
        staging.deleteRecursively()
        if (!staging.mkdirs()) throw IOException("Could not create the backup folder")
        runCatching { write(staging) }.onFailure { discardStaged() }.getOrThrow()
        commitStaged()
    }

    /** Makes the staged copy the copy of the slot; the previous one is deleted only once the new one is in place. */
    fun commitStaged() {
        if (!staging.exists()) throw IOException("No staged copy")
        previous.deleteRecursively()
        val problem = when {
            current.exists() && !current.renameTo(previous) -> "Could not set the old copy aside"
            !staging.renameTo(current) -> {
                previous.renameTo(current)
                "Could not keep the new copy"
            }
            else -> null
        }
        if (problem != null) throw IOException(problem)
        previous.deleteRecursively()
    }

    /** Drops the staged copy; the copy of the slot stays as it was. */
    fun discardStaged() {
        staging.deleteRecursively()
    }

    /** Deletes the copy of the slot. */
    fun delete() {
        staging.deleteRecursively()
        previous.deleteRecursively()
        current.deleteRecursively()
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
        const val LATEST_DIR = "latest"
        const val IMPORTED_DIR = "imported"
        const val PREFERENCES_FILE = "preferences.json"
        const val WALLPAPER_FILE = "wallpaper.jpg"
        const val MANIFEST_FILE = "manifest.json"
        const val RESTORE_PENDING_FILE = "restore-pending"
        const val RESTORE_RUNNING_FILE = "restore-running"
        const val STAGING_SUFFIX = ".new"
        const val PREVIOUS_SUFFIX = ".old"
        private val DATABASE_SUFFIXES = listOf("", "-wal", "-shm")

        /** The database file and the `-wal` and `-shm` that go with it. */
        fun databaseFiles(database: File): List<File> =
            DATABASE_SUFFIXES.map { File(database.parentFile, database.name + it) }
    }
}
