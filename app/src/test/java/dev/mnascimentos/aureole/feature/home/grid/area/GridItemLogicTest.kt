package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.repository.HomeChange
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.fakes.GridAreaFixture
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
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

    private val group = LauncherItemState(id = "group", type = LauncherItemType.SHORTCUTS_CONTAINER)
    private val list = LauncherItemState(id = "list", type = LauncherItemType.APPS_LIST)
    private val scroll = LauncherItemState(
        id = "scroll",
        type = LauncherItemType.SCROLL_VIEW,
        colSpan = 4,
        rowSpan = 2,
        children = listOf(group, list)
    )

    /** The content of [scroll]: a group with a widget in its folder and the favorites of a list. */
    private fun GridAreaFixture.withGroup() {
        val folder = AppFolder(id = "f", name = "F", panelId = "group", widgetIds = listOf(1))
        val model = ContainerModel(id = "group", folders = listOf(folder))
        containers.containers["group"] = model
        holder.updateGroupsState {
            it.copy(containers = mapOf("group" to model), containerFavorites = mapOf("list" to listOf("a")))
        }
    }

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
    fun `removing a scrolling group erases what it held in the same save and undo brings everything back`() = runTest {
        val f = fixture()
        f.withLayout(scroll)
        f.withGroup()
        f.links.groupWidgets = listOf(2)

        f.area.items.removeGridItemWithUndo("scroll")
        runCurrent()

        assertTrue(f.main.gridItems.isEmpty())
        val erase = HomeChange(
            portrait = emptyList(),
            deletedGroups = listOf("group"),
            deletedFavorites = listOf("list")
        )
        assertEquals(listOf(erase), f.home.changes)
        assertEquals(listOf("list"), f.links.forgottenLists)
        assertTrue(f.containers.containers.isEmpty())
        assertEquals(
            TextResource.fromResId(R.string.home_undo_component_removed) to listOf(1, 2),
            f.links.heldForUndo.single()
        )

        f.links.widgetUndos.last().invoke()
        runCurrent()

        assertEquals(listOf(scroll), f.main.gridItems)
        assertEquals(listOf(scroll), f.home.changes.last().portrait)
        assertEquals(setOf("group"), f.containers.containers.keys)
        assertEquals(listOf("a"), f.favorites.lists["list"])
        assertEquals(setOf("favorites:list", "widgets"), f.links.restored.toSet())
    }

    @Test
    fun `a group still on the other orientation keeps its content`() = runTest {
        val f = fixture()
        f.withLayout(scroll)
        f.withGroup()
        f.holder.updateRaw { it.copy(main = it.main.copy(landscapeGridItems = listOf(scroll))) }

        f.area.items.removeGridItemWithUndo("scroll")
        runCurrent()

        assertEquals(listOf(HomeChange(portrait = emptyList())), f.home.changes)
        assertTrue("group" in f.containers.containers)
    }

    @Test
    fun `undoing after the edit was saved brings the group back with its content`() = runTest {
        val f = fixture()
        f.withLayout(scroll)
        f.withGroup()
        f.area.edit.enterGridEditMode()
        f.area.items.removeGridItemWithUndo("scroll")
        assertTrue(f.home.changes.isEmpty())
        f.area.edit.saveGridEditMode()
        runCurrent()
        assertTrue(f.containers.containers.isEmpty())

        f.links.widgetUndos.last().invoke()
        runCurrent()

        assertEquals(listOf(scroll), f.grid.lastSaved(isLandscape = false))
        assertTrue("group" in f.containers.containers)
    }

    @Test
    fun `a refused removal keeps the group and offers to try again`() = runTest {
        val f = fixture()
        f.withLayout(scroll)
        f.withGroup()
        f.containers.failWrites = true

        f.area.items.deleteGridItem("scroll")
        runCurrent()

        assertTrue("group" in f.containers.containers)
        assertTrue(f.links.forgottenLists.isEmpty())
        assertTrue(f.links.released.isEmpty())
        assertEquals(TextResource.fromResId(R.string.home_save_retry), f.snackbar?.actionLabel)
    }

    @Test
    fun `removing a clock drops its config after the delete`() = runTest {
        val f = fixture()
        f.withLayout(LauncherItemState(id = "clock", type = LauncherItemType.CLOCK, colSpan = 2, rowSpan = 2))

        f.area.items.removeGridItemWithUndo("clock")

        assertEquals(listOf("clock"), f.links.droppedClocks)
        assertTrue(f.links.forgottenLists.isEmpty())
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
