package dev.mnascimentos.aureole.feature.home.components.widgets.model

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import org.junit.Assert.assertEquals
import org.junit.Test

/** Which "Widgets" groups leave the home and which widget ids the host may delete. */
class WidgetReleaseTest {

    private fun group(id: String) = LauncherItemState(id = id, type = LauncherItemType.WIDGET_LIST)

    private val scroll = LauncherItemState(
        id = "scroll",
        type = LauncherItemType.SCROLL_VIEW,
        children = listOf(group("inner"), LauncherItemState(id = "clock", type = LauncherItemType.CLOCK))
    )

    @Test
    fun `the groups of a layout include the ones inside scroll groups, once each`() {
        val items = listOf(group("a"), scroll, group("a"), group("top_widgets"))

        assertEquals(listOf("a", "inner"), items.widgetGroupIds())
    }

    @Test
    fun `saving the edit takes only the groups gone from both orientations`() {
        val before = listOf(group("gone"), group("kept"), scroll)
        val afterPortrait = listOf(group("kept"))
        val afterLandscape = listOf(scroll)

        assertEquals(listOf("gone"), widgetGroupsLeft(before, afterPortrait + afterLandscape))
    }

    @Test
    fun `nothing is taken when the edit removed no group`() {
        val layout = listOf(group("a"), scroll)

        assertEquals(emptyList<String>(), widgetGroupsLeft(layout, layout))
    }

    @Test
    fun `the widgets on screen are those of every group and of the old widget row`() {
        val state = WidgetsUiState(topWidgetIds = listOf(1), widgetStacks = mapOf("a" to listOf(2, 3)))

        assertEquals(setOf(1, 2, 3), state.widgetIdsInStacks())
    }

    @Test
    fun `an id a copy holds stays with the system, the others go`() {
        assertEquals(listOf(1, 3), releasableWidgetIds(listOf(1, 2, 3), cited = setOf(2)))
        assertEquals(listOf(1, 2), releasableWidgetIds(listOf(1, 2), cited = emptySet()))
    }

    @Test
    fun `when a copy could not be read, no id goes`() {
        assertEquals(emptyList<Int>(), releasableWidgetIds(listOf(1, 2), cited = null))
    }
}
