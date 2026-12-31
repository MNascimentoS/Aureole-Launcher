package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import dev.mnascimentos.aureole.core.data.backup.HomeBackupStore
import dev.mnascimentos.aureole.core.data.backup.PreferencesSnapshot
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupImportResult
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupManifest
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupSource
import dev.mnascimentos.aureole.core.data.backup.model.HomeRestoreResult
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.db.DATABASE_VERSION
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.DB_NAME
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.GRID_JSON
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.GRID_KEY
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.assertHomeKept
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.column
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.seedHome
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
class HomeBackupImportTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val home = HomeBackupFixture(context)
    private val repository get() = home.repository

    @After
    fun tearDown() {
        home.close()
        context.deleteDatabase(OLD_DB)
    }

    @Test
    fun `when exporting and importing back, should leave the home as it was`() = runTest {
        home.seedHome()
        val backup = requireNotNull(repository.backUpNow())
        val file = ByteArrayOutputStream()
        assertTrue(repository.export(backup, file))
        home.messUpHome()

        val imported = repository.import(ByteArrayInputStream(file.toByteArray()))
        val ready = imported as HomeBackupImportResult.Ready
        val result = repository.restore(ready.backup)

        assertEquals(HomeBackupSource.IMPORTED, ready.backup.source)
        assertEquals(backup.createdAt, ready.backup.createdAt)
        assertEquals(HomeRestoreResult.Restored, result)
        home.assertHomeKept()
        assertFalse(File(home.root, HomeBackupStore.IMPORTED_DIR).exists())
    }

    @Test
    fun `when exporting, should write the manifest first`() = runTest {
        home.seedHome()
        val backup = requireNotNull(repository.backUpNow())
        val file = ByteArrayOutputStream()

        repository.export(backup, file)

        val names = ZipInputStream(ByteArrayInputStream(file.toByteArray())).use { zip ->
            generateSequence { zip.nextEntry }.map { it.name }.toList()
        }
        assertEquals(HomeBackupStore.MANIFEST_FILE, names.first())
        assertTrue(DB_NAME in names && HomeBackupStore.WALLPAPER_FILE in names)
    }

    @Test
    fun `when the file is not an Aureole backup, should say so`() = runTest {
        val result = repository.import(ByteArrayInputStream("hello".toByteArray()))

        assertEquals(HomeBackupImportResult.NotAureoleBackup, result)
        assertFalse(File(home.root, HomeBackupStore.IMPORTED_DIR).exists())
    }

    @Test
    fun `when the zip has no database, should say it is not an Aureole backup`() = runTest {
        val file = zipOf(HomeBackupStore.MANIFEST_FILE to manifest(DATABASE_VERSION).toByteArray())

        assertEquals(HomeBackupImportResult.NotAureoleBackup, repository.import(ByteArrayInputStream(file)))
    }

    @Test
    fun `when the backup is from a newer version, should say so`() = runTest {
        home.seedHome()
        val backup = requireNotNull(repository.backUpNow())
        val file = zipOf(
            HomeBackupStore.MANIFEST_FILE to manifest(DATABASE_VERSION + 1).toByteArray(),
            HomeBackupStore.PREFERENCES_FILE to File(backup.directory, HomeBackupStore.PREFERENCES_FILE).readBytes(),
            DB_NAME to File(backup.directory, DB_NAME).readBytes()
        )

        assertEquals(HomeBackupImportResult.NewerVersion, repository.import(ByteArrayInputStream(file)))
    }

    @Test
    fun `when the file cannot be opened, should say it is not an Aureole backup`() = runTest {
        val missing = Uri.fromFile(File(context.cacheDir, "missing.aureole"))

        assertEquals(HomeBackupImportResult.NotAureoleBackup, repository.importFrom(missing.toString()))
    }

    @Test
    fun `when the backup is from an older version, should migrate it on restore`() = runTest {
        helper.createDatabase(OLD_DB, OLD_VERSION).use {
            it.seedHome()
            it.execSQL("UPDATE folders SET display_as_grid = 0")
        }
        val file = zipOf(
            HomeBackupStore.MANIFEST_FILE to manifest(OLD_VERSION).toByteArray(),
            HomeBackupStore.PREFERENCES_FILE to PreferencesSnapshot.encode(
                mapOf(GridRepository.PREFS_NAME to mapOf(GRID_KEY to GRID_JSON))
            ).toByteArray(),
            DB_NAME to context.getDatabasePath(OLD_DB).readBytes()
        )

        val ready = repository.import(ByteArrayInputStream(file)) as HomeBackupImportResult.Ready
        val result = repository.restore(ready.backup)

        assertEquals(OLD_VERSION, ready.backup.manifest.databaseVersion)
        assertEquals(HomeRestoreResult.Restored, result)
        home.db.assertHomeKept()
        // Only the 8→9 migration gives a folder not shown as a grid a popup; the column default would be 1.
        assertEquals(listOf("0"), home.db.column("SELECT opens_expanded FROM folders"))
        assertEquals(listOf(GRID_JSON), home.grid)
        assertFalse(home.gridPrefs.contains(GRID_KEY))
    }

    private fun manifest(version: Int) =
        HomeBackupManifest(version, APP_VERSION, CREATED_AT, HomeBackupOrigin.MANUAL, hasWallpaper = false).toJson()

    private fun zipOf(vararg files: Pair<String, ByteArray>): ByteArray {
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { zip ->
            files.forEach { (name, content) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(content)
                zip.closeEntry()
            }
        }
        return bytes.toByteArray()
    }

    private companion object {
        const val OLD_DB = "old_home.db"
        const val OLD_VERSION = 8
        const val APP_VERSION = 90L
        const val CREATED_AT = 5_000L
    }
}
