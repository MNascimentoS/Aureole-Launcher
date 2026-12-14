package dev.mnascimentos.aureole.core.designsystem.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** `AureoleEditOverlayState.collapse` (clock-round-13 D-18). */
class AureoleEditOverlayStateTest {

    @Test
    fun `expanded with a sheet on screen, collapse asks the sheet, which animates`() {
        val state = AureoleEditOverlayState(initialExpanded = true)
        var asked = 0
        state.collapser = { asked++ }

        state.collapse()

        assertEquals(1, asked)
        // The sheet itself reports the new height when its settle starts.
        assertTrue(state.isExpanded)
    }

    @Test
    fun `expanded with no sheet on screen, collapse goes straight to rest`() {
        val state = AureoleEditOverlayState(initialExpanded = true)

        state.collapse()

        assertFalse(state.isExpanded)
    }

    @Test
    fun `at rest, collapse does nothing`() {
        val state = AureoleEditOverlayState()
        var asked = 0
        state.collapser = { asked++ }

        state.collapse()

        assertEquals(0, asked)
        assertFalse(state.isExpanded)
    }
}
