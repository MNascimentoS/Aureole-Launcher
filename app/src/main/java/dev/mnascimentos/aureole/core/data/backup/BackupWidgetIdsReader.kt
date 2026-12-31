package dev.mnascimentos.aureole.core.data.backup

import android.database.sqlite.SQLiteDatabase
import dev.mnascimentos.aureole.core.data.model.parseWidgetIds
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.data.repository.isWidgetIdsKey
import java.io.File
import java.io.IOException

/**
 * Reads the widget ids a copy of the home holds: the widget lists of its preferences (groups and the old widget row)
 * and the widgets of its folders. The copied database is read from a throwaway duplicate in [workDir], as the
 * backup detail does. A copy without its preferences or its database throws, as does one that cannot be read.
 */
internal class BackupWidgetIdsReader(
    private val databaseName: String,
    private val workDir: File
) {

    fun read(directory: File): Set<Int> {
        val preferences = File(directory, HomeBackupStore.PREFERENCES_FILE)
        val database = File(directory, databaseName)
        if (!preferences.isFile || !database.isFile) throw IOException("Incomplete backup in ${directory.name}")
        val widgetValues = PreferencesSnapshot.decode(preferences.readText())[WidgetRepository.PREFS_NAME].orEmpty()
        val inPreferences = widgetValues.filterKeys(::isWidgetIdsKey).values
            .filterIsInstance<String>()
            .flatMap(::parseWidgetIds)
        val inFolders = DatabaseFiles.readDuplicate(database, workDir) { it.folderWidgetIds() }
        return (inPreferences + inFolders).toSet()
    }

    /** The widgets of every folder; none when the copy is from before folders held widgets. */
    private fun SQLiteDatabase.folderWidgetIds(): List<Int> {
        val hasColumn = rawQuery("PRAGMA table_info($FOLDERS_TABLE)", null).use { columns ->
            generateSequence { if (columns.moveToNext()) columns.getString(NAME_COLUMN) else null }
                .any { it == WIDGET_IDS_COLUMN }
        }
        if (!hasColumn) return emptyList()
        return rawQuery("SELECT $WIDGET_IDS_COLUMN FROM $FOLDERS_TABLE", null).use { rows ->
            buildList { while (rows.moveToNext()) addAll(parseWidgetIds(rows.getString(0))) }
        }
    }

    private companion object {
        const val FOLDERS_TABLE = "folders"
        const val WIDGET_IDS_COLUMN = "widget_ids"

        /** Index of the column name in the rows of `PRAGMA table_info`. */
        const val NAME_COLUMN = 1
    }
}
