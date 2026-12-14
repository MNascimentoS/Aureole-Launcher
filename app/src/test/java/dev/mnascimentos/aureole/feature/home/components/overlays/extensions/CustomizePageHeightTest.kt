package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import org.junit.Assert.assertEquals
import org.junit.Test

class CustomizePageHeightTest {

    private fun fraction(rows: Float, safe: Float = 1_000f, hasPreview: Boolean = false) =
        pageRestFraction(rowsHeightPx = rows, safeHeightPx = safe, hasPreview = hasPreview, fallback = 0.6f)

    @Test
    fun `a page is as tall as the rows, shorter or taller than its own height`() {
        assertEquals(0.45f, fraction(rows = 450f), 0.001f)
        assertEquals(0.8f, fraction(rows = 800f), 0.001f)
        assertEquals(1f, fraction(rows = 1_200f), 0.001f)
    }

    @Test
    fun `a picker keeps that height too, up to where its preview fits`() {
        assertEquals(0.55f, fraction(rows = 550f, hasPreview = true), 0.001f)
        assertEquals(0.66f, fraction(rows = 800f, hasPreview = true), 0.001f)
    }

    @Test
    fun `with the rows not measured a page has its own height`() {
        assertEquals(0.6f, fraction(rows = 0f), 0.001f)
        assertEquals(0.6f, fraction(rows = 400f, safe = 0f), 0.001f)
    }
}
