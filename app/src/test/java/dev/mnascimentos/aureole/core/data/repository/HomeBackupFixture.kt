package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.core.content.edit
import androidx.sqlite.db.SupportSQLiteDatabase
import dev.mnascimentos.aureole.core.data.backup.HomeBackupStore
import dev.mnascimentos.aureole.core.data.backup.PreferencesSnapshot
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import org.junit.Assert.assertEquals
import java.io.File

/** A real home database on disk with one group, one folder and one favorite, plus the files a home copy reads. */
internal class HomeBackupFixture(private val context: Context) {

    val database: AppDatabase = AppDatabase.buildDatabase(context, DB_NAME)
    var now = FIRST_TIME
    var restoredCalls = 0
    var boundWidgets: Set<Int> = setOf(KEPT_WIDGET, GONE_WIDGET)

    val config = HomeBackupConfig(
        databaseName = DB_NAME,
        clock = { now },
        isWidgetBound = { it in boundWidgets }
    )
    val repository = HomeBackupRepository(
        context = context,
        database = database,
        onRestored = { restoredCalls++ },
        config = config
    )

    val db: SupportSQLiteDatabase get() = database.openHelper.writableDatabase
    val root: File get() = File(context.filesDir, HomeBackupStore.ROOT_DIR)
    val wallpaper: File get() = File(context.filesDir, WallpaperSettings.CUSTOM_WALLPAPER_FILE)
    val gridPrefs get() = context.getSharedPreferences(GridRepository.PREFS_NAME, Context.MODE_PRIVATE)
    val widgetPrefs get() = context.getSharedPreferences(WidgetRepository.PREFS_NAME, Context.MODE_PRIVATE)

    /** The saved portrait layout, as a list with it or with nothing. */
    val grid: List<String> get() = db.column("SELECT items_json FROM home_layouts WHERE orientation = 'PORTRAIT'")

    private fun saveGrid(json: String) = db.execSQL(
        "INSERT OR REPLACE INTO home_layouts (orientation, items_json) VALUES ('PORTRAIT', ?)",
        arrayOf(json)
    )

    fun close() {
        database.close()
        context.deleteDatabase(DB_NAME)
        root.deleteRecursively()
        wallpaper.delete()
        PreferencesSnapshot.homePrefsFiles.forEach { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE).edit(commit = true) { clear() }
        }
    }

    /** The home the copies are taken of. */
    fun seedHome() {
        db.seedHome()
        saveGrid(GRID_JSON)
        widgetPrefs.edit(commit = true) {
            putString(WidgetRepository.KEY_TOP_WIDGET_IDS, "$KEPT_WIDGET,$GONE_WIDGET")
            putFloat(ROW_HEIGHT_KEY, ROW_HEIGHT)
        }
        wallpaper.writeBytes(WALLPAPER_BYTES)
    }

    /** Changes every part of the home, so a restore has something to undo. */
    fun messUpHome() {
        db.execSQL("DELETE FROM container_items")
        db.execSQL("DELETE FROM folder_items")
        db.execSQL("DELETE FROM folders")
        db.execSQL("DELETE FROM containers")
        db.execSQL("DELETE FROM container_favorite_items")
        saveGrid("[]")
        widgetPrefs.edit(commit = true) { clear() }
        wallpaper.delete()
    }

    fun assertHomeKept() {
        db.assertHomeKept()
        assertEquals(listOf(GRID_JSON), grid)
        assertEquals(emptyMap<String, Any>(), gridPrefs.all)
        assertEquals(ROW_HEIGHT, widgetPrefs.getFloat(ROW_HEIGHT_KEY, 0f))
        assertEquals(WALLPAPER_BYTES.toList(), wallpaper.readBytes().toList())
    }

    companion object {
        const val DB_NAME = "backup_home.db"
        const val FIRST_TIME = 1_000L
        const val SECOND_TIME = 2_000L
        const val THIRD_TIME = 3_000L
        const val GRID_KEY = "grid_items_portrait_json"
        const val GRID_JSON = "[{\"id\":\"group_1\"}]"
        const val ROW_HEIGHT_KEY = "widget_row_height"
        const val ROW_HEIGHT = 180f
        const val KEPT_WIDGET = 11
        const val GONE_WIDGET = 12
        private const val GROUP_ID = "group_1"
        private const val FOLDER_ID = "folder_1"
        private const val FAVORITES_ID = "favorites_1"
        val WALLPAPER_BYTES = byteArrayOf(1, 2, 3, 4)

        /** One group with one folder, and one favorite; written with columns every version since 3 has. */
        fun SupportSQLiteDatabase.seedHome() {
            execSQL(
                "INSERT INTO containers (id, title, position, orientation, is_background_enabled, is_expand_cell, " +
                    "show_add_folder_button, show_folder_labels, is_grid_folder_enabled, hide_text, stroke_enabled, " +
                    "folder_stroke_enabled, created_at) VALUES ('$GROUP_ID', 'Work', 0, 'PORTRAIT', 1, 0, 1, 1, 0, " +
                    "0, 0, 0, 1)"
            )
            execSQL(
                "INSERT INTO folders (id, panel_id, name, display_as_grid, created_at) " +
                    "VALUES ('$FOLDER_ID', '$GROUP_ID', 'Social', 1, 1)"
            )
            execSQL(
                "INSERT INTO folder_items (id, folder_id, package_name, item_order) VALUES (1, '$FOLDER_ID', 'a.b', 0)"
            )
            execSQL(
                "INSERT INTO container_items (id, panel_id, item_type, package_name, folder_id, order_index) " +
                    "VALUES ('item_folder', '$GROUP_ID', 'FOLDER', NULL, '$FOLDER_ID', 0)"
            )
            execSQL("INSERT INTO favorite_containers (id, created_at) VALUES ('$FAVORITES_ID', 1)")
            execSQL(
                "INSERT INTO container_favorite_items (id, container_id, package_name, item_order) " +
                    "VALUES (1, '$FAVORITES_ID', 'c.d', 0)"
            )
        }

        fun SupportSQLiteDatabase.assertHomeKept() {
            assertEquals(listOf("Work"), column("SELECT title FROM containers"))
            assertEquals(listOf("Social"), column("SELECT name FROM folders"))
            assertEquals(listOf("a.b"), column("SELECT package_name FROM folder_items WHERE folder_id = '$FOLDER_ID'"))
            assertEquals(
                listOf(FOLDER_ID),
                column("SELECT folder_id FROM container_items WHERE panel_id = '$GROUP_ID'")
            )
            assertEquals(listOf("c.d"), column("SELECT package_name FROM container_favorite_items"))
        }

        fun SupportSQLiteDatabase.column(sql: String): List<String> =
            query(sql).use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.getString(0)) } }
    }
}
