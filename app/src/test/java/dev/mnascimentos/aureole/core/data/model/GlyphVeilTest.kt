package dev.mnascimentos.aureole.core.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class GlyphVeilTest {

    private fun row(vararg alpha: Int) = intArrayOf(*alpha)

    @Test
    fun `a faint pixel far from the shape is dropped`() {
        val glyph = row(FAINT, 0, 0, 0, 0, FULL)

        assertEquals(0, GlyphVeil.without(glyph, glyph.size)[0])
    }

    @Test
    fun `a faint pixel beside the shape is its soft edge and stays`() {
        val glyph = row(0, 0, FAINT, FULL, FAINT, 0)

        val result = GlyphVeil.without(glyph, glyph.size)

        assertEquals(FAINT, result[2])
        assertEquals(FAINT, result[4])
        assertEquals(FULL, result[3])
    }

    @Test
    fun `a faint pixel above or below the shape stays too`() {
        // Two rows of one pixel each: the faint one is right above the shape.
        val result = GlyphVeil.without(row(FAINT, FULL), 1)

        assertEquals(FAINT, result[0])
    }

    @Test
    fun `the end of a row is not beside the start of the next one`() {
        // 4 x 2: the faint pixel ends the first row and the shape starts the second, in another column.
        val result = GlyphVeil.without(row(0, 0, 0, FAINT, FULL, 0, 0, 0), 4)

        assertEquals(0, result[3])
    }

    private companion object {
        const val FULL = 255
        const val FAINT = 95
    }
}
