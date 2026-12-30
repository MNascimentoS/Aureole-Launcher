package dev.mnascimentos.aureole.core.data.backup

import android.content.Context
import androidx.core.content.edit
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.platform.app.InstrumentationRegistry
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryEvent
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.WallpaperSettings
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class DatabaseOpenGuardTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val telemetry = RecordingTelemetry()
    private val opened = mutableListOf<AppDatabase>()

    @After
    fun tearDown() {
        opened.forEach { it.close() }
        context.deleteDatabase(DB_NAME)
        File(context.filesDir, HomeBackupStore.ROOT_DIR).deleteRecursively()
        File(context.filesDir, WallpaperSettings.CUSTOM_WALLPAPER_FILE).delete()
        context.getSharedPreferences(GridRepository.PREFS_NAME, Context.MODE_PRIVATE).edit(commit = true) { clear() }
    }

    @Test
    fun `when the migration is missing, should bring the group, the folder and the favorite back from the copy`() {
        helper.createDatabase(DB_NAME, OLD_VERSION).use { it.seedHome() }

        val result = guard().open()

        assertEquals(DatabaseRecoveryState.Restored, result.state)
        result.database.openHelper.writableDatabase.assertHomeKept()
        assertEquals(
            listOf(DatabaseRecoveryEvent.MIGRATION_FAILED, DatabaseRecoveryEvent.RESTORE_SUCCEEDED),
            telemetry.events.map { it.event }
        )
        assertTrue(telemetry.events.all { it.fromVersion == OLD_VERSION && it.toVersion == CURRENT_VERSION })
        assertFalse(HomeBackupStore(context, DB_NAME).isRestorePending)
    }

    @Test
    fun `when restoring, should give a column the old version lacks its default value`() {
        helper.createDatabase(DB_NAME, OLD_VERSION).use { it.seedHome() }

        val database = guard().open().database.openHelper.writableDatabase

        assertEquals(listOf("1"), database.column("SELECT opens_expanded FROM folders WHERE id = '$FOLDER_ID'"))
    }

    @Test
    fun `when opening an older version, should copy the database, the preferences and the wallpaper first`() {
        helper.createDatabase(DB_NAME, OLD_VERSION).use { it.seedHome() }
        context.getSharedPreferences(GridRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit(commit = true) { putString(GRID_KEY, GRID_JSON) }
        File(context.filesDir, WallpaperSettings.CUSTOM_WALLPAPER_FILE).writeBytes(WALLPAPER_BYTES)

        val result = guard(withMigrations = true).open()

        assertEquals(DatabaseRecoveryState.Unchanged, result.state)
        val store = HomeBackupStore(context, DB_NAME)
        val manifest = store.manifest
        assertEquals(OLD_VERSION, manifest?.databaseVersion)
        assertEquals(HomeBackupOrigin.BEFORE_UPDATE, manifest?.origin)
        assertEquals(true, manifest?.hasWallpaper)
        assertEquals(OLD_VERSION, DatabaseFiles.readVersion(store.databaseFile))
        val backupDir = store.databaseFile.parentFile!!
        assertArrayEquals(WALLPAPER_BYTES, File(backupDir, HomeBackupStore.WALLPAPER_FILE).readBytes())
        val prefs = PreferencesSnapshot.decode(File(backupDir, HomeBackupStore.PREFERENCES_FILE).readText())
        assertEquals(GRID_JSON, prefs.getValue(GridRepository.PREFS_NAME)[GRID_KEY])
        assertTrue(telemetry.events.isEmpty())
    }

    @Test
    fun `when the database is already on the current version, should open it without taking a copy`() {
        helper.createDatabase(DB_NAME, CURRENT_VERSION).close()

        val result = guard().open()

        assertEquals(DatabaseRecoveryState.Unchanged, result.state)
        assertNull(HomeBackupStore(context, DB_NAME).manifest)
    }

    @Test
    fun `when the restore fails, should keep the copy intact and retry it on the next launch`() {
        helper.createDatabase(DB_NAME, OLD_VERSION).use {
            it.seedHome()
            // A folder item whose folder is gone breaks the foreign keys of the current schema.
            it.execSQL("INSERT INTO folder_items (folder_id, package_name, item_order) VALUES ('gone', 'x.y', 0)")
        }
        val original = context.getDatabasePath(DB_NAME).readBytes()

        val first = guard().open()

        assertEquals(DatabaseRecoveryState.Failed, first.state)
        val store = HomeBackupStore(context, DB_NAME)
        assertArrayEquals(original, store.databaseFile.readBytes())
        assertTrue(store.isRestorePending)
        assertEquals(
            emptyList<String>(),
            first.database.openHelper.writableDatabase.column("SELECT id FROM containers")
        )
        assertEquals(DatabaseRecoveryEvent.RESTORE_FAILED, telemetry.events.last().event)
        first.database.close()

        val next = guard()
        assertEquals(DatabaseRecoveryState.Failed, next.open().state)

        next.startFresh()
        assertFalse(store.isRestorePending)
        assertArrayEquals(original, store.databaseFile.readBytes())
        assertEquals(DatabaseRecoveryState.Unchanged, guard().open().state)
    }

    @Test
    fun `when the restore is tried again, should replace the rows instead of doubling them`() {
        helper.createDatabase(DB_NAME, OLD_VERSION).use { it.seedHome() }
        val guard = guard()
        val database = guard.open().database

        assertEquals(DatabaseRecoveryState.Restored, guard.retry(database))
        database.openHelper.writableDatabase.assertHomeKept()
    }

    @Test
    fun `when no copy can be kept, should leave the old database where it was`() {
        helper.createDatabase(DB_NAME, OLD_VERSION).use { it.seedHome() }
        File(context.filesDir, HomeBackupStore.ROOT_DIR).writeText("not a folder")

        val outcome = runCatching { guard().open() }

        assertTrue(outcome.isFailure)
        assertEquals(OLD_VERSION, DatabaseFiles.readVersion(context.getDatabasePath(DB_NAME)))
        assertEquals(
            listOf(
                DatabaseRecoveryEvent.BACKUP_FAILED,
                DatabaseRecoveryEvent.MIGRATION_FAILED,
                DatabaseRecoveryEvent.BACKUP_FAILED
            ),
            telemetry.events.map { it.event }
        )
    }

    /** A guard whose build makes a fresh database each time, with the real migrations or with none. */
    private fun guard(withMigrations: Boolean = false) =
        DatabaseOpenGuard(context, DB_NAME, CURRENT_VERSION, telemetry) {
            val database = if (withMigrations) {
                AppDatabase.buildDatabase(context, DB_NAME)
            } else {
                Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME).build()
            }
            database.also { opened += it }
        }

    private fun SupportSQLiteDatabase.seedHome() {
        execSQL(
            "INSERT INTO containers (id, title, position, orientation, is_background_enabled, is_expand_cell, " +
                "show_add_folder_button, show_folder_labels, is_grid_folder_enabled, hide_text, stroke_enabled, " +
                "folder_stroke_enabled, created_at) VALUES ('$GROUP_ID', 'Work', 0, 'PORTRAIT', 1, 0, 1, 1, 0, 0, " +
                "0, 0, 1)"
        )
        execSQL(
            "INSERT INTO folders (id, panel_id, name, display_as_grid, created_at) " +
                "VALUES ('$FOLDER_ID', '$GROUP_ID', 'Social', 1, 1)"
        )
        execSQL("INSERT INTO folder_items (id, folder_id, package_name, item_order) VALUES (1, '$FOLDER_ID', 'a.b', 0)")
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

    private fun SupportSQLiteDatabase.assertHomeKept() {
        assertEquals(listOf("Work"), column("SELECT title FROM containers"))
        assertEquals(listOf("Social"), column("SELECT name FROM folders"))
        assertEquals(listOf("a.b"), column("SELECT package_name FROM folder_items WHERE folder_id = '$FOLDER_ID'"))
        assertEquals(listOf(FOLDER_ID), column("SELECT folder_id FROM container_items WHERE panel_id = '$GROUP_ID'"))
        assertEquals(listOf("c.d"), column("SELECT package_name FROM container_favorite_items"))
    }

    private fun SupportSQLiteDatabase.column(sql: String): List<String> =
        query(sql).use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.getString(0)) } }

    private class RecordingTelemetry : TelemetryLogger {
        data class Entry(val event: DatabaseRecoveryEvent, val fromVersion: Int, val toVersion: Int)

        val events = mutableListOf<Entry>()

        override fun logTlsPinningFailure(
            domain: String,
            reason: String,
            expectedPins: List<String>,
            details: Map<String, String>
        ) = Unit

        override fun logSecurityEvent(eventName: String, params: Map<String, String>) = Unit

        override fun logDatabaseRecovery(
            event: DatabaseRecoveryEvent,
            fromVersion: Int,
            toVersion: Int,
            error: Throwable?
        ) {
            events += Entry(event, fromVersion, toVersion)
        }

        override fun logHandledFailure(place: String, errorType: String) = Unit
    }

    private companion object {
        const val DB_NAME = "guarded_home.db"
        const val OLD_VERSION = 8
        const val CURRENT_VERSION = 9
        const val GROUP_ID = "group_1"
        const val FOLDER_ID = "folder_1"
        const val FAVORITES_ID = "favorites_1"
        const val GRID_KEY = "grid_items_portrait_json"
        const val GRID_JSON = "[{\"id\":\"group_1\"}]"
        val WALLPAPER_BYTES = byteArrayOf(1, 2, 3, 4)
    }
}
