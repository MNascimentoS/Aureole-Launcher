package dev.mnascimentos.aureole.feature.home.components.widgets.model

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import org.junit.Assert.assertEquals
import org.junit.Test

/** Which widgets of the host nothing uses at launch, and which saved keys belong to groups gone from the home. */
class StrayWidgetsTest {

    private fun group(id: String) = LauncherItemState(id = id, type = LauncherItemType.WIDGET_LIST)

    private val readWell = HomeReads(isGridRead = true, isFoldersRead = true)

    /** One stray widget, nothing else saved or held, everything read well. */
    private val base = StrayWidgetsInput(
        reads = readWell,
        isRestorePending = false,
        cited = emptySet(),
        hostIds = listOf(STRAY),
        widgetPrefs = emptyMap<String, Any?>(),
        layouts = emptyList(),
        otherUses = emptySet()
    )

    @Test
    fun `a widget nothing holds is let go`() {
        assertEquals(listOf(STRAY), base.strayWidgets().widgetIds)
    }

    @Test
    fun `a widget of a group in portrait stays`() {
        val stray = base.copy(
            hostIds = listOf(STRAY, 7),
            widgetPrefs = mapOf("widget_ids_stack_a" to "7"),
            layouts = listOf(group("a"))
        ).strayWidgets()

        assertEquals(listOf(STRAY), stray.widgetIds)
        assertEquals(emptyList<String>(), stray.groupKeys)
    }

    @Test
    fun `a widget of a group only in the other orientation stays`() {
        val landscape = listOf(LauncherItemState(id = "b", type = LauncherItemType.WIDGET_LIST))
        val stray = base.copy(
            hostIds = listOf(7),
            widgetPrefs = mapOf("widget_ids_stack_b" to "7", "widget_dots_stack_b_landscape" to false),
            layouts = landscape
        ).strayWidgets()

        assertEquals(StrayWidgets(), stray)
    }

    @Test
    fun `a widget of a group inside a scroll group stays`() {
        val scroll = LauncherItemState(id = "s", type = LauncherItemType.SCROLL_VIEW, children = listOf(group("in")))

        val stray = base.copy(
            hostIds = listOf(7),
            widgetPrefs = mapOf("widget_ids_stack_in" to "7"),
            layouts = listOf(scroll)
        ).strayWidgets()

        assertEquals(emptyList<Int>(), stray.widgetIds)
    }

    @Test
    fun `a widget of the old widget row stays`() {
        val stray = base.copy(
            hostIds = listOf(7, 8),
            widgetPrefs = mapOf("top_widget_ids_list" to "7", "widget_ids_stack_top_widgets" to "8")
        ).strayWidgets()

        assertEquals(StrayWidgets(), stray)
    }

    @Test
    fun `widgets held elsewhere stay`() {
        // Folders, the folder being created, the widget being added, waiting for undo or already queued.
        val stray = base.copy(hostIds = listOf(1, 2, 3, STRAY), otherUses = setOf(1, 2, 3)).strayWidgets()

        assertEquals(listOf(STRAY), stray.widgetIds)
    }

    @Test
    fun `a widget a copy of the home holds stays, and goes once no copy holds it`() {
        assertEquals(emptyList<Int>(), base.copy(cited = setOf(STRAY)).strayWidgets().widgetIds)
        assertEquals(listOf(STRAY), base.copy(cited = setOf(1)).strayWidgets().widgetIds)
    }

    @Test
    fun `the keys of a group gone from both layouts are erased and its widgets let go`() {
        val stray = base.copy(
            hostIds = listOf(7, 8),
            widgetPrefs = mapOf(
                "widget_ids_stack_gone" to "7",
                "widget_dots_stack_gone" to true,
                "widget_dots_stack_gone_landscape" to false,
                "widget_ids_stack_kept" to "8",
                "widget_dots_stack_kept" to true,
                "widget_row_height" to 160f
            ),
            layouts = listOf(group("kept"))
        ).strayWidgets()

        assertEquals(listOf(7), stray.widgetIds)
        assertEquals(
            setOf("widget_ids_stack_gone", "widget_dots_stack_gone", "widget_dots_stack_gone_landscape"),
            stray.groupKeys.toSet()
        )
    }

    @Test
    fun `nothing runs before the layouts and the folders are read`() {
        assertEquals(StrayWidgets(), base.copy(reads = HomeReads(isGridRead = true)).strayWidgets())
        assertEquals(StrayWidgets(), base.copy(reads = HomeReads(isFoldersRead = true)).strayWidgets())
    }

    @Test
    fun `nothing runs when a layout could not be read`() {
        assertEquals(StrayWidgets(), base.copy(reads = readWell.copy(hasGridFailed = true)).strayWidgets())
    }

    @Test
    fun `nothing runs while a restore is pending`() {
        assertEquals(StrayWidgets(), base.copy(isRestorePending = true).strayWidgets())
    }

    @Test
    fun `nothing runs when a copy of the home could not be read`() {
        val gone = mapOf("widget_ids_stack_gone" to "5")

        assertEquals(StrayWidgets(), base.copy(widgetPrefs = gone, cited = null).strayWidgets())
    }

    private companion object {
        const val STRAY = 42
    }
}
