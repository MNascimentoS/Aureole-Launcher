package dev.mnascimentos.aureole.core.data.backup

import android.database.sqlite.SQLiteDatabase
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupContents
import dev.mnascimentos.aureole.core.data.backup.model.homeWidgetCount
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.data.repository.isWidgetIdsKey
import java.io.File

/**
 * Counts what a copy of the home holds, for the backup detail. The copied database is never opened: the counts are
 * read from a throwaway duplicate in [workDir], as a restore does, so SQLite cannot touch the copy. A table the copy
 * does not have counts as none.
 */
internal class HomeBackupContentsReader(
    private val databaseName: String,
    private val workDir: File
) {

    fun read(directory: File): HomeBackupContents {
        val counts = countRows(File(directory, databaseName))
        val preferences = File(directory, HomeBackupStore.PREFERENCES_FILE)
        val widgetValues = preferences.takeIf { it.isFile }
            ?.let { PreferencesSnapshot.decode(it.readText())[WidgetRepository.PREFS_NAME] }
            .orEmpty()
        return HomeBackupContents(
            groups = counts[GROUPS_TABLE] ?: 0,
            folders = counts[FOLDERS_TABLE] ?: 0,
            favorites = counts[FAVORITES_TABLE] ?: 0,
            widgets = homeWidgetCount(widgetValues, ::isWidgetIdsKey),
            hasWallpaper = File(directory, HomeBackupStore.WALLPAPER_FILE).isFile
        )
    }

    private fun countRows(copy: File): Map<String, Int> {
        if (!copy.exists()) return emptyMap()
        return DatabaseFiles.readDuplicate(copy, workDir) { source ->
            COUNTED_TABLES.associateWith { table -> source.count(table) }
        }
    }

    private fun SQLiteDatabase.count(table: String): Int =
        runCatching { rawQuery("SELECT COUNT(*) FROM $table", null).use { if (it.moveToFirst()) it.getInt(0) else 0 } }
            .getOrDefault(0)

    private companion object {
        const val GROUPS_TABLE = "containers"
        const val FOLDERS_TABLE = "folders"
        const val FAVORITES_TABLE = "container_favorite_items"
        val COUNTED_TABLES = listOf(GROUPS_TABLE, FOLDERS_TABLE, FAVORITES_TABLE)
    }
}
