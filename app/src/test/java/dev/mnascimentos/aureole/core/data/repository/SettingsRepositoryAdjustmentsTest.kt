package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.graphics.createBitmap
import dev.mnascimentos.aureole.core.data.model.WallpaperAdjustments
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File

@RunWith(RobolectricTestRunner::class)
class SettingsRepositoryAdjustmentsTest {

    private lateinit var context: Context
    private lateinit var repository: SettingsRepository
    private val adjusted = WallpaperAdjustments(2f, 0.3f, 0.6f, 90, 0.5f, 10f)

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        repository = SettingsRepository(context)
        repository.systemWallpaper = SilentSystemWallpaper()
        repository.wallpaper.clearCustomWallpaper()
    }

    @Test
    fun `without saved adjustments the default is read`() {
        assertEquals(WallpaperAdjustments.DEFAULT, repository.wallpaper.wallpaperAdjustments)
    }

    @Test
    fun `saved adjustments are read back and default clears them`() {
        repository.wallpaper.wallpaperAdjustments = adjusted
        assertEquals(adjusted, repository.wallpaper.wallpaperAdjustments)

        repository.wallpaper.wallpaperAdjustments = WallpaperAdjustments.DEFAULT
        assertTrue(repository.wallpaper.wallpaperAdjustments.isDefault)
    }

    @Test
    fun `values out of range are coerced when saved`() {
        repository.wallpaper.wallpaperAdjustments = WallpaperAdjustments(zoom = 50f, dim = 3f)

        assertEquals(5f, repository.wallpaper.wallpaperAdjustments.zoom, 0f)
        assertEquals(0.7f, repository.wallpaper.wallpaperAdjustments.dim, 0f)
    }

    @Test
    fun `choosing another photo resets the adjustments`() {
        repository.wallpaper.saveCustomWallpaper(Uri.fromFile(pngFile("first.png")).toString())
        repository.wallpaper.wallpaperAdjustments = adjusted

        repository.wallpaper.saveCustomWallpaper(Uri.fromFile(pngFile("second.png")).toString())

        assertEquals(WallpaperAdjustments.DEFAULT, repository.wallpaper.wallpaperAdjustments)
    }

    @Test
    fun `removing the photo resets the adjustments`() {
        repository.wallpaper.saveCustomWallpaper(Uri.fromFile(pngFile("remove.png")).toString())
        repository.wallpaper.wallpaperAdjustments = adjusted

        repository.wallpaper.clearCustomWallpaper()

        assertEquals(WallpaperAdjustments.DEFAULT, repository.wallpaper.wallpaperAdjustments)
    }

    @Test
    fun `undoing a photo swap brings the previous adjustments back`() {
        repository.wallpaper.saveCustomWallpaper(Uri.fromFile(pngFile("before.png")).toString())
        repository.wallpaper.wallpaperAdjustments = adjusted
        val path = requireNotNull(repository.wallpaper.customWallpaperPath)

        assertTrue(repository.wallpaper.wallpaperStash.keepCopy(path))
        repository.wallpaper.saveCustomWallpaper(Uri.fromFile(pngFile("after.png")).toString())
        assertTrue(repository.wallpaper.wallpaperAdjustments.isDefault)
        assertTrue(repository.wallpaper.wallpaperStash.undo(path))

        assertEquals(adjusted, repository.wallpaper.wallpaperAdjustments)
    }

    @Test
    fun `undoing a restore brings the adjustments back`() {
        repository.wallpaper.saveCustomWallpaper(Uri.fromFile(pngFile("restore.png")).toString())
        repository.wallpaper.wallpaperAdjustments = adjusted

        val path = requireNotNull(repository.wallpaper.wallpaperStash.restoreDefaultKeepingUndo())
        assertTrue(repository.wallpaper.wallpaperAdjustments.isDefault)
        assertTrue(repository.wallpaper.wallpaperStash.undo(path))

        assertEquals(adjusted, repository.wallpaper.wallpaperAdjustments)
    }

    @Test
    fun `undo of a photo that had default adjustments leaves the default`() {
        repository.wallpaper.saveCustomWallpaper(Uri.fromFile(pngFile("plain.png")).toString())
        val path = requireNotNull(repository.wallpaper.customWallpaperPath)
        repository.wallpaper.wallpaperStash.keepCopy(path)
        repository.wallpaper.saveCustomWallpaper(Uri.fromFile(pngFile("other.png")).toString())
        repository.wallpaper.wallpaperAdjustments = adjusted

        repository.wallpaper.wallpaperStash.undo(path)

        assertTrue(repository.wallpaper.wallpaperAdjustments.isDefault)
    }

    @Test
    fun `discarding the stash drops the kept adjustments`() {
        repository.wallpaper.saveCustomWallpaper(Uri.fromFile(pngFile("discard.png")).toString())
        repository.wallpaper.wallpaperAdjustments = adjusted
        val path = requireNotNull(repository.wallpaper.wallpaperStash.restoreDefaultKeepingUndo())

        repository.wallpaper.wallpaperStash.discard()

        assertFalse(repository.wallpaper.wallpaperStash.undo(path))
        assertTrue(repository.wallpaper.wallpaperAdjustments.isDefault)
        assertFalse(File(context.filesDir, "wallpaper_adjustments_undo.json").exists())
    }

    private fun pngFile(name: String): File {
        val file = File(context.cacheDir, name)
        val bitmap: Bitmap = createBitmap(4, 4)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file
    }
}

private class SilentSystemWallpaper : SystemWallpaper {
    override fun clear(): Boolean = true
    override fun save(target: File): Boolean = false
    override fun apply(source: File): Boolean = true
    override fun applyLock(bitmap: Bitmap): Boolean = true
    override fun clearLock(): Boolean = true
    override fun canSetWallpaper(): Boolean = true
}
