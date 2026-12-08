package dev.mnascimentos.aureole.core.data.model

import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.graphics.createBitmap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

/** The themed icon of an app: its glyph, drawn from the icon's layers and painted in the tint (themed-icons). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppIconThemingTest {

    private val resources = RuntimeEnvironment.getApplication().resources
    private val tint = Color.rgb(10, 200, 30)

    @Test
    fun `when converting drawables, should reuse bitmaps and size others to the default`() {
        val bitmap = solidBitmap(8, Color.BLUE)
        assertSame(bitmap, AppIconHelper.drawableToImageBitmap(BitmapDrawable(resources, bitmap)).asAndroidBitmap())

        val converted = AppIconHelper.drawableToImageBitmap(ColorDrawable(Color.RED))
        assertEquals(DEFAULT_ICON_SIZE, converted.width)
        assertEquals(DEFAULT_ICON_SIZE, converted.height)
    }

    @Test
    fun `when reading the first letter, should uppercase it or fall back to hash`() {
        assertEquals('M', app(" mail", ColorDrawable()).firstLetter)
        assertEquals('#', app("   ", ColorDrawable()).firstLetter)
    }

    @Test
    fun `when the plain icon bitmap is requested twice, should cache it`() {
        val info = app("Mail", ColorDrawable(Color.RED))

        assertSame(info.getIconBitmap(), info.getIconBitmap())
    }

    @Test
    fun `a flat icon on a solid background drops the background and paints the drawing in the tint`() {
        val bitmap = solidBitmap(SIZE, Color.rgb(240, 240, 240)).apply {
            for (x in 40 until 60) for (y in 30 until 70) setPixel(x, y, Color.BLACK)
        }

        val themed = app("Mail", BitmapDrawable(resources, bitmap)).getThemedIconBitmap(tint).asAndroidBitmap()

        // The drawing (twice as tall as wide) fills the height of the glyph square and stays centered, not stretched.
        assertEquals(GLYPH_SIZE_PX, themed.width)
        assertEquals(0, Color.alpha(themed.getPixel(2, GLYPH_SIZE_PX / 2)))
        val center = themed.getPixel(GLYPH_SIZE_PX / 2, GLYPH_SIZE_PX / 2)
        assertTrue(Color.alpha(center) > OPAQUE_ENOUGH)
        assertEquals(Color.green(tint), Color.green(center))
        assertTrue(Color.alpha(themed.getPixel(GLYPH_SIZE_PX / 2, 2)) > OPAQUE_ENOUGH)
    }

    @Test
    fun `a dark drawing on a light background shows as much as a light one on a dark background`() {
        val dark = adaptive(background = Color.WHITE, drawing = Color.BLACK)
        val light = adaptive(background = Color.BLACK, drawing = Color.WHITE)

        val darkGlyph = ThemedGlyphRenderer.render(dark)
        val lightGlyph = ThemedGlyphRenderer.render(light)

        val center = GLYPH_SIZE_PX / 2
        assertTrue(Color.alpha(darkGlyph.getPixel(center, center)) > OPAQUE_ENOUGH)
        assertEquals(Color.alpha(lightGlyph.getPixel(center, center)), Color.alpha(darkGlyph.getPixel(center, center)))
    }

    @Test
    fun `an adaptive icon with a monochrome layer uses that layer, fitted to the glyph square`() {
        val monochrome = createBitmap(SIZE, SIZE).apply {
            for (x in 45 until 55) for (y in 40 until 60) setPixel(x, y, Color.BLACK)
        }
        val icon = AdaptiveIconDrawable(
            ColorDrawable(Color.WHITE),
            BitmapDrawable(resources, solidBitmap(SIZE, Color.RED)),
            BitmapDrawable(resources, monochrome)
        )

        val glyph = ThemedGlyphRenderer.render(icon)

        // The small bar of the layer, not the red square of the foreground: tall, centered, with empty sides.
        assertTrue(Color.alpha(glyph.getPixel(GLYPH_SIZE_PX / 2, GLYPH_SIZE_PX / 2)) > OPAQUE_ENOUGH)
        assertEquals(0, Color.alpha(glyph.getPixel(2, GLYPH_SIZE_PX / 2)))
    }

    @Test
    fun `the same icon gives the same glyph every time`() {
        val icon = adaptive(background = Color.BLUE, drawing = Color.WHITE)

        val first = pixelsOf(ThemedGlyphRenderer.render(icon))
        val second = pixelsOf(ThemedGlyphRenderer.render(icon))

        assertTrue(first.contentEquals(second))
    }

    @Test
    fun `when the themed icon is requested again, should reuse it only for the same tint`() {
        val info = app("Mail", BitmapDrawable(resources, solidBitmap(SIZE, Color.DKGRAY)))

        val first = info.getThemedIconBitmap(tint)

        assertSame(first, info.getThemedIconBitmap(tint))
        assertNotSame(first, info.getThemedIconBitmap(Color.RED))
    }

    @Test
    fun `an app with a glyph source paints the stored glyph, not one drawn from its icon`() {
        val stored = createBitmap(GLYPH_SIZE_PX, GLYPH_SIZE_PX).apply { setPixel(1, 1, Color.WHITE) }
        val info = AppInfo(
            label = "Mail",
            packageName = "com.example",
            componentName = ComponentName("com.example", "com.example.Main"),
            icon = BitmapDrawable(resources, solidBitmap(SIZE, Color.DKGRAY)),
            glyphSource = { _, _ -> stored }
        )

        val themed = info.getThemedIconBitmap(tint).asAndroidBitmap()

        assertEquals(tint, themed.getPixel(1, 1))
        assertEquals(0, Color.alpha(themed.getPixel(GLYPH_SIZE_PX / 2, GLYPH_SIZE_PX / 2)))
    }

    /** An adaptive icon: a plain [background] and a square [drawing] in the middle of a transparent foreground. */
    private fun adaptive(background: Int, drawing: Int): AdaptiveIconDrawable {
        val foreground = createBitmap(SIZE, SIZE).apply {
            for (x in 40 until 60) for (y in 40 until 60) setPixel(x, y, drawing)
        }
        return AdaptiveIconDrawable(ColorDrawable(background), BitmapDrawable(resources, foreground))
    }

    private fun pixelsOf(bitmap: Bitmap) = IntArray(bitmap.width * bitmap.height).also {
        bitmap.getPixels(it, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    }

    private fun app(label: String, icon: Drawable) =
        AppInfo(label, "com.example", ComponentName("com.example", "com.example.Main"), icon)

    private fun solidBitmap(size: Int, color: Int): Bitmap = createBitmap(size, size).apply { eraseColor(color) }

    private companion object {
        const val SIZE = 100
        const val OPAQUE_ENOUGH = 200
    }
}
