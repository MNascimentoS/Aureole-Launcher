package dev.mnascimentos.aureole.core.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The glyph of an icon without a monochrome layer: what stands out from its background (themed-icons RF-02). */
class ThemedGlyphTest {

    private fun image(fill: Int, draw: (IntArray) -> Unit = {}) = IntArray(SIZE * SIZE) { fill }.also(draw)

    private fun IntArray.rect(from: Int, to: Int, color: Int) {
        for (y in from until to) for (x in from until to) this[y * SIZE + x] = color
    }

    private fun IntArray.at(x: Int, y: Int) = this[y * SIZE + x]

    @Test
    fun `a light drawing on a dark background and a dark one on a light background both stand out`() {
        val light = ThemedGlyph.alphaOf(image(CLEAR) { it.rect(8, 16, WHITE) }, SIZE, SIZE, image(BLACK))
        val dark = ThemedGlyph.alphaOf(image(CLEAR) { it.rect(8, 16, BLACK) }, SIZE, SIZE, image(WHITE))

        assertEquals(FULL, light.at(12, 12))
        assertEquals(FULL, dark.at(12, 12))
        assertEquals(0, dark.at(2, 2))
    }

    @Test
    fun `the part of the drawing with the color of the background is left out`() {
        // A white bubble with a green hole drawn in it, over a green background: the hole reads as background.
        val subject = image(CLEAR) {
            it.rect(6, 18, WHITE)
            it.rect(10, 14, GREEN)
        }

        val alpha = ThemedGlyph.alphaOf(subject, SIZE, SIZE, image(GREEN))

        assertEquals(FULL, alpha.at(7, 7))
        assertEquals(0, alpha.at(12, 12))
    }

    @Test
    fun `a foreground that brings its own plate loses the plate and keeps the drawing inside`() {
        // A white plate with a dark mark, over a blue background: everything stands out from the blue, as a blob.
        val subject = image(CLEAR) {
            it.rect(2, 22, WHITE)
            it.rect(9, 15, BLACK)
        }

        val alpha = ThemedGlyph.alphaOf(subject, SIZE, SIZE, image(BLUE))

        assertEquals(0, alpha.at(4, 4))
        assertEquals(FULL, alpha.at(12, 12))
    }

    @Test
    fun `a flat icon that covers everything uses the color of its rim as the background`() {
        val alpha = ThemedGlyph.alphaOf(image(BLUE) { it.rect(8, 16, WHITE) }, SIZE, SIZE)

        assertEquals(0, alpha.at(1, 1))
        assertEquals(FULL, alpha.at(12, 12))
    }

    @Test
    fun `a blob of one color with nothing inside stays as the shape`() {
        val alpha = ThemedGlyph.alphaOf(image(CLEAR) { it.rect(2, 22, WHITE) }, SIZE, SIZE, image(BLUE))

        assertEquals(FULL, alpha.at(12, 12))
        assertEquals(0, alpha.at(0, 0))
    }

    @Test
    fun `a flat icon of one color everywhere stays whole`() {
        val alpha = ThemedGlyph.alphaOf(image(BLUE), SIZE, SIZE)

        assertTrue(alpha.all { it == FULL })
    }

    @Test
    fun `a drawing with the same color as the background falls back to its shape`() {
        val alpha = ThemedGlyph.alphaOf(image(CLEAR) { it.rect(10, 14, BLUE) }, SIZE, SIZE, image(BLUE))

        assertEquals(FULL, alpha.at(12, 12))
    }

    @Test
    fun `an empty layer gives an empty glyph`() {
        val alpha = ThemedGlyph.alphaOf(image(CLEAR), SIZE, SIZE, image(BLUE))

        assertTrue(alpha.all { it == 0 })
        assertNull(ThemedGlyph.boundsOf(alpha, SIZE))
    }

    @Test
    fun `the bounds are the box of the drawing`() {
        val alpha = ThemedGlyph.alphaOf(image(CLEAR) { it.rect(8, 16, WHITE) }, SIZE, SIZE, image(BLACK))

        assertEquals(LayerBounds(8, 8, 16, 16), ThemedGlyph.boundsOf(alpha, SIZE))
    }

    @Test
    fun `a drawing is fitted with its proportion kept, centered in the box`() {
        assertEquals(LayerBounds(0, 0, 96, 96), ThemedGlyph.fitBounds(40, 40, 96))
        assertEquals(LayerBounds(24, 0, 72, 96), ThemedGlyph.fitBounds(20, 40, 96))
        assertEquals(LayerBounds(0, 36, 96, 60), ThemedGlyph.fitBounds(80, 20, 96))
        assertEquals(LayerBounds(0, 0, 96, 96), ThemedGlyph.fitBounds(0, 0, 96))
    }

    private companion object {
        const val SIZE = 24
        const val FULL = 255
        const val CLEAR = 0
        const val WHITE = 0xFFFFFFFF.toInt()
        const val BLACK = 0xFF000000.toInt()
        const val GREEN = 0xFF25D366.toInt()
        const val BLUE = 0xFF2255CC.toInt()
    }
}
