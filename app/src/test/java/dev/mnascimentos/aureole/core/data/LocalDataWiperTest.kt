package dev.mnascimentos.aureole.core.data

import android.appwidget.AppWidgetHost
import android.content.Context
import androidx.core.content.edit
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.repository.WallpaperSettings
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class LocalDataWiperTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var host: AppWidgetHost
    private lateinit var wiper: LocalDataWiper
    private lateinit var backupFile: File

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        host = AppWidgetHost(context, LocalDataWiper.APPWIDGET_HOST_ID)
        wiper = LocalDataWiper(context, { database })
        backupFile = File(File(context.filesDir, BACKUP_DIR).apply { mkdirs() }, "home.json")
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `when wiping, should empty every preference file of the list`() {
        wiper.prefsFileNames.forEach { name -> prefs(name).edit(commit = true) { putString(KEY, "value") } }

        wiper.wipe()

        wiper.prefsFileNames.forEach { name -> assertTrue(name, prefs(name).all.isEmpty()) }
    }

    @Test
    fun `when wiping, should empty the widget stacks of the widget preferences`() {
        prefs("aureole_prefs").edit(commit = true) {
            putString("widget_ids_stack_1", "10,11")
            putFloat("widget_row_height", 200f)
        }

        wiper.wipe()

        assertTrue(prefs("aureole_prefs").all.isEmpty())
    }

    @Test
    fun `when wiping, should delete both databases`() {
        listOf("aureole_app_database.db", "aureole_folders.db").forEach { name ->
            context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).close()
            assertTrue(name, context.getDatabasePath(name).exists())
        }

        wiper.wipe()

        listOf("aureole_app_database.db", "aureole_folders.db").forEach { name ->
            assertFalse(name, context.getDatabasePath(name).exists())
        }
    }

    @Test
    fun `when wiping, should delete the photo, its blur and the cache`() {
        val photo = File(context.filesDir, WallpaperSettings.CUSTOM_WALLPAPER_FILE).apply { writeText("photo") }
        val cached = File(context.cacheDir, "icon.png").apply { writeText("icon") }
        val blur = File(context.filesDir, BLUR_FILE).apply { writeText("blur") }

        wiper.wipe()

        assertFalse(photo.exists())
        assertFalse(cached.exists())
        assertFalse(blur.exists())
    }

    @Test
    fun `when wiping, should keep the last backup copy byte by byte`() {
        val bytes = byteArrayOf(1, 2, 3, 4, 5, 127, -128)
        backupFile.writeBytes(bytes)

        wiper.wipe()

        assertTrue(backupFile.exists())
        assertArrayEquals(bytes, backupFile.readBytes())
    }

    @Test
    fun `when wiping, should release the host of the launcher once`() {
        var released = 0

        LocalDataWiper(context, { database }, { released++ }).wipe()

        assertEquals(1, released)
    }

    @Test
    fun `when wiping with the real host, should release its widget ids`() {
        host.allocateAppWidgetId()

        wiper.wipe()

        assertEquals(0, host.appWidgetIds.size)
    }

    @Test
    fun `when releasing the host fails, should still erase the rest`() {
        prefs("aureole_prefs").edit(commit = true) { putString("widget_ids_stack_1", "10") }

        LocalDataWiper(context, { database }, { error("no host") }).wipe()

        assertTrue(prefs("aureole_prefs").all.isEmpty())
    }

    @Test
    fun `when the app has a preference file, should list it in the wiper`() {
        wiper.prefsFileNames.forEach { name -> prefs(name).edit(commit = true) { putString(KEY, "value") } }
        val dir = File(context.applicationInfo.dataDir, "shared_prefs")

        val saved = dir.listFiles().orEmpty().map { it.name.removeSuffix(".xml") }

        val outside = saved.filterNot { it in wiper.prefsFileNames }
        assertTrue("Preference files outside the wiper list: $outside", outside.isEmpty())
    }

    private fun prefs(name: String) = context.getSharedPreferences(name, Context.MODE_PRIVATE)

    private companion object {
        const val KEY = "key"
        const val BACKUP_DIR = "db-backup"
        const val BLUR_FILE = "wallpaper_blur.jpg"
    }
}
