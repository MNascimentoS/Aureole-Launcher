package dev.mnascimentos.aureole.feature.home.components.widgets.area

import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.fakes.FakeWidgetAreaLinks
import dev.mnascimentos.aureole.fakes.FakeWidgetMigrationFlags
import dev.mnascimentos.aureole.fakes.FakeWidgetStackStorage
import dev.mnascimentos.aureole.fakes.RecordingUndoOffers
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState
import dev.mnascimentos.aureole.feature.home.model.WidgetStackBottomSheetState
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The widgets of each group on the plain JVM: what adding, removing and reordering leave in the state, what they
 * save and the undos they offer, with fakes in place of the widget repository and the other areas.
 */
class WidgetStackLogicTest {

    private val holder = HomeAreasHolder()
    private val storage = FakeWidgetStackStorage()
    private val links = FakeWidgetAreaLinks()
    private val undo = RecordingUndoOffers()

    private fun TestScope.area() =
        WidgetArea(holder, storage, FakeWidgetMigrationFlags(), links, undo, backgroundScope)

    private val widgets get() = holder.widgetsState.value

    private fun TestScope.areaWithGroup(vararg ids: Int): WidgetArea {
        storage.stacks[GROUP] = ids.toList()
        holder.updateWidgetsState { it.copy(widgetStacks = mapOf(GROUP to ids.toList())) }
        return area()
    }

    @Test
    fun `the target group is the one asked, then the picker, the sheet, the item edited and the widget row`() =
        runTest {
            val stacks = area().stacks
            assertEquals("top_widgets", stacks.resolveTargetStackId(null))

            holder.updateAreas { it.copy(main = it.main.copy(editingGridItem = LauncherItemState(id = "edited"))) }
            assertEquals("edited", stacks.resolveTargetStackId(null))

            holder.updateWidgetsState {
                it.copy(activeWidgetStackBottomSheet = WidgetStackBottomSheetState(null, "sheet"))
            }
            assertEquals("sheet", stacks.resolveTargetStackId(null))

            holder.updateWidgetsState { it.copy(targetWidgetStackId = "picker") }
            assertEquals("picker", stacks.resolveTargetStackId(null))
            assertEquals("asked", stacks.resolveTargetStackId("asked"))
        }

    @Test
    fun `adding a second widget saves the group and turns its dots on`() = runTest {
        val area = areaWithGroup(1)
        storage.dots[GROUP] = false

        area.groups.addWidgetId(2, GROUP)

        assertEquals(listOf(1, 2), widgets.widgetStacks[GROUP])
        assertEquals(listOf(1, 2), storage.stacks[GROUP])
        assertEquals(true, storage.dots[GROUP])
        assertEquals(true, widgets.widgetStackDots[widgetDotsKey(GROUP, isLandscape = true)])
        assertFalse(widgets.isAddingWidgetGroup)
    }

    @Test
    fun `adding a widget already in the group changes nothing`() = runTest {
        val area = areaWithGroup(1, 2)

        area.groups.addWidgetId(2, GROUP)

        assertEquals(listOf(1, 2), storage.stacks[GROUP])
        assertTrue(storage.dots.isEmpty())
    }

    @Test
    fun `the widget row keeps its own list of widgets too`() = runTest {
        val area = area()

        area.groups.addWidgetId(5, null)

        assertEquals(listOf(5), widgets.topWidgetIds)
        assertEquals(listOf(5), storage.stacks["top_widgets"])
    }

    @Test
    fun `a widget the folder takes goes nowhere else`() = runTest {
        links.folderTakes = true
        val area = areaWithGroup(1)
        holder.updateWidgetsState { it.copy(isAddingWidgetGroup = true) }

        area.groups.addWidgetId(7, null)

        assertEquals(listOf(7), links.takenByFolder)
        assertEquals(listOf(1), storage.stacks[GROUP])
        assertFalse(widgets.isAddingWidgetGroup)
    }

