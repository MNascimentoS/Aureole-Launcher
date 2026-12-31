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

    /**
     * Runs [block] on a throwaway duplicate of the copied database [copy] (with its `-wal` and `-shm`) made in
     * [workDir], so SQLite never opens, migrates or deletes the copy itself. [workDir] is emptied before and after.
     */
    fun <T> readDuplicate(copy: File, workDir: File, block: (SQLiteDatabase) -> T): T {
        workDir.deleteRecursively()
        workDir.mkdirs()
        val duplicate = File(workDir, copy.name)
        HomeBackupStore.databaseFiles(copy).filter { it.exists() }
            .forEach { it.copyTo(File(workDir, it.name), overwrite = true) }
        return try {
            SQLiteDatabase.openDatabase(duplicate.path, null, SQLiteDatabase.OPEN_READWRITE, keepOnError).use(block)
        } finally {
            workDir.deleteRecursively()
        }
    }
}
