package dev.mnascimentos.aureole.feature.home.components.widgets.model

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The one-widget items of an older layout become "Widgets" groups (widgets-refactor RF-03, D-01 A). */
class SingleWidgetMigrationTest {

    private val single = LauncherItemState(
        id = "w1",
        type = LauncherItemType.SINGLE_APP_WIDGET,
        col = 3,
        row = 5,
        colSpan = 14,
        rowSpan = 6,
        minColSpan = 2,
        minRowSpan = 2,
        widgetId = 42
    )

    @Test
    fun `a single widget becomes a group with the same id, cell and size, holding its widget`() {
        val result = listOf(single).migrateSingleWidgets()

        val group = result.items.single()
        assertEquals(LauncherItemType.WIDGET_LIST, group.type)
        assertEquals(single.copy(type = LauncherItemType.WIDGET_LIST, widgetId = null), group)
        assertEquals(mapOf("w1" to listOf(42)), result.stacks)
        assertTrue(result.hasChanges)
    }

    @Test
    fun `a single widget inside a scroll group is migrated too, the group around it kept`() {
        val scroll = LauncherItemState(id = "s", type = LauncherItemType.SCROLL_VIEW, children = listOf(single))

        val result = listOf(scroll).migrateSingleWidgets()

        val migratedScroll = result.items.single()
        assertEquals(LauncherItemType.SCROLL_VIEW, migratedScroll.type)
        assertEquals(LauncherItemType.WIDGET_LIST, migratedScroll.safeChildren.single().type)
        assertEquals(mapOf("w1" to listOf(42)), result.stacks)
    }

    @Test
    fun `a single widget with no valid widget becomes an empty group`() {
        val unbound = listOf(single.copy(id = "a", widgetId = null), single.copy(id = "b", widgetId = -1))

        val result = unbound.migrateSingleWidgets()

        assertTrue(result.items.all { it.type == LauncherItemType.WIDGET_LIST })
        assertEquals(mapOf("a" to emptyList<Int>(), "b" to emptyList()), result.stacks)
    }

    @Test
    fun `a layout with no single widget is left as it is`() {
        val clock = LauncherItemState(id = "c", type = LauncherItemType.CLOCK)
        val group = LauncherItemState(id = "g", type = LauncherItemType.WIDGET_LIST)

        val result = listOf(clock, group).migrateSingleWidgets()

        assertEquals(listOf(clock, group), result.items)
        assertFalse(result.hasChanges)
    }

    @Test
    fun `running it again on a migrated layout changes nothing`() {
        val once = listOf(single).migrateSingleWidgets().items

        assertFalse(once.migrateSingleWidgets().hasChanges)
    }
}
