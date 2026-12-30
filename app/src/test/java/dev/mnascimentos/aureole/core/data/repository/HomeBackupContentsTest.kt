package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupContents
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.column
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class HomeBackupContentsTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val home = HomeBackupFixture(context)
    private val repository get() = home.repository

    @After
    fun tearDown() {
        home.close()
    }

    @Test
    fun `when reading a copy, should count its groups, folders, favorites and widgets`() = runTest {
        home.seedHome()
        val backup = checkNotNull(repository.backUpNow())

        val contents = repository.contentsOf(backup)

        val expected = HomeBackupContents(groups = 1, folders = 1, favorites = 1, widgets = 2, hasWallpaper = true)
        assertEquals(expected, contents)
    }

    @Test
    fun `when reading a copy, should leave the copy and the home as they are`() = runTest {
        home.seedHome()
        val backup = checkNotNull(repository.backUpNow())
        val copied = File(backup.directory, HomeBackupFixture.DB_NAME).readBytes().toList()

        repository.contentsOf(backup)

        assertEquals(copied, File(backup.directory, HomeBackupFixture.DB_NAME).readBytes().toList())
        assertEquals(listOf("Work"), home.db.column("SELECT title FROM containers"))
    }

    @Test
    fun `when the copy has no photo and no widgets, should say so`() = runTest {
        home.seedHome()
        home.wallpaper.delete()
        home.widgetPrefs.edit().clear().commit()
        val backup = checkNotNull(repository.backUpNow())

        val contents = checkNotNull(repository.contentsOf(backup))

        assertEquals(0, contents.widgets)
        assertEquals(false, contents.hasWallpaper)
    }

    @Test
    fun `when the copy is gone, should count nothing instead of failing`() = runTest {
        home.seedHome()
        val backup = checkNotNull(repository.backUpNow())
        backup.directory.deleteRecursively()

        val contents = repository.contentsOf(backup)

        assertEquals(HomeBackupContents(0, 0, 0, 0, hasWallpaper = false), contents)
    }

    @Test
    fun `when the preferences of the copy are broken, should give no contents`() = runTest {
        home.seedHome()
        val backup = checkNotNull(repository.backUpNow())
        File(backup.directory, "preferences.json").writeText("not json")

        assertNull(repository.contentsOf(backup))
    }
}
