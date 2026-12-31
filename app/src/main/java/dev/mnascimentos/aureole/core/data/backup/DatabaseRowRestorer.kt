package dev.mnascimentos.aureole.core.data.backup

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import java.io.File
import java.io.FileNotFoundException

/**
 * Brings the rows of a copied database into a database already on the current schema, table by table and column by
 * column: a column the copy does not have gets its default, a column the current schema dropped is left behind.
 * The copy itself is never opened: the rows are read from a throwaway duplicate, so SQLite can neither checkpoint
 * nor (on corruption) delete it. Everything happens in one transaction, with whatever the caller has to write along,
 * so a failure leaves the target untouched.
 */
internal object DatabaseRowRestorer {

    private val skippedTables = setOf("room_master_table", "android_metadata", "sqlite_sequence")

    /** Tables whose rows other tables point to come first, so their children never land without a parent. */
    private val parentTables = listOf("containers", "favorite_containers", "folders")

    fun restore(
        target: SupportSQLiteDatabase,
        copy: File,
        workDir: File,
        together: (SupportSQLiteDatabase) -> Unit = {}
    ) {
        if (!copy.exists()) throw FileNotFoundException("No copy to restore from")
        workDir.deleteRecursively()
        workDir.mkdirs()
        val duplicate = File(workDir, copy.name)
        HomeBackupStore.databaseFiles(copy).filter { it.exists() }
            .forEach { it.copyTo(File(workDir, it.name), overwrite = true) }
        try {
            SQLiteDatabase.openDatabase(duplicate.path, null, SQLiteDatabase.OPEN_READWRITE, DatabaseFiles.keepOnError)
                .use { source -> copyRows(source, target, together) }
        } finally {
            workDir.deleteRecursively()
        }
    }

    private fun copyRows(
        source: SQLiteDatabase,
        target: SupportSQLiteDatabase,
        together: (SupportSQLiteDatabase) -> Unit
    ) {
        val sourceTables = source.rawQuery(TABLES_SQL, null).use { it.strings() }.toSet()
        val targetTables = target.query(TABLES_SQL).use { it.strings() }
            .filterNot { it in skippedTables }
            .sortedBy { table -> parentTables.indexOf(table).let { if (it < 0) parentTables.size else it } }
        target.beginTransaction()
        try {
            target.execSQL("PRAGMA defer_foreign_keys = ON")
            targetTables.asReversed().forEach { table -> target.execSQL("DELETE FROM `$table`") }
            targetTables.filter { it in sourceTables }.forEach { table -> copyTable(source, target, table) }
            together(target)
            target.setTransactionSuccessful()
        } finally {
            target.endTransaction()
        }
    }

    private fun copyTable(source: SQLiteDatabase, target: SupportSQLiteDatabase, table: String) {
        val sourceColumns = source.rawQuery("PRAGMA table_info(`$table`)", null).use { it.strings(NAME_COLUMN) }
        val columns = target.query("PRAGMA table_info(`$table`)").use { it.strings(NAME_COLUMN) }
            .filter { it in sourceColumns }
        if (columns.isEmpty()) return
        val names = columns.joinToString { "`$it`" }
        val insert = "INSERT INTO `$table` ($names) VALUES (${columns.joinToString { "?" }})"
        source.rawQuery("SELECT $names FROM `$table`", null).use { rows ->
            while (rows.moveToNext()) {
                target.execSQL(insert, Array(columns.size) { rows.value(it) })
            }
        }
    }

    private fun Cursor.value(index: Int): Any? = when (getType(index)) {
        Cursor.FIELD_TYPE_INTEGER -> getLong(index)
        Cursor.FIELD_TYPE_FLOAT -> getDouble(index)
        Cursor.FIELD_TYPE_STRING -> getString(index)
        Cursor.FIELD_TYPE_BLOB -> getBlob(index)
        else -> null
    }

    private fun Cursor.strings(column: String? = null): List<String> {
        val index = column?.let { getColumnIndexOrThrow(it) } ?: 0
        return buildList { while (moveToNext()) add(getString(index)) }
    }

    private const val NAME_COLUMN = "name"
    private const val TABLES_SQL = "SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'"
}
