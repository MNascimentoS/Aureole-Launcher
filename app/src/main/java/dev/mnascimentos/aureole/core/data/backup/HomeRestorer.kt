package dev.mnascimentos.aureole.core.data.backup

import android.content.Context
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import dev.mnascimentos.aureole.core.data.backup.model.boundWidgetIds
import dev.mnascimentos.aureole.core.data.backup.model.withBoundWidgetsOnly
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.SystemSettings
import dev.mnascimentos.aureole.core.data.repository.WallpaperSettings
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.data.repository.homeLayoutsFromPreferences
import dev.mnascimentos.aureole.core.data.repository.isWidgetIdsKey
import dev.mnascimentos.aureole.core.image.BlurredWallpaperCache
import java.io.File
import java.io.FileNotFoundException

/**
 * Puts a whole copy of the home back over the home in use: the grid with its groups, folders and favorites, every
 * preference and the custom wallpaper. A copy on an older database version goes through the migrations first, in a
 * throwaway database; when they fail, its rows come back column by column as they are. A copy from when the grid was
 * kept in the preferences has it moved to the database along with the rows. The database part is one transaction; the
 * caller keeps a copy of the home taken just before, to put it back if a later part fails.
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
        // Read before anything changes: a copy without them is refused with the home untouched.
        val preferences = PreferencesSnapshot.decode(File(directory, HomeBackupStore.PREFERENCES_FILE).readText())
        restoreDatabase(copy, version, target) {
            keepGridOfPreferences(it, preferences[GridRepository.PREFS_NAME].orEmpty())
            keepBoundFolderWidgets(it)
        }
        val wallpaper = restoreWallpaper(File(directory, HomeBackupStore.WALLPAPER_FILE))
        PreferencesSnapshot.write(context, preferences) { name, values ->
            adjusted(name, values, wallpaper)
        }
    }

    private fun restoreDatabase(
        copy: File,
        version: Int,
        target: SupportSQLiteDatabase,
        together: (SupportSQLiteDatabase) -> Unit
    ) {
        val migrated = if (version in FIRST_MIGRATED_VERSION until currentVersion) migratedCopy(copy) else null
        try {
            DatabaseRowRestorer.restore(target, migrated ?: copy, workDir, together)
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
        // The grid is in the database already; left here it would be taken for one not moved yet.
        GridRepository.PREFS_NAME -> values - GridRepository.LAYOUT_KEYS
        WidgetRepository.PREFS_NAME -> withBoundWidgetsOnly(values, ::isWidgetIdsKey, isWidgetBound)
        else -> values
    }

    /** Takes the grid from the [values] of the preferences when the rows of the copy brought none. */
    private fun keepGridOfPreferences(target: SupportSQLiteDatabase, values: Map<String, Any>) {
        val hasGrid = target.query("SELECT 1 FROM home_layouts LIMIT 1").use { it.moveToFirst() }
        if (hasGrid) return
        homeLayoutsFromPreferences(values).forEach { row ->
            target.execSQL(
                "INSERT INTO home_layouts (orientation, items_json, last_good_json, unreadable_json) " +
                    "VALUES (?, ?, ?, ?)",
                arrayOf(row.orientation, row.itemsJson, row.lastGoodJson, row.unreadableJson)
            )
        }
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
