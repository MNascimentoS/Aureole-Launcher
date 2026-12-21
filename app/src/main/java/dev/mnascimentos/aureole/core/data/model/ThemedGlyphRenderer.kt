package dev.mnascimentos.aureole.core.data.model

import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.core.graphics.createBitmap

/** Side, in pixels, the layers of an icon are drawn at to work out its glyph. */
private const val WORK_SIZE_PX = 144

private const val ALPHA_SHIFT = 24
private const val WHITE_RGB = 0xFFFFFF
private const val OPAQUE = 255

/** Where the UI gets the stored glyph of an app from (the icon cache). */
fun interface ThemedGlyphSource {
    /** The monochrome glyph of [packageName]: white with the alpha of the drawing, [GLYPH_SIZE_PX] square. */
    fun glyphFor(packageName: String, componentName: ComponentName): Bitmap
}

/** Draws the monochrome glyph of an app icon: a white bitmap whose alpha is the drawing, ready to be tinted. */
internal object ThemedGlyphRenderer {

    /**
     * The glyph of [icon]: its monochrome layer when the app has one; else what stands out from the background in
     * its layers ([ThemedGlyph.alphaOf]). Always cropped to the drawing and fitted in a [GLYPH_SIZE_PX] square.
     */
    fun render(icon: Drawable): Bitmap {
        val alpha = monochromeAlpha(icon) ?: layeredAlpha(icon) ?: flatAlpha(icon)
        return fit(alpha)
    }

    /**
     * [glyph] painted in [color]: each pixel takes the color, with the alpha of the drawing times the alpha of the
     * color. Done on the pixels, so it does not depend on the canvas.
     */
    fun tinted(glyph: Bitmap, color: Int): Bitmap {
        val pixels = pixelsOf(glyph)
        val colorAlpha = color ushr ALPHA_SHIFT
        val rgb = color and WHITE_RGB
        for (index in pixels.indices) {
            val alpha = (pixels[index] ushr ALPHA_SHIFT) * colorAlpha / OPAQUE
            pixels[index] = if (alpha == 0) 0 else (alpha shl ALPHA_SHIFT) or rgb
        }
        return createBitmap(glyph.width, glyph.height).apply {
            setPixels(pixels, 0, glyph.width, 0, 0, glyph.width, glyph.height)
        }
    }

    private fun monochromeAlpha(icon: Drawable): IntArray? {
        if (icon !is AdaptiveIconDrawable || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        val layer = icon.monochrome ?: return null
        val alpha = IntArray(WORK_SIZE_PX * WORK_SIZE_PX)
        val pixels = layerPixels(layer)
        for (index in pixels.indices) alpha[index] = pixels[index] ushr ALPHA_SHIFT
        return GlyphVeil.withoutPlate(alpha).takeIf { ThemedGlyph.boundsOf(it, WORK_SIZE_PX) != null }
    }

    private fun layeredAlpha(icon: Drawable): IntArray? {
        if (icon !is AdaptiveIconDrawable) return null
        val foreground = icon.foreground ?: return null
        return ThemedGlyph.alphaOf(
            subject = layerPixels(foreground),
            width = WORK_SIZE_PX,
            height = WORK_SIZE_PX,
            backdrop = icon.background?.let(::layerPixels)
        )
    }

    private fun flatAlpha(icon: Drawable): IntArray {
        val bitmap = createBitmap(WORK_SIZE_PX, WORK_SIZE_PX)
        icon.setBounds(0, 0, WORK_SIZE_PX, WORK_SIZE_PX)
        icon.draw(Canvas(bitmap))
        return ThemedGlyph.alphaOf(pixelsOf(bitmap), WORK_SIZE_PX, WORK_SIZE_PX)
    }

    /** A layer of an adaptive icon drawn as the home shows it: its visible 72 dp filling the square. */
    private fun layerPixels(layer: Drawable): IntArray {
        val bitmap = createBitmap(WORK_SIZE_PX, WORK_SIZE_PX)
        val bounds = AppIconHelper.fullBleedLayerBounds(WORK_SIZE_PX)
        layer.setBounds(bounds.left, bounds.top, bounds.right, bounds.bottom)
        layer.draw(Canvas(bitmap))
        return pixelsOf(bitmap)
    }

    private fun pixelsOf(bitmap: Bitmap): IntArray {
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        return pixels
    }

    /** The drawing in [alpha], cropped to its bounds and fitted in the glyph square, white with that alpha. */
    private fun fit(alpha: IntArray): Bitmap {
        val glyph = createBitmap(GLYPH_SIZE_PX, GLYPH_SIZE_PX)
        val source = ThemedGlyph.boundsOf(alpha, WORK_SIZE_PX) ?: return glyph
        val mask = createBitmap(WORK_SIZE_PX, WORK_SIZE_PX)
        mask.setPixels(
            IntArray(alpha.size) { (alpha[it] shl ALPHA_SHIFT) or WHITE_RGB },
            0,
            WORK_SIZE_PX,
            0,
            0,
            WORK_SIZE_PX,
            WORK_SIZE_PX
        )
        val target = ThemedGlyph.fitBounds(source.right - source.left, source.bottom - source.top, GLYPH_SIZE_PX)
        Canvas(glyph).drawBitmap(
            mask,
            Rect(source.left, source.top, source.right, source.bottom),
            Rect(target.left, target.top, target.right, target.bottom),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        )
        return glyph
    }
}
