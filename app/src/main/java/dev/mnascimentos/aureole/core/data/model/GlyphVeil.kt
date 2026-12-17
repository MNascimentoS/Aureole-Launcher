package dev.mnascimentos.aureole.core.data.model

/** A pixel at least this opaque belongs to the shape. */
private const val OPAQUE_ALPHA = 128

/** How far from the shape, in pixels of the work image, its soft edge goes. */
private const val EDGE_PX = 3

private const val FULL_ALPHA = 255

/** Alphas this close to the most common faint one are the same plate (it is shaded a little). */
private const val PLATE_BAND = 4

/** A faint alpha is a plate when it covers at least this share of what the layer draws. */
private const val PLATE_MIN_SHARE = 0.2f

/** The faint leftover around a themed glyph: what the cut kept half transparent and is not the edge of the shape. */
internal object GlyphVeil {

    /**
     * [glyph] ([width] wide) without what is too faint to be the shape and is not the soft edge of it: a second,
     * weaker color of the icon (a darker disc behind the drawing) passes the cut weak and takes the second tone, and
     * would show as a veil around the glyph, cut square by its bounds. Runs on the finished glyph, tones included.
     */
    fun without(glyph: IntArray, width: Int): IntArray {
        // With nothing opaque there is no shape to tell the veil from: the glyph stays as it is.
        if (glyph.none { it >= OPAQUE_ALPHA }) return glyph
        return IntArray(glyph.size) { index ->
            val alpha = glyph[index]
            if (alpha == 0 || alpha >= OPAQUE_ALPHA || isByTheShape(glyph, index, width)) alpha else 0
        }
    }

    /**
     * [alpha] of a ready-made monochrome layer without the flat translucent plate some icons draw behind the
     * glyph (a faint square under the person of a contacts app): when one faint alpha covers a good part of the
     * layer, it is the plate, and it is taken out of every pixel, so the soft edges of the drawing stay soft.
     */
    fun withoutPlate(alpha: IntArray): IntArray {
        val histogram = IntArray(OPAQUE_ALPHA)
        var drawn = 0
        for (value in alpha) {
            if (value == 0) continue
            drawn++
            if (value < OPAQUE_ALPHA) histogram[value]++
        }
        val level = (1 until OPAQUE_ALPHA).maxBy { histogram[it] }
        val band = (level - PLATE_BAND)..(level + PLATE_BAND)
        val plate = band.sumOf { histogram.getOrElse(it) { 0 } }
        if (drawn == 0 || plate < drawn * PLATE_MIN_SHARE) return alpha
        val floor = band.last
        return IntArray(alpha.size) { index ->
            ((alpha[index] - floor).coerceAtLeast(0) * FULL_ALPHA) / (FULL_ALPHA - floor)
        }
    }

    /** The pixel at [index] is within [EDGE_PX] of the shape, in its row or in its column. */
    private fun isByTheShape(shape: IntArray, index: Int, width: Int): Boolean {
        val x = index % width
        return (1..EDGE_PX).any { step ->
            (x >= step && shape[index - step] >= OPAQUE_ALPHA) ||
                (x < width - step && shape[index + step] >= OPAQUE_ALPHA) ||
                (shape.getOrNull(index - step * width) ?: 0) >= OPAQUE_ALPHA ||
                (shape.getOrNull(index + step * width) ?: 0) >= OPAQUE_ALPHA
        }
    }
}
