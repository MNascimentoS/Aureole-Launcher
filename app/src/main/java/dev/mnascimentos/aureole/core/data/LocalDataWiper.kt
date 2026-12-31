package dev.mnascimentos.aureole.core.data

import android.appwidget.AppWidgetHost
import android.content.Context
import androidx.core.content.edit
import dev.mnascimentos.aureole.core.data.backup.HomeBackupStore
import dev.mnascimentos.aureole.core.data.backup.PreferencesSnapshot
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.repository.ClockConfigRepository
import dev.mnascimentos.aureole.core.data.repository.FolderRepository
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.SettingsAreaMigration
import dev.mnascimentos.aureole.core.data.repository.WALLPAPER_STASH_FILE_NAMES
import dev.mnascimentos.aureole.core.data.repository.WallpaperSettings
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.image.BlurredWallpaperCache
import timber.log.Timber
import java.io.File

/**
 * The single list of everything the factory reset erases: every preference file (the repositories' files, the same
 * list the home backup saves, plus the default file), both databases, the cache, the custom photo and its blur, the
 * wallpaper files and the widget ids held by the system for this launcher. The last backup copy in
 * `filesDir/db-backup/` and the last home backups (`latest` and `before-update`) stay, so "Backup & restore" still has
 * something to restore; the restore markers and the imported copy go, so the app opens from zero. A failure in
 * one item is logged and the others still run. A new preference file must be added to [prefsFileNames].
 */
class LocalDataWiper(
    private val context: Context,
    private val database: () -> AppDatabase = { AppDatabase.getInstance(context) },
    private val deleteHost: () -> Unit = { AppWidgetHost(context, APPWIDGET_HOST_ID).deleteHost() }
) {

    /** Every preference file the app owns, from the constants of the repositories and the home backup list. */
    val prefsFileNames: List<String>
        get() = (
            listOf(
                GridRepository.PREFS_NAME,
                ClockConfigRepository.PREFS_NAME,
                WidgetRepository.PREFS_NAME,
                FolderRepository.PREFS_NAME,
                SettingsAreaMigration.LEGACY_PREFS_NAME,
                "${context.packageName}_preferences"
            ) + SettingsAreaMigration.areaPrefsNames + PreferencesSnapshot.homePrefsFiles
            ).distinct()

    /** Erases the local data; each step is isolated so one failure does not leave the rest behind. */
    fun wipe() {
        step("clear Room") { database().clearAllTables() }
        step("delete app database") { context.deleteDatabase(AppDatabase.DATABASE_NAME) }
        step("delete folders database") { context.deleteDatabase(FOLDERS_DATABASE_NAME) }
        step("clear preferences") {
            prefsFileNames.forEach { name ->
                step("clear $name") {
                    context.getSharedPreferences(name, Context.MODE_PRIVATE).edit(commit = true) { clear() }
                }
            }
        }
        step("delete cache") { context.cacheDir.deleteRecursively() }
        step("delete wallpaper") { File(context.filesDir, WallpaperSettings.CUSTOM_WALLPAPER_FILE).delete() }
        step("delete blur") { BlurredWallpaperCache.clear(context) }
        WALLPAPER_STASH_FILE_NAMES.forEach { name ->
            step("delete $name") { File(context.filesDir, name).delete() }
        }
        step("delete restore markers and imported copy") { wipeBackupLeftovers() }
        step("release widget ids") { deleteHost() }
    }

    private fun wipeBackupLeftovers() {
        val root = File(context.filesDir, HomeBackupStore.ROOT_DIR)
        listOf(HomeBackupStore.RESTORE_PENDING_FILE, HomeBackupStore.RESTORE_RUNNING_FILE).forEach { name ->
            File(root, name).delete()
        }
        listOf("", HomeBackupStore.STAGING_SUFFIX, HomeBackupStore.PREVIOUS_SUFFIX).forEach { suffix ->
            File(root, HomeBackupStore.IMPORTED_DIR + suffix).deleteRecursively()
        }
    }

    private fun step(what: String, block: () -> Unit) {
        runCatching(block).onFailure { Timber.tag(TAG).w(it, "Factory reset: could not %s", what) }
    }

    companion object {
        /** The id of the widget host of the launcher. */
        const val APPWIDGET_HOST_ID = WidgetRepository.APPWIDGET_HOST_ID
        const val FOLDERS_DATABASE_NAME = "aureole_folders.db"
        private const val TAG = "LocalDataWiper"
    }
}
