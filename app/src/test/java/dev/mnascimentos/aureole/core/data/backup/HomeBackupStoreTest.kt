package dev.mnascimentos.aureole.core.data.backup

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryEvent
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupManifest
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.telemetry.databaseRecoveryMessage
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class HomeBackupStoreTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var now = FIRST_TIME
    private val store = HomeBackupStore(context, DB_NAME) { now }
    private val root get() = File(context.filesDir, HomeBackupStore.ROOT_DIR)

    @After
    fun tearDown() {
        context.deleteDatabase(DB_NAME)
        root.deleteRecursively()
    }

    @Test
    fun `when a second copy is taken, should keep only the last one`() {
        writeDatabase(version = 7)
        store.capture(7, HomeBackupOrigin.BEFORE_UPDATE)
        now = SECOND_TIME
        writeDatabase(version = 8)

        store.capture(8, HomeBackupOrigin.BEFORE_UPDATE)

        assertEquals(SECOND_TIME, store.manifest?.createdAt)
        assertEquals(8, DatabaseFiles.readVersion(store.databaseFile))
        assertEquals(listOf(HomeBackupStore.BEFORE_UPDATE_DIR), root.list()?.toList())
    }

    @Test
    fun `when a swap was cut short, should fall back to the previous copy`() {
        writeDatabase(version = 7)
        store.capture(7, HomeBackupOrigin.BEFORE_UPDATE)
        val current = File(root, HomeBackupStore.BEFORE_UPDATE_DIR)
        current.renameTo(File(root, "${HomeBackupStore.BEFORE_UPDATE_DIR}.old"))

        assertEquals(7, store.manifest?.databaseVersion)
        assertTrue(current.exists())
    }

    @Test
    fun `when there is no database file, should not keep a copy`() {
        val outcome = runCatching { store.capture(7, HomeBackupOrigin.BEFORE_UPDATE) }

        assertTrue(outcome.isFailure)
        assertNull(store.manifest)
    }

    @Test
    fun `when a restore is marked and settled, should report it pending only in between`() {
        assertFalse(store.isRestorePending)
        store.markRestorePending()
        assertTrue(store.isRestorePending)
        store.clearRestorePending()
        assertFalse(store.isRestorePending)
    }

    @Test
    fun `when preferences of every type are encoded, should decode them back the same`() {
        val values = mapOf(
            "text" to "a",
            "flag" to true,
            "count" to 3,
            "time" to 4_000_000_000L,
            "ratio" to 0.5f,
            "names" to setOf("b", "a")
        )

        val decoded = PreferencesSnapshot.decode(PreferencesSnapshot.encode(mapOf("file" to values + ("bad" to null))))

        assertEquals(mapOf("file" to values), decoded)
    }

    @Test
    fun `when reading a manifest, should round trip it and reject anything else`() {
        val manifest = HomeBackupManifest(8, 120L, FIRST_TIME, HomeBackupOrigin.MANUAL, hasWallpaper = false)

        assertEquals(manifest, HomeBackupManifest.fromJson(manifest.toJson()))
        assertNull(HomeBackupManifest.fromJson("{\"format\":99}"))
        assertNull(HomeBackupManifest.fromJson("not json"))
    }

    @Test
    fun `when a recovery is reported, should carry versions and error type but not the error message`() {
        val message = databaseRecoveryMessage(
            DatabaseRecoveryEvent.MIGRATION_FAILED,
            fromVersion = 8,
            toVersion = 9,
            error = IllegalStateException("Group Work")
        )

        assertEquals("Database db_migration_failed [from=8, to=9, error=IllegalStateException]", message)
        assertEquals(
            "Database db_restore_succeeded [from=8, to=9, error=none]",
            databaseRecoveryMessage(DatabaseRecoveryEvent.RESTORE_SUCCEEDED, 8, 9, null)
        )
    }

    @Test
    fun `when the database file is missing or not a database, should read no version`() {
        assertNull(DatabaseFiles.readVersion(context.getDatabasePath(DB_NAME)))
        val garbage = File(context.filesDir, "garbage.db").apply { writeText("not sqlite") }

        assertNull(DatabaseFiles.readVersion(garbage))
        assertTrue(garbage.exists())
        garbage.delete()
    }

    private fun writeDatabase(version: Int) {
        val file = context.getDatabasePath(DB_NAME).apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { it.version = version }
    }

    private companion object {
        const val DB_NAME = "backup_store.db"
        const val FIRST_TIME = 1_000L
        const val SECOND_TIME = 2_000L
    }
}
