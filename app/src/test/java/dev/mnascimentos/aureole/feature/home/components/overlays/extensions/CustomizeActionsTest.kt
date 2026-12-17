package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.ScrollOrientation
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAdjustItem
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomizeActionsTest {

    private data class Call(val type: LauncherItemType, val orientation: ScrollOrientation?)

    @Test
    fun `when adding an app group, should add the grid item, which opens its own editor`() {
        val calls = mutableListOf<Call>()
        val edited = mutableListOf<Call>()
        val actions = createDefaultHomeScreenActions().copy(
            onAddGridItem = { type, _, o -> calls += Call(type, o) },
            onAddGridItemAndEdit = { type, o -> edited += Call(type, o) }
        )

        actions.addCustomizeItem(CustomizeAddItem.CONTAINER)

        assertEquals(listOf(Call(LauncherItemType.SHORTCUTS_CONTAINER, null)), calls)
        assertTrue(edited.isEmpty())
    }

    @Test
    fun `when adding a scrolling group or a quick button, should add it with its editor open (RF-21, RF-25)`() {
        val calls = mutableListOf<Call>()
        val edited = mutableListOf<Call>()
        val actions = createDefaultHomeScreenActions().copy(
            onAddGridItem = { type, _, o -> calls += Call(type, o) },
            onAddGridItemAndEdit = { type, o -> edited += Call(type, o) }
        )

        listOf(CustomizeAddItem.SCROLL_GROUP, CustomizeAddItem.QUICK_BUTTON).forEach(actions::addCustomizeItem)

        assertEquals(
            listOf(
                Call(LauncherItemType.SCROLL_VIEW, ScrollOrientation.VERTICAL),
                Call(LauncherItemType.QUICK_BUTTON, null)
            ),
            edited
        )
        assertTrue(calls.isEmpty())
    }

    @Test
    fun `when adding an apps list, should ask for a new list and not add a grid item`() {
        var asked = false
        var added = false
        val actions = createDefaultHomeScreenActions().copy(
            onAddAppsList = { asked = true },
            onAddGridItem = { _, _, _ -> added = true }
        )

        actions.addCustomizeItem(CustomizeAddItem.APPS_LIST)

        assertTrue(asked)
        assertEquals(false, added)
    }

    @Test
    fun `when adding a clock, should add a new clock and not a plain grid item`() {
        var added = 0
        var gridItems = 0
        val actions = createDefaultHomeScreenActions().copy(
            onAddClock = { added++ },
            onAddGridItem = { _, _, _ -> gridItems++ }
        )

        actions.addCustomizeItem(CustomizeAddItem.CLOCK)
        actions.addCustomizeItem(CustomizeAddItem.CLOCK)

        assertEquals(2, added)
        assertEquals(0, gridItems)
    }

    @Test
    fun `when adding Widgets, should start a widget group from the picker and add no grid item yet`() {
        var started = 0
        var gridItems = 0
        val actions = createDefaultHomeScreenActions().copy(
            onAddWidgetGroup = { started++ },
            onAddGridItem = { _, _, _ -> gridItems++ }
        )

        actions.addCustomizeItem(CustomizeAddItem.WIDGETS)

        assertEquals(1, started)
        assertEquals(0, gridItems)
    }

    @Test
    fun `when tapping each row, should run its action and close or open its page`() {
        val log = mutableListOf<String>()
        val actions = createDefaultHomeScreenActions().copy(
            onEnterGridEditMode = { log += "grid" },
            onAddGridItem = { _, _, _ -> log += "added" }
        )

        CustomizeAdjustItem.entries.forEach { row ->
            actions.openCustomizeRow(
                row = row,
                onOpenPage = { log += it.name },
                onHide = { log += "hide" },
                onOpenSettings = { log += "settings" }
            )
        }

        assertEquals(listOf("grid", "hide", "APPEARANCE", "BEHAVIOR", "ADD_WIDGETS", "settings"), log)
    }
}
