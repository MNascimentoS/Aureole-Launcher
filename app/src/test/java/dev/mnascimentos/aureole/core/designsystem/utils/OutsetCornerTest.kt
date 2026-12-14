package dev.mnascimentos.aureole.core.designsystem.utils

import org.junit.Assert.assertEquals
import org.junit.Test

/** The corners of an outline around a component (customize-screen-refactor D-41). */
class OutsetCornerTest {

    @Test
    fun `a round component gets an outline that shares the center of its corners`() {
        assertEquals(22f, outsetCorner(radius = 16f, outset = 6f), 0f)
    }

    @Test
    fun `a straight component gets a straight outline`() {
        assertEquals(0f, outsetCorner(radius = 0f, outset = 6f), 0f)
    }
}
