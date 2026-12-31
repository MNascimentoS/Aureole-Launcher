package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.fakes.GridAreaFixture
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The grid edit mode on the plain JVM: entering, moving, resizing, cancelling and saving, and what each saves. */
@OptIn(ExperimentalCoroutinesApi::class)
class GridEditLogicTest {

    private fun TestScope.fixture() = GridAreaFixture(backgroundScope, StandardTestDispatcher(testScheduler))

    private val clock = LauncherItemState(id = "clock", type = LauncherItemType.CLOCK, colSpan = 2, rowSpan = 2)
    private val list = LauncherItemState(
        id = "list",
        type = LauncherItemType.APPS_LIST,
        col = 2,
        row = 0,
        colSpan = 2,
        rowSpan = 2
    )

    @Test
    fun `a move to a free cell outside the edit is saved at once`() = runTest {
        val f = fixture()
        f.withLayout(clock)

        f.area.edit.moveGridItem("clock", newCol = 1, newRow = 3)

        val moved = f.main.gridItems.single()
        assertEquals(1 to 3, moved.col to moved.row)
        assertEquals(f.main.gridItems, f.main.portraitGridItems)
        assertEquals(f.main.gridItems, f.grid.lastSaved(isLandscape = false))
    }

    @Test
    fun `a move onto another item or off the grid changes nothing`() = runTest {
        val f = fixture()
        f.withLayout(clock, list)

        f.area.edit.moveGridItem("clock", newCol = 1, newRow = 0)
        f.area.edit.moveGridItem("clock", newCol = 19, newRow = 0)
        f.area.edit.moveGridItem("missing", newCol = 0, newRow = 4)

        assertEquals(listOf(clock, list), f.main.gridItems)
        assertTrue(f.grid.saves.isEmpty())
    }

    @Test
    fun `a resize in the edit is kept in memory only, and one that does not fit is refused`() = runTest {
        val f = fixture()
        f.withLayout(clock, list)
        f.area.edit.enterGridEditMode()

        f.area.edit.resizeGridItem("clock", newColSpan = 2, newRowSpan = 4)
        f.area.edit.resizeGridItem("clock", newColSpan = 3, newRowSpan = 2)
        f.area.edit.resizeGridItem("clock", newColSpan = 2, newRowSpan = 31)

        val resized = f.main.gridItems.first { it.id == "clock" }
        assertEquals(2 to 4, resized.colSpan to resized.rowSpan)
        assertTrue(f.grid.saves.isEmpty())
    }

    @Test
    fun `cancelling the edit goes back to the layout it started from`() = runTest {
        val f = fixture()
        f.withLayout(clock)
        f.area.edit.enterGridEditMode()
        f.area.edit.moveGridItem("clock", newCol = 2, newRow = 2)

        f.area.edit.cancelGridEditMode()

        assertFalse(f.main.isGridEditMode)
        assertEquals(listOf(clock), f.main.gridItems)
        assertEquals(listOf(clock), f.main.portraitGridItems)
        assertNull(f.main.cachedGridItems)
        assertTrue(f.grid.saves.isEmpty())
    }

    @Test
    fun `saving the edit writes both layouts and, with no task pending, completes the layout step`() = runTest {
        val f = fixture()
        f.withLayout(clock)
        f.area.edit.enterGridEditMode()
        f.area.edit.moveGridItem("clock", newCol = 0, newRow = 4)

        f.area.edit.saveGridEditMode()

        assertFalse(f.main.isGridEditMode)
        assertEquals(listOf(false, true), f.grid.saves.map { it.second })
        assertEquals(4, f.grid.lastSaved(isLandscape = false)?.single()?.row)
        assertEquals(1, f.layoutSaves)
    }

    @Test
    fun `saving with an onboarding task pending leaves the layout step to the task`() = runTest {
        val f = fixture()
        f.holder.updateRaw {
            it.copy(main = it.main.copy(onboarding = it.main.onboarding.copy(pendingTask = OnboardingTask.ADD_CLOCK)))
        }

        f.area.edit.saveGridEditMode()

        assertEquals(0, f.layoutSaves)
        assertEquals(2, f.grid.saves.size)
    }

    @Test
    fun `closing add component forgets the group it was adding to, unless a widget group is being added`() =
        runTest {
            val f = fixture()
            f.area.scrollViews.openAddContainerForParent("scroll")
            assertTrue(f.main.showAddContainerDialog)

            f.area.edit.setShowAddContainerDialog(false)
            assertNull(f.main.targetParentContainerId)

            f.area.scrollViews.openAddContainerForParent("scroll")
            f.holder.updateRaw { it.copy(widgets = it.widgets.copy(isAddingWidgetGroup = true)) }
            f.area.edit.setShowAddContainerDialog(false)
            assertEquals("scroll", f.main.targetParentContainerId)
        }

    @Test
    fun `the item sheet and the grid error open and close`() = runTest {
        val f = fixture()
        f.holder.updateRaw { it.copy(main = it.main.copy(gridErrorMessage = TextResource.fromString("full"))) }

        f.area.edit.setEditingGridItem(clock)
        f.area.edit.dismissGridError()

        assertEquals(clock, f.main.editingGridItem)
        assertNull(f.main.gridErrorMessage)
    }
}
