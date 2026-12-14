package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import org.junit.Assert.assertEquals
import org.junit.Test

class CustomizePageHeightTest {

    @Test
    fun `a page starts as tall as rows that are taller than it`() {
        assertEquals(0.7f, pageStartFraction(rowsHeightPx = 700f, safeHeightPx = 1_000f, target = 0.6f), 0.001f)
    }

    @Test
    fun `a page starts at its own height when the rows are shorter or were not measured`() {
        assertEquals(0.6f, pageStartFraction(rowsHeightPx = 400f, safeHeightPx = 1_000f, target = 0.6f), 0.001f)
        assertEquals(0.6f, pageStartFraction(rowsHeightPx = 0f, safeHeightPx = 1_000f, target = 0.6f), 0.001f)
        assertEquals(0.6f, pageStartFraction(rowsHeightPx = 400f, safeHeightPx = 0f, target = 0.6f), 0.001f)
    }

    @Test
    fun `a page never starts taller than the screen`() {
        assertEquals(1f, pageStartFraction(rowsHeightPx = 1_200f, safeHeightPx = 1_000f, target = 0.6f), 0.001f)
    }
}
