package dev.mnascimentos.aureole.core.data.backup

import android.database.DatabaseErrorHandler
import android.database.sqlite.SQLiteDatabase
import java.io.File

/** Reading database files without migrating them and without letting SQLite delete them. */
internal object DatabaseFiles {

    /** SQLite's default handler deletes a corrupt file; a home database or its copy must never be deleted that way. */
    val keepOnError: DatabaseErrorHandler = DatabaseErrorHandler { }

    /** The `user_version` of a closed database file, without migrating it; null when it is missing or unreadable. */
    fun readVersion(file: File): Int? {
        if (!file.exists()) return null
        return runCatching {
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY, keepOnError).use { it.version }
        }.getOrNull()
    }
}