    @Test
    fun `a new group is born with the widget picked, its dots off and its editor open`() = runTest {
        links.placeItem = { spec ->
            val item = LauncherItemState(id = NEW_GROUP, type = spec.type)
            holder.updateAreas { it.copy(main = it.main.copy(gridItems = listOf(item))) }
            NEW_GROUP
        }
        val area = area()
        area.groups.startAddingWidgetGroup()
        assertTrue(widgets.showWidgetPicker)

        area.groups.addWidgetId(9, null)

        assertEquals(LauncherItemType.WIDGET_LIST, links.placed.single().type)
        assertEquals(listOf(9), storage.stacks[NEW_GROUP])
        assertEquals(false, storage.dots[NEW_GROUP])
        assertEquals(false, widgets.widgetStackDots[widgetDotsKey(NEW_GROUP, isLandscape = true)])
        assertEquals(NEW_GROUP, holder.mainState.value.editingGridItem?.id)
        assertFalse(widgets.isAddingWidgetGroup)
    }

    @Test
    fun `no room for a new group adds nothing`() = runTest {
        val area = area()
        area.groups.startAddingWidgetGroup()

        area.groups.addWidgetId(9, null)

        assertTrue(storage.stacks.isEmpty())
        assertFalse(widgets.isAddingWidgetGroup)
    }

    @Test
    fun `cancelling a new group forgets the group and the folder waiting for a widget`() = runTest {
        val area = area()
        holder.updateAreas {
            it.copy(
                main = it.main.copy(targetParentContainerId = "parent"),
                widgets = it.widgets.copy(isAddingWidgetGroup = true, targetWidgetFolderId = "folder")
            )
        }

        area.groups.cancelAddingWidgetGroup()

        assertNull(holder.mainState.value.targetParentContainerId)
        assertFalse(widgets.isAddingWidgetGroup)
        assertNull(widgets.targetWidgetFolderId)
    }

    @Test
    fun `removing with undo turns the dots off and the undo brings the widget and the dots back`() = runTest {
        val area = areaWithGroup(1, 2)
        storage.dots[GROUP] = true

        area.stacks.removeWidgetWithUndo(2, GROUP)

        assertEquals(listOf(1), storage.stacks[GROUP])
        assertEquals(false, storage.dots[GROUP])
        assertEquals(listOf(2), widgets.widgetIdsAwaitingUndo)
        assertEquals(TextResource.fromResId(R.string.home_undo_widget_removed), undo.offers.single().first)

        undo.undoLast()

        assertEquals(listOf(1, 2), storage.stacks[GROUP])
        assertEquals(true, storage.dots[GROUP])
        assertTrue(widgets.widgetIdsAwaitingUndo.isEmpty())
    }

    @Test
    fun `a removal whose undo expires lets the widget id go`() = runTest {
        val area = areaWithGroup(1, 2)

        area.stacks.removeWidgetWithUndo(2, GROUP)
        undo.discardLast()

        assertEquals(listOf(2), widgets.widgetIdsToRelease)
        assertTrue(widgets.widgetIdsAwaitingUndo.isEmpty())
    }

    @Test
    fun `removing a widget not in the group offers no undo`() = runTest {
        val area = areaWithGroup(1)

        area.stacks.removeWidgetWithUndo(4, GROUP)

        assertTrue(undo.offers.isEmpty())
        assertEquals(listOf(1), storage.stacks[GROUP])
    }

    @Test
    fun `reordering with undo saves the order and the undo puts the old one back`() = runTest {
        val area = areaWithGroup(1, 2, 3)

        area.stacks.reorderWidgetsWithUndo(listOf(3, 1, 2), GROUP)
        assertEquals(listOf(3, 1, 2), storage.stacks[GROUP])
        assertEquals(TextResource.fromResId(R.string.home_undo_widget_order_changed), undo.offers.single().first)

        undo.undoLast()
        assertEquals(listOf(1, 2, 3), storage.stacks[GROUP])
        assertEquals(listOf(1, 2, 3), widgets.widgetStacks[GROUP])
    }

    @Test
    fun `the same order offers no undo`() = runTest {
        val area = areaWithGroup(1, 2)

        area.stacks.reorderWidgetsWithUndo(listOf(1, 2), GROUP)

        assertTrue(undo.offers.isEmpty())
    }

    @Test
    fun `the widget row height shows and is saved`() = runTest {
        area().stacks.setWidgetRowHeight(HEIGHT.dp)

        assertEquals(HEIGHT.dp, widgets.widgetRowHeight)
        assertEquals(HEIGHT, storage.rowHeight)
    }

    private companion object {
        const val GROUP = "group"
        const val NEW_GROUP = "new-group"
        const val HEIGHT = 200f
    }
}
