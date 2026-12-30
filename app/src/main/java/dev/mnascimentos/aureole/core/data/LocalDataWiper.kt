package dev.mnascimentos.aureole.core.data

import android.appwidget.AppWidgetHost
import android.content.Context
import androidx.core.content.edit
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.repository.ClockConfigRepository
import dev.mnascimentos.aureole.core.data.repository.FolderRepository
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.SettingsAreaMigration
import dev.mnascimentos.aureole.core.data.repository.WallpaperSettings
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.image.BlurredWallpaperCache
import timber.log.Timber
import java.io.File

/**
 * The single list of everything the factory reset erases: every preference file, both databases, the cache, the
 * custom photo and its blur, and the widget ids held by the system for this launcher. The last backup copy in
 * `filesDir/db-backup/` is left alone on purpose. A new preference file must be added to [prefsFileNames].
 */
class LocalDataWiper(
    private val context: Context,
    private val database: () -> AppDatabase = { AppDatabase.getInstance(context) },
    private val deleteHost: () -> Unit = { AppWidgetHost(context, APPWIDGET_HOST_ID).deleteHost() }
) {

    /** Every preference file the app owns, from the constants of the repositories. */
    val prefsFileNames: List<String>
        get() = listOf(
            GridRepository.PREFS_NAME,
            ClockConfigRepository.PREFS_NAME,
            WidgetRepository.PREFS_NAME,
            FolderRepository.PREFS_NAME,
            SettingsAreaMigration.LEGACY_PREFS_NAME,
            "${context.packageName}_preferences"
        ) + SettingsAreaMigration.areaPrefsNames

    /** Erases the local data; each step is isolated so one failure does not leave the rest behind. */
    fun wipe() {
        step("Error clearing Room database") { database().clearAllTables() }
        context.deleteDatabase(AppDatabase.DATABASE_NAME)
        context.deleteDatabase(FOLDERS_DATABASE_NAME)
        step("Error releasing the widget host") { deleteHost() }

        prefsFileNames.forEach { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE).edit(commit = true) { clear() }
        }

        context.cacheDir.deleteRecursively()
        File(context.filesDir, WallpaperSettings.CUSTOM_WALLPAPER_FILE).delete()
        BlurredWallpaperCache.clear(context)
    }

    private fun step(message: String, block: () -> Unit) {
        runCatching(block).onFailure { Timber.tag(TAG).w(it, message) }
    }

    companion object {
        /** The id of the widget host of the launcher. */
        const val APPWIDGET_HOST_ID = 1024
        internal const val FOLDERS_DATABASE_NAME = "aureole_folders.db"
        private const val TAG = "LocalDataWiper"
    }
}
