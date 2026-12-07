package dev.mnascimentos.aureole.composable.preview.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** The editor preview grows to its column next to the sheet, and keeps the real size above it (clock-round-13). */
class PreviewFillScaleTest {

    @Test
    fun `a small clock grows to the width of the column`() {
        // The print 01 clock (274 x 89 dp) in a 418 dp column less 16 dp on each side.
        assertEquals(386f / 274f, previewFillScale(274f, 89f, 386f, 380f), DELTA)
    }

    @Test
    fun `a clock too tall for the column stops at its height`() {
        assertEquals(2f, previewFillScale(100f, 100f, 400f, 200f), DELTA)
    }

    @Test
    fun `the text of a clock without a card grows about 2,4 times (print 21)`() {
        val scale = previewFillScale(166f, 60f, 402f, 380f)

        assertEquals(402f, 166f * scale, DELTA)
    }

    @Test
    fun `nothing measured or no bound keeps the real size`() {
        assertEquals(1f, previewFillScale(0f, 10f, 300f, 300f), DELTA)
        assertEquals(1f, previewFillScale(100f, 100f, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY), DELTA)
        assertEquals(3f, previewFillScale(100f, 100f, 300f, Float.POSITIVE_INFINITY), DELTA)
    }

    @Test
    fun `above the sheet the preview keeps its real size, next to it it grows`() {
        assertEquals(1f, previewScale(false, 100f, 50f, 400f, 400f), DELTA)
        assertEquals(4f, previewScale(true, 100f, 50f, 400f, 400f), DELTA)
        assertEquals(0.5f, previewScale(false, 800f, 50f, 400f, 400f), DELTA)
    }

    private companion object {
        const val DELTA = 0.001f
    }
}
