package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.core.data.backup.HomeBackupStore
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackup
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupSource
import dev.mnascimentos.aureole.core.data.backup.model.HomeRestoreResult
import dev.mnascimentos.aureole.core.data.db.DATABASE_VERSION
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.FIRST_TIME
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.GONE_WIDGET
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.KEPT_WIDGET
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.SECOND_TIME
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.THIRD_TIME
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.column
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class HomeBackupRepositoryTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val home = HomeBackupFixture(context)
    private val repository get() = home.repository

    @After
    fun tearDown() {
        home.close()
    }

    @Test
    fun `when there is no copy, should list none`() = runTest {
        assertNull(repository.latestBackup())
    }

    @Test
    fun `when backing up now, should list a manual copy of the whole home`() = runTest {
        home.seedHome()

        val backup = repository.backUpNow()

        assertNotNull(backup)
        assertEquals(HomeBackupOrigin.MANUAL, backup?.origin)
        assertEquals(DATABASE_VERSION, backup?.manifest?.databaseVersion)
        assertEquals(FIRST_TIME, repository.latestBackup()?.createdAt)
        assertTrue(backup?.manifest?.hasWallpaper == true)
    }

    @Test
    fun `when backing up twice, should keep only the last copy`() = runTest {
        home.seedHome()
        repository.backUpNow()
        home.now = SECOND_TIME

        repository.backUpNow()

        assertEquals(SECOND_TIME, repository.latestBackup()?.createdAt)
        assertEquals(listOf(HomeBackupStore.LATEST_DIR), home.root.list()?.toList())
    }

    @Test
    fun `when the copy before an update is older, should keep it inside but list the newer one`() = runTest {
        home.seedHome()
        HomeBackupStore(context, HomeBackupFixture.DB_NAME, clock = { FIRST_TIME })
            .capture(DATABASE_VERSION, HomeBackupOrigin.BEFORE_UPDATE)
        home.now = SECOND_TIME

        repository.backUpNow()

        assertEquals(HomeBackupOrigin.MANUAL, repository.latestBackup()?.origin)
        assertTrue(File(home.root, HomeBackupStore.BEFORE_UPDATE_DIR).exists())
    }

    @Test
    fun `when the copy before an update is the newest, should list it`() = runTest {
        home.seedHome()
        repository.backUpNow()
        HomeBackupStore(context, HomeBackupFixture.DB_NAME, clock = { SECOND_TIME })
            .capture(DATABASE_VERSION, HomeBackupOrigin.BEFORE_UPDATE)

        assertEquals(HomeBackupOrigin.BEFORE_UPDATE, repository.latestBackup()?.origin)
    }

    @Test
    fun `when restoring, should bring back the database, the preferences and the wallpaper`() = runTest {
        home.seedHome()
        val backup = requireNotNull(repository.backUpNow())
        home.messUpHome()
        home.now = SECOND_TIME

        val result = repository.restore(backup)

        assertEquals(HomeRestoreResult.Restored, result)
        home.assertHomeKept()
        assertEquals(1, home.restoredCalls)
    }

    @Test
    fun `when restoring, should first keep the home in use as the before restore copy`() = runTest {
        home.seedHome()
        val backup = requireNotNull(repository.backUpNow())
        home.messUpHome()
        home.now = SECOND_TIME

        repository.restore(backup)

        val listed = repository.latestBackup()
        assertEquals(HomeBackupOrigin.BEFORE_RESTORE, listed?.origin)
        assertEquals(SECOND_TIME, listed?.createdAt)
        assertFalse(listed?.manifest?.hasWallpaper == true)
    }

    @Test
    fun `when restoring, should leave out the widgets this phone no longer has`() = runTest {
        home.seedHome()
        val backup = requireNotNull(repository.backUpNow())
        home.boundWidgets = setOf(KEPT_WIDGET)

        repository.restore(backup)

        assertEquals("$KEPT_WIDGET", home.widgetPrefs.getString(WidgetRepository.KEY_TOP_WIDGET_IDS, null))
    }

    @Test
    fun `when restoring, should leave out the folder widgets this phone no longer has`() = runTest {
        home.seedHome()
        home.db.execSQL("UPDATE folders SET widget_ids = '$KEPT_WIDGET,$GONE_WIDGET'")
        val backup = requireNotNull(repository.backUpNow())
        home.boundWidgets = setOf(KEPT_WIDGET)

        repository.restore(backup)

        assertEquals(listOf("$KEPT_WIDGET"), home.db.column("SELECT widget_ids FROM folders"))
    }

    @Test
    fun `when the copy cannot be restored, should keep the home and the previous copy as they were`() = runTest {
        home.seedHome()
        val backup = requireNotNull(repository.backUpNow())
        val broken = brokenCopyOf(backup)
        home.now = THIRD_TIME

        val result = repository.restore(broken)

        assertEquals(HomeRestoreResult.Failed, result)
        home.assertHomeKept()
        assertEquals(FIRST_TIME, repository.latestBackup()?.createdAt)
        assertEquals(0, home.restoredCalls)
    }

    @Test
    fun `when the database part works but the preferences are broken, should put the home back`() = runTest {
        home.seedHome()
        val backup = requireNotNull(repository.backUpNow())
        val copy = File(context.cacheDir, "half_broken").apply { deleteRecursively() }
        backup.directory.copyRecursively(copy)
        File(copy, HomeBackupStore.PREFERENCES_FILE).writeText("not json")
        home.db.execSQL("UPDATE containers SET title = 'Home'")
        home.wallpaper.writeBytes(CHANGED_WALLPAPER)

        val result = repository.restore(backup.copy(directory = copy))

        assertEquals(HomeRestoreResult.Failed, result)
        assertEquals(listOf("Home"), home.db.column("SELECT title FROM containers"))
        assertEquals(CHANGED_WALLPAPER.toList(), home.wallpaper.readBytes().toList())
        copy.deleteRecursively()
    }

    private fun brokenCopyOf(backup: HomeBackup): HomeBackup {
        val copy = File(context.cacheDir, "broken_copy").apply { deleteRecursively() }
        backup.directory.copyRecursively(copy)
        File(copy, HomeBackupFixture.DB_NAME).writeText("not a database")
        HomeBackupStore.databaseFiles(File(copy, HomeBackupFixture.DB_NAME)).drop(1).forEach { it.delete() }
        return HomeBackup(backup.manifest, HomeBackupSource.ON_PHONE, copy)
    }

    private companion object {
        val CHANGED_WALLPAPER = byteArrayOf(9, 9)
    }
}
