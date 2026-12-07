package dev.mnascimentos.aureole.core.data.cache

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import androidx.core.graphics.createBitmap
import dev.mnascimentos.aureole.core.data.model.GLYPH_SIZE_PX
import dev.mnascimentos.aureole.core.data.model.IconCacheNaming
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * The themed glyph of an app is drawn once, from its system icon, and stored: the same app gives the same glyph
 * whether its icon is in memory or came back from the disk (themed-icons RF-01).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconCacheGlyphTest {

    private lateinit var context: Context
    private lateinit var iconDir: File

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        iconDir = File(context.cacheDir, IconCacheNaming.DIR_NAME)
        iconDir.deleteRecursively()
    }

    @Test
    fun `caching an icon stores its glyph, and a new cache reads the same glyph back`() {
        val first = IconCache(context)
        first.cacheIcon(PACKAGE, markIcon())
        val drawn = pixelsOf(first.glyphFor(PACKAGE, component()))

        val fromDisk = pixelsOf(IconCache(context).glyphFor(PACKAGE, component()))

        assertTrue(glyphFile().exists())
        assertTrue(drawn.any { Color.alpha(it) > 0 })
        assertTrue(drawn.contentEquals(fromDisk))
    }

    @Test
    fun `the glyph is served from memory after the first read`() {
        val cache = IconCache(context)
        cache.cacheIcon(PACKAGE, markIcon())

        assertSame(cache.glyphFor(PACKAGE, component()), cache.glyphFor(PACKAGE, component()))
    }

    @Test
    fun `an app without a stored glyph gets it drawn from the system icon and stored`() {
        val cache = IconCache(context)
        assertFalse(cache.glyphs.has(PACKAGE))

        val glyph = cache.glyphFor(PACKAGE, component())

        assertEquals(GLYPH_SIZE_PX, glyph.width)
        assertTrue(cache.glyphs.has(PACKAGE))
    }

    @Test
    fun `a corrupt glyph file is drawn again`() {
        iconDir.mkdirs()
        glyphFile().writeText("not a png")

        val glyph = IconCache(context).glyphFor(PACKAGE, component())

        assertEquals(GLYPH_SIZE_PX, glyph.width)
    }

    @Test
    fun `removing an app removes its glyph`() {
        val cache = IconCache(context)
        cache.cacheIcon(PACKAGE, markIcon())

        cache.removeIcon(PACKAGE)

        assertFalse(glyphFile().exists())
        assertFalse(cache.glyphs.has(PACKAGE))
    }

    /** A white mark in the middle of a transparent foreground, over a blue background. */
    private fun markIcon(): AdaptiveIconDrawable {
        val foreground = createBitmap(SIZE, SIZE).apply {
            for (x in 40 until 60) for (y in 35 until 65) setPixel(x, y, Color.WHITE)
        }
        return AdaptiveIconDrawable(ColorDrawable(Color.BLUE), BitmapDrawable(context.resources, foreground))
    }

    private fun pixelsOf(bitmap: Bitmap) = IntArray(bitmap.width * bitmap.height).also {
        bitmap.getPixels(it, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    }

    private fun component() = ComponentName(PACKAGE, "$PACKAGE.MainActivity")

    private fun glyphFile() = File(iconDir, IconCacheNaming.glyphFileName(PACKAGE))

    private companion object {
        const val PACKAGE = "com.example.notes"
        const val SIZE = 100
    }
}
