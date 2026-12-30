package dev.mnascimentos.aureole.feature.home.components.widgets.model

import dev.mnascimentos.aureole.composable.undo.model.UndoSnackbarState
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.SavedWidgetStack
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.undo.UndoController
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A widget or a widget group taken off the home keeps its host ids while "Undo" lasts; when the offer is gone
 * (it expires or another replaces it) the ids are queued for the host to delete. The sweep on load lets go of the
 * host ids nothing uses.
 */
class WidgetIdsReleaseTest {

    private val controller = UndoController()
    private var state = WidgetsUiState(widgetStacks = mapOf(STACK to listOf(1, 2)))

    /** Same steps as removing a widget on the home: the stack loses it, the offer holds its id. */
    private fun removeWidget(widgetId: Int) {
        val previous = state.getWidgetIdsForStack(STACK)
        state = state.copy(widgetStacks = state.widgetStacks + (STACK to previous - widgetId))
        offer(listOf(widgetId)) { state = state.copy(widgetStacks = state.widgetStacks + (STACK to previous)) }
    }

    private fun offer(ids: List<Int>, undo: () -> Unit) {
        state = state.holdingForUndo(ids)
        controller.show(MESSAGE, onDiscard = { state = state.lettingGoAfterUndo(ids) }) {
            state = state.backFromUndo(ids)
            undo()
        }
    }

    private fun currentOffer(): UndoSnackbarState = requireNotNull(controller.state.value)

    @Test
    fun `removing a widget holds its id while the undo lasts`() {
        removeWidget(1)

        assertEquals(listOf(2), state.getWidgetIdsForStack(STACK))
        assertEquals(listOf(1), state.widgetIdsAwaitingUndo)
        assertTrue(state.widgetIdsToRelease.isEmpty())
    }

    @Test
    fun `undoing brings the same widget back and lets nothing go`() {
        removeWidget(1)

        controller.undo()

        assertEquals(listOf(1, 2), state.getWidgetIdsForStack(STACK))
        assertTrue(state.widgetIdsAwaitingUndo.isEmpty())
        assertTrue(state.widgetIdsToRelease.isEmpty())
    }

    @Test
    fun `when the undo expires the id is queued for the host to delete`() {
        removeWidget(1)

        controller.expire(currentOffer().id)

        assertEquals(listOf(1), state.widgetIdsToRelease)
        assertTrue(state.widgetIdsAwaitingUndo.isEmpty())
        assertEquals(listOf(2), state.getWidgetIdsForStack(STACK))
    }

    @Test
    fun `when another offer replaces the undo the first id is let go`() {
        removeWidget(1)
        removeWidget(2)

        assertEquals(listOf(1), state.widgetIdsToRelease)
        assertEquals(listOf(2), state.widgetIdsAwaitingUndo)
    }

    @Test
    fun `an id still shown in a group is not let go`() {
        removeWidget(1)
        state = state.copy(widgetStacks = state.widgetStacks + ("other" to listOf(1)))

        controller.expire(currentOffer().id)

        assertTrue(state.widgetIdsToRelease.isEmpty())
    }

    @Test
    fun `removing a group drops its widgets and dots until the undo brings them back`() {
        val dots = mapOf(widgetDotsKey(STACK, isLandscape = false) to false)
        state = state.copy(widgetStackDots = dots)
        val saved = listOf(SavedWidgetStack(STACK, listOf(1, 2), dots))

        state = state.withoutWidgetGroups(listOf(STACK))
        offer(listOf(1, 2)) { state = state.withWidgetGroups(saved, dots) }
        assertFalse(STACK in state.widgetStacks)
        assertTrue(state.widgetStackDots.isEmpty())

        controller.undo()

        assertEquals(listOf(1, 2), state.getWidgetIdsForStack(STACK))
        assertEquals(dots, state.widgetStackDots)
        assertTrue(state.widgetIdsToRelease.isEmpty())
    }

    @Test
    fun `when the undo of a removed group expires its ids are let go`() {
        state = state.withoutWidgetGroups(listOf(STACK))
        offer(listOf(1, 2)) {}

        controller.expire(currentOffer().id)

        assertEquals(listOf(1, 2), state.widgetIdsToRelease)
    }

    @Test
    fun `the widget groups of an item are itself and its children`() {
        val scroll = LauncherItemState(
            id = "scroll",
            type = LauncherItemType.SCROLL_VIEW,
            children = listOf(group("a"), LauncherItemState(id = "clock", type = LauncherItemType.CLOCK), group("b"))
        )

        assertEquals(listOf("a", "b"), scroll.widgetGroupIds())
        assertEquals(listOf("a"), group("a").widgetGroupIds())
    }

    @Test
    fun `a group still in the other orientation or in the layout an edit goes back to is in use`() {
        val ui = MainUiState(
            portraitGridItems = emptyList(),
            landscapeGridItems = listOf(group("land")),
            cachedPortraitGridItems = listOf(LauncherItemState(id = "s", children = listOf(group("kept"))))
        )

        val inUse = ui.gridItemIdsInUse()

        assertTrue("land" in inUse)
        assertTrue("kept" in inUse)
        assertFalse("gone" in inUse)
    }

    @Test
    fun `the sweep lets go of host ids nothing uses`() {
        val orphans = orphanWidgetIds(hostIds = listOf(1, 2, 7, 8), inUse = setOf(8), state = state)

        assertEquals(listOf(7), orphans)
    }

    @Test
    fun `the sweep keeps the widget being added and the ones waiting for an undo`() {
        removeWidget(1)
        state = state.copy(pendingWidgetId = 9, newFolderWidgetIds = listOf(10))

        val orphans = orphanWidgetIds(hostIds = listOf(1, 2, 9, 10, 11), inUse = emptySet(), state = state)

        assertEquals(listOf(11), orphans)
    }

    private fun group(id: String) = LauncherItemState(id = id, type = LauncherItemType.WIDGET_LIST)

    private companion object {
        const val STACK = "group_1"
        val MESSAGE: TextResource = TextResource.Raw("removed")
    }
}
