package dev.mnascimentos.aureole.feature.home.grid.model

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** "Resize on home" opens the Layout mode focused on a widget group (widgets-refactor RF-06, D-05 C). */
class GridEditFocusTest {

    private val group = LauncherItemState(id = "g", type = LauncherItemType.WIDGET_LIST)
    private val clock = LauncherItemState(id = "c", type = LauncherItemType.CLOCK)

    @Test
    fun `entering the Layout mode for an item keeps the layout to go back to and focuses it`() {
        val state = MainUiState(gridItems = listOf(group, clock), portraitGridItems = listOf(group, clock))

        val editing = state.enteringGridEdit(focusItemId = "g")

        assertTrue(editing.isGridEditMode)
        assertEquals("g", editing.gridEditFocusId)
        assertEquals(listOf(group, clock), editing.cachedGridItems)
        assertEquals(listOf(group, clock), editing.cachedPortraitGridItems)
    }

    @Test
    fun `already in the Layout mode, the layout it started from is kept`() {
        val started = MainUiState(gridItems = listOf(clock)).enteringGridEdit(focusItemId = null)
        val withNewGroup = started.copy(gridItems = listOf(clock, group))

        val focused = withNewGroup.enteringGridEdit(focusItemId = "g")

        assertEquals(listOf(clock), focused.cachedGridItems)
        assertEquals("g", focused.gridEditFocusId)
    }

    @Test
    fun `the whole home has no focus`() {
        assertNull(MainUiState().enteringGridEdit(focusItemId = null).gridEditFocusId)
    }

    @Test
    fun `the focused item stands out and the others step back, only in the Layout mode`() {
        assertEquals(GridEditEmphasis.FOCUSED, gridEditEmphasis("g", focusItemId = "g", isEditMode = true))
        assertEquals(GridEditEmphasis.BACKGROUND, gridEditEmphasis("c", focusItemId = "g", isEditMode = true))
        assertEquals(GridEditEmphasis.NORMAL, gridEditEmphasis("c", focusItemId = null, isEditMode = true))
        assertEquals(GridEditEmphasis.NORMAL, gridEditEmphasis("g", focusItemId = "g", isEditMode = false))
    }
}
