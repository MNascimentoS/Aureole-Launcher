package dev.mnascimentos.aureole.core.data.backup

import android.content.Context
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import dev.mnascimentos.aureole.core.data.backup.model.boundWidgetIds
import dev.mnascimentos.aureole.core.data.backup.model.withBoundWidgetsOnly
import dev.mnascimentos.aureole.core.data.repository.SystemSettings
import dev.mnascimentos.aureole.core.data.repository.WallpaperSettings
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.image.BlurredWallpaperCache
import java.io.File
import java.io.FileNotFoundException

/**
 * Puts a whole copy of the home back over the home in use: the groups, folders and favorites, every preference and
 * the custom wallpaper. A copy on an older database version goes through the migrations first, in a throwaway
 * database; when they fail, its rows come back column by column as they are. The database part is one transaction;
 * the caller keeps a copy of the home taken just before, to put it back if a later part fails.
 */
internal class HomeRestorer(
    private val context: Context,
    private val databaseName: String,
    private val currentVersion: Int,
    private val isWidgetBound: (Int) -> Boolean,
    private val build: (Context, String) -> RoomDatabase
) {

    private val workDir get() = File(context.cacheDir, RESTORE_WORK_DIR)

    fun restore(directory: File, target: SupportSQLiteDatabase) {
        val copy = File(directory, databaseName)
        val version = DatabaseFiles.readVersion(copy) ?: throw FileNotFoundException("No database in the copy")
        restoreDatabase(copy, version, target)
        val preferences = File(directory, HomeBackupStore.PREFERENCES_FILE).readText()
        val wallpaper = restoreWallpaper(File(directory, HomeBackupStore.WALLPAPER_FILE))
        PreferencesSnapshot.write(context, PreferencesSnapshot.decode(preferences)) { name, values ->
            adjusted(name, values, wallpaper)
        }
        keepBoundFolderWidgets(target)
    }

    private fun restoreDatabase(copy: File, version: Int, target: SupportSQLiteDatabase) {
        val migrated = if (version in FIRST_MIGRATED_VERSION until currentVersion) migratedCopy(copy) else null
        try {
            DatabaseRowRestorer.restore(target, migrated ?: copy, workDir)
        } finally {
            context.deleteDatabase(MIGRATION_DATABASE)
        }
    }

    /** The copy taken through the migrations to the current version, or null when they fail. */
    private fun migratedCopy(copy: File): File? {
        context.deleteDatabase(MIGRATION_DATABASE)
        val migrated = context.getDatabasePath(MIGRATION_DATABASE)
        HomeBackupStore.databaseFiles(copy).zip(HomeBackupStore.databaseFiles(migrated))
            .filter { (from, _) -> from.exists() }
            .forEach { (from, to) -> from.copyTo(to, overwrite = true) }
        val database = build(context, MIGRATION_DATABASE)
        val isMigrated = runCatching { database.openHelper.writableDatabase }.isSuccess
        database.close()
        return migrated.takeIf { isMigrated }
    }

    /** Puts the copied photo in place; without one, the photo of the home in use goes away with its settings. */
    private fun restoreWallpaper(copied: File): File? {
        val wallpaper = File(context.filesDir, WallpaperSettings.CUSTOM_WALLPAPER_FILE)
        if (copied.isFile) copied.copyTo(wallpaper, overwrite = true) else wallpaper.delete()
        BlurredWallpaperCache.clear(context)
        return wallpaper.takeIf { copied.isFile }
    }

    private fun adjusted(name: String, values: Map<String, Any>, wallpaper: File?): Map<String, Any> = when (name) {
        // The release notes already seen belong to this install, not to the copy.
        SystemSettings.PREFS_NAME -> {
            val current = context.getSharedPreferences(name, Context.MODE_PRIVATE).all
            values - KEYS_LAST_SEEN + KEYS_LAST_SEEN.mapNotNull { key -> current[key]?.let { key to it } }
        }
        // The photo lives in this install's files folder, whatever path the copy was taken on.
        WallpaperSettings.PREFS_NAME ->
            if (wallpaper == null) values else values + (KEY_WALLPAPER_PATH to wallpaper.absolutePath)
        WidgetRepository.PREFS_NAME -> withBoundWidgetsOnly(values, ::isWidgetIdsKey, isWidgetBound)
        else -> values
    }

    private fun keepBoundFolderWidgets(target: SupportSQLiteDatabase) {
        val folders = target.query("SELECT id, widget_ids FROM folders WHERE widget_ids != ''").use { rows ->
            buildList { while (rows.moveToNext()) add(rows.getString(0) to rows.getString(1)) }
        }
        folders.forEach { (id, ids) ->
            val bound = boundWidgetIds(ids, isWidgetBound)
            if (bound != ids) target.execSQL("UPDATE folders SET widget_ids = ? WHERE id = ?", arrayOf(bound, id))
        }
    }

    private fun isWidgetIdsKey(key: String): Boolean =
        key == WidgetRepository.KEY_TOP_WIDGET_IDS || key.startsWith("${WidgetRepository.KEY_WIDGET_IDS_PREFIX}_")

    private companion object {
        /** Version 1 has no migration; a copy on it comes back column by column. */
        const val FIRST_MIGRATED_VERSION = 2
        const val MIGRATION_DATABASE = "aureole_restore_migration.db"
        const val RESTORE_WORK_DIR = "home-restore"
        val KEYS_LAST_SEEN = setOf(
            SystemSettings.KEY_LAST_SEEN_VERSION_CODE,
            SystemSettings.KEY_LAST_SEEN_RELEASE_NOTES_VERSION
        )
        const val KEY_WALLPAPER_PATH = WallpaperSettings.KEY_CUSTOM_WALLPAPER_PATH
    }
}
