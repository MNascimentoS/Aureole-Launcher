package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.fakes.GridAreaFixture
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Items added to and taken off the grid on the plain JVM, with what they ask of the other areas. */
@OptIn(ExperimentalCoroutinesApi::class)
class GridItemLogicTest {

    private fun TestScope.fixture() = GridAreaFixture(backgroundScope, StandardTestDispatcher(testScheduler))

    private val filler = LauncherItemState(id = "filler", type = LauncherItemType.APPS_LIST, colSpan = 20, rowSpan = 30)

    @Test
    fun `a new item takes a free slot and enters the edit, keeping the layout to restore`() = runTest {
        val f = fixture()

        val id = f.area.items.addGridItem(GridItemSpec(LauncherItemType.APPS_LIST))

        assertEquals(id, f.main.gridItems.single().id)
        assertTrue(f.main.isGridEditMode)
        assertEquals(emptyList<LauncherItemState>(), f.main.cachedGridItems)
        assertTrue(f.grid.saves.isEmpty())
    }

    @Test
    fun `a new clock gets its own config and a new group opens its editor`() = runTest {
        val f = fixture()

        val clockId = f.area.items.addGridItem(GridItemSpec(LauncherItemType.CLOCK))
        val groupId = f.area.items.addGridItem(GridItemSpec(LauncherItemType.SHORTCUTS_CONTAINER))

        assertEquals(listOf(clockId), f.links.newClocks)
        assertEquals(listOf(groupId), f.links.openedEditors)
    }

    @Test
    fun `a full grid adds nothing and says there is no room`() = runTest {
        val f = fixture()
        f.withLayout(filler)

        val id = f.area.items.addGridItem(GridItemSpec(LauncherItemType.CLOCK))

        assertNull(id)
        assertEquals(listOf(filler), f.main.gridItems)
        assertEquals(TextResource.fromResId(R.string.home_grid_no_space_error), f.snackbar?.message)
        assertTrue(f.links.newClocks.isEmpty())
    }

    @Test
    fun `with a scrolling group being filled the new item becomes its child`() = runTest {
        val f = fixture()
        f.withLayout(LauncherItemState(id = "scroll", type = LauncherItemType.SCROLL_VIEW, colSpan = 4, rowSpan = 2))
        f.area.scrollViews.openAddContainerForParent("scroll")

        val id = f.area.items.addGridItem(GridItemSpec(LauncherItemType.APPS_LIST))

        assertEquals(listOf(id), f.main.gridItems.single().safeChildren.map { it.id })
        assertNull(f.main.targetParentContainerId)
    }

    @Test
    fun `deleting an item outside the edit saves the layout and closes its sheet`() = runTest {
        val f = fixture()
        f.withLayout(filler)
        f.area.edit.setEditingGridItem(filler)

        f.area.items.deleteGridItem("filler")

        assertTrue(f.main.gridItems.isEmpty())
        assertNull(f.main.editingGridItem)
        assertEquals(emptyList<LauncherItemState>(), f.grid.lastSaved(isLandscape = false))
    }

    @Test
    fun `removing a list drops its favorites, holds the widgets and undo brings everything back`() = runTest {
        val f = fixture()
        f.withLayout(filler)
        f.links.containerWidgets = listOf(1)
        f.links.groupWidgets = listOf(2)

        f.area.items.removeGridItemWithUndo("filler")

        assertTrue(f.main.gridItems.isEmpty())
        assertEquals(listOf("filler"), f.links.droppedLists)
        assertEquals(listOf(listOf(filler)), f.links.droppedItems)
        assertEquals(
            TextResource.fromResId(R.string.home_undo_component_removed) to listOf(1, 2),
            f.links.heldForUndo.single()
        )

        f.links.widgetUndos.last().invoke()

        assertEquals(listOf(filler), f.main.gridItems)
        assertEquals(listOf("favorites:filler", "containers", "widgets"), f.links.restored)
    }

    @Test
    fun `removing a clock drops its config after the delete`() = runTest {
        val f = fixture()
        f.withLayout(LauncherItemState(id = "clock", type = LauncherItemType.CLOCK, colSpan = 2, rowSpan = 2))

        f.area.items.removeGridItemWithUndo("clock")

        assertEquals(listOf("clock"), f.links.droppedClocks)
        assertTrue(f.links.droppedLists.isEmpty())
    }

    @Test
    fun `removing an id not on the grid offers nothing`() = runTest {
        val f = fixture()

        f.area.items.removeGridItemWithUndo("missing")

        assertTrue(f.links.heldForUndo.isEmpty())
    }

    @Test
    fun `an item already back on the grid is not added twice`() = runTest {
        val f = fixture()
        f.withLayout(filler)

        f.area.items.restoreGridItem(filler)

        assertEquals(listOf(filler), f.main.gridItems)
        assertTrue(f.grid.saves.isEmpty())
        assertNotNull(f.main.gridItems.single())
    }
}
