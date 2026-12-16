package dev.mnascimentos.aureole.core.data.model

/** A pixel at least this opaque belongs to the shape. */
private const val OPAQUE_ALPHA = 128

/** How far from the shape, in pixels of the work image, its soft edge goes. */
private const val EDGE_PX = 3

/** The faint leftover around a themed glyph: what the cut kept half transparent and is not the edge of the shape. */
internal object GlyphVeil {

    /**
     * [glyph] ([width] wide) without what is too faint to be the shape and is not the soft edge of it: a second,
     * weaker color of the icon (a darker disc behind the drawing) comes out of the cut half transparent, and would
     * show as a veil around the glyph, cut square by its bounds.
     */
    fun without(glyph: IntArray, width: Int): IntArray = IntArray(glyph.size) { index ->
        val alpha = glyph[index]
        if (alpha == 0 || alpha >= OPAQUE_ALPHA || isByTheShape(glyph, index, width)) alpha else 0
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
