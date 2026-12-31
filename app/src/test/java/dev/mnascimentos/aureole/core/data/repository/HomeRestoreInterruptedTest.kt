package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.core.content.edit
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.core.data.backup.DatabaseRowRestorer
import dev.mnascimentos.aureole.core.data.backup.HomeBackupStore
import dev.mnascimentos.aureole.core.data.backup.HomeRestoreMarker
import dev.mnascimentos.aureole.core.data.backup.HomeRestoreRun
import dev.mnascimentos.aureole.core.data.backup.PreferencesSnapshot
import dev.mnascimentos.aureole.core.data.backup.RestoreEnd
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.data.db.DATABASE_VERSION
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.DB_NAME
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.GRID_JSON
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.GRID_KEY
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.column
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** The app dying at each step of a restore, and opening again. */
@RunWith(RobolectricTestRunner::class)
class HomeRestoreInterruptedTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val home = HomeBackupFixture(context)
    private val marker = HomeRestoreMarker(context)
    private val latest = HomeBackupStore(context, DB_NAME, HomeBackupStore.LATEST_DIR) { home.now }

    @After
    fun tearDown() = home.close()

    /** What the next launch does with the restore it finds. */
    private fun reopen() = HomeRestoreRun(context, home.config).finish(home.database)

    /** A restore of the last copy that got as far as saying it is about to change the home; returns the copy. */
    private suspend fun startRestore(): File {
        home.seedHome()
        val copy = requireNotNull(home.repository.backUpNow()).directory
        home.messUpHome()
        home.now = HomeBackupFixture.SECOND_TIME
        marker.begin(copy, latest.stage(DATABASE_VERSION, HomeBackupOrigin.BEFORE_RESTORE))
        return copy
    }

    private fun restoreRows(copy: File) =
        DatabaseRowRestorer.restore(home.db, File(copy, DB_NAME), File(context.cacheDir, "interrupted"))

    private suspend fun assertRestoredAndSettled() {
        home.assertHomeKept()
        assertFalse(marker.isPresent)
        assertFalse(latest.staged.exists())
        assertEquals(HomeBackupOrigin.BEFORE_RESTORE, home.repository.latestBackup()?.origin)
        assertNull(reopen())
    }

    @Test
    fun `without a restore running, opening changes nothing`() {
        home.seedHome()

        assertNull(reopen())

        home.assertHomeKept()
    }

    @Test
    fun `cut short before the first change, opening ends the restore`() = runTest {
        startRestore()

        assertEquals(RestoreEnd.Copy, reopen())

        assertRestoredAndSettled()
    }

    @Test
    fun `cut short after the database, opening ends the restore`() = runTest {
        restoreRows(startRestore())

        assertEquals(RestoreEnd.Copy, reopen())

        assertRestoredAndSettled()
    }

    @Test
    fun `cut short in the middle of the preferences, opening ends the restore`() = runTest {
        val copy = startRestore()
        restoreRows(copy)
        val files = PreferencesSnapshot.decode(File(copy, HomeBackupStore.PREFERENCES_FILE).readText())
        PreferencesSnapshot.write(context, files, PreferencesSnapshot.homePrefsFiles.take(2))

        assertEquals(RestoreEnd.Copy, reopen())

        assertRestoredAndSettled()
    }

    @Test
    fun `cut short with everything in place, opening only tidies up`() = runTest {
        val copy = startRestore()
        HomeRestoreRun(context, home.config).restore(copy, home.database)
        // As it was right before the copy of the home of before took the place of the one restored.
        latest.directory.renameTo(latest.staged)
        marker.markApplied(copy)

        assertEquals(RestoreEnd.Copy, reopen())

        assertRestoredAndSettled()
    }

    @Test
    fun `cut short after the copies changed places, opening does not put the home of before back`() = runTest {
        val copy = startRestore()
        HomeRestoreRun(context, home.config).restore(copy, home.database)
        marker.markApplied(copy)

        assertEquals(RestoreEnd.Copy, reopen())

        assertRestoredAndSettled()
    }

    @Test
    fun `with a copy that no longer reads, opening brings the home of before back, once`() = runTest {
        val copy = startRestore()
        restoreRows(copy)
        File(copy, HomeBackupStore.PREFERENCES_FILE).writeText("not json")

        assertEquals(RestoreEnd.HomeOfBefore, reopen())

        assertEquals(listOf("[]"), home.grid)
        assertEquals(emptyList<String>(), home.db.column("SELECT id FROM containers"))
        assertFalse(home.wallpaper.exists())
        assertFalse(marker.isPresent)
        assertNull(reopen())
    }

    @Test
    fun `with neither copy readable, opening keeps the home and does not try again`() = runTest {
        val copy = startRestore()
        listOf(copy, latest.staged).forEach { File(it, HomeBackupStore.PREFERENCES_FILE).writeText("not json") }

        assertEquals(RestoreEnd.Neither, reopen())

        assertEquals(listOf("[]"), home.grid)
        assertFalse(marker.isPresent)
        assertEquals(HomeBackupOrigin.BEFORE_RESTORE, home.repository.latestBackup()?.origin)
    }

    @Test
    fun `an imported copy is still there to end the restore, and goes after it`() = runTest {
        startRestore()
        val imported = HomeBackupStore(context, DB_NAME, HomeBackupStore.IMPORTED_DIR)
        imported.adoptStaged { staged -> latest.directory.copyRecursively(staged) }
        marker.begin(imported.directory, latest.staged)

        assertEquals(RestoreEnd.Copy, reopen())

        assertRestoredAndSettled()
        assertFalse(imported.directory.exists())
    }

    @Test
    fun `a copy with the grid still in its preferences brings it to the database`() = runTest {
        home.seedHome()
        home.db.execSQL("DELETE FROM home_layouts")
        home.gridPrefs.edit(commit = true) { putString(GRID_KEY, GRID_JSON) }
        val backup = requireNotNull(home.repository.backUpNow())
        home.messUpHome()

        home.repository.restore(backup)

        home.assertHomeKept()
        assertTrue(home.gridPrefs.all.isEmpty())
        assertFalse(marker.isPresent)
    }
}
