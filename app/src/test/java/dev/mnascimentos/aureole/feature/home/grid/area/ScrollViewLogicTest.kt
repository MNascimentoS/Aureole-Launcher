package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.ScrollOrientation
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The scrolling groups and the items added from the widget hub on the plain JVM: children added, resized, moved and
 * taken off (on the layout and in the open sheet), and the new group that closes empty.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ScrollViewLogicTest {

    private fun TestScope.fixture() = GridAreaFixture(backgroundScope, StandardTestDispatcher(testScheduler))

    private fun child(id: String) = LauncherItemState(id = id, type = LauncherItemType.APPS_LIST)

    private fun scroll(vararg children: LauncherItemState) = LauncherItemState(
        id = SCROLL,
        type = LauncherItemType.SCROLL_VIEW,
        colSpan = 4,
        rowSpan = 2,
        children = children.toList()
    )

    private val GridAreaFixture.children get() = main.gridItems.single().safeChildren

    @Test
    fun `a child added shows on the layout and in the open sheet, and a group gets its entity`() = runTest {
        val f = fixture()
        f.withLayout(scroll())
        f.area.edit.setEditingGridItem(scroll())
        f.holder.updateRaw { it.copy(widgets = it.widgets.copy(isAddingWidgetGroup = true)) }

        f.area.scrollViews.addChildToScrollView(SCROLL, LauncherItemType.SHORTCUTS_CONTAINER, childId = "group")
        runCurrent()

        assertEquals(listOf("group"), f.children.map { it.id })
        assertEquals(listOf("group"), f.main.editingGridItem?.safeChildren?.map { it.id })
        assertTrue(f.children.single().colSpan <= MAX_CHILD_SPAN)
        assertFalse(f.holder.widgetsState.value.isAddingWidgetGroup)
        assertEquals(listOf("group"), f.links.shownContainers)
        assertEquals(HomeChange(portrait = f.main.gridItems, newGroups = listOf("group")), f.home.changes.single())
    }

    @Test
    fun `a child is resized, never below one cell`() = runTest {
        val f = fixture()
        f.withLayout(scroll(child("a")))

        f.area.scrollViews.resizeChildInScrollView(SCROLL, "a", newColSpan = 0, newRowSpan = 3)

        assertEquals(1 to 3, f.children.single().let { it.colSpan to it.rowSpan })
    }

    @Test
    fun `a child moves one place and not past the ends`() = runTest {
        val f = fixture()
        f.withLayout(scroll(child("a"), child("b")))

        f.area.scrollViews.moveChildInScrollView(SCROLL, "b", moveUp = true)
        assertEquals(listOf("b", "a"), f.children.map { it.id })

        f.area.scrollViews.moveChildInScrollView(SCROLL, "b", moveUp = true)
        f.area.scrollViews.moveChildInScrollView(SCROLL, "missing", moveUp = false)
        assertEquals(listOf("b", "a"), f.children.map { it.id })
    }

    @Test
    fun `a child taken off drops its groups and lets their widgets go`() = runTest {
        val f = fixture()
        val group = LauncherItemState(id = "a", type = LauncherItemType.SHORTCUTS_CONTAINER)
        f.withLayout(scroll(group))
        val folder = AppFolder(id = "f", name = "F", panelId = "a", widgetIds = listOf(7))
        f.holder.updateGroupsState {
            it.copy(containers = mapOf("a" to ContainerModel(id = "a", folders = listOf(folder))))
        }

        f.area.scrollViews.removeChildFromScrollView(SCROLL, "a")
        runCurrent()

        assertTrue(f.children.isEmpty())
        assertEquals(listOf("a"), f.home.changes.single().deletedGroups)
        assertEquals(listOf(7), f.links.released)
    }

    @Test
    fun `the direction changes on the layout and in the open sheet`() = runTest {
        val f = fixture()
        f.withLayout(scroll())
        f.area.edit.setEditingGridItem(scroll())

        f.area.scrollViews.updateScrollViewOrientation(SCROLL, ScrollOrientation.HORIZONTAL)

        assertEquals(ScrollOrientation.HORIZONTAL, f.main.gridItems.single().scrollOrientation)
        assertEquals(ScrollOrientation.HORIZONTAL, f.main.editingGridItem?.scrollOrientation)
    }

    @Test
    fun `a new scrolling group closed empty leaves the home and try again brings it back with its sheet`() = runTest {
        val f = fixture()
        f.area.newItems.addGridItemAndEdit(GridItemSpec(LauncherItemType.SCROLL_VIEW))
        val id = f.main.editingGridItem?.id
        assertEquals(id, f.holder.widgetsState.value.newScrollGroupId)

        f.area.newItems.closeEditGridItem()

        assertTrue(f.main.gridItems.isEmpty())
        val notice = checkNotNull(f.snackbar)
        assertEquals(TextResource.fromResId(R.string.home_group_not_added_retry), notice.actionLabel)

        f.feedback.onUndo()

        assertEquals(listOf(id), f.main.gridItems.map { it.id })
        assertEquals(id, f.main.editingGridItem?.id)
    }

    @Test
    fun `a new scrolling group that got a child stays when its sheet closes`() = runTest {
        val f = fixture()
        f.area.newItems.addGridItemAndEdit(GridItemSpec(LauncherItemType.SCROLL_VIEW))
        val id = checkNotNull(f.main.editingGridItem).id
        f.area.scrollViews.addChildToScrollView(id, LauncherItemType.APPS_LIST, childId = "a")

        f.area.newItems.closeEditGridItem()

        assertEquals(listOf(id), f.main.gridItems.map { it.id })
        assertNull(f.main.editingGridItem)
        assertNull(f.holder.widgetsState.value.newScrollGroupId)
        assertNull(f.snackbar)
    }

    @Test
    fun `a new quick button opens its settings and a group just closed empty offers try again`() = runTest {
        val f = fixture()
        val group = LauncherItemState(id = "group", type = LauncherItemType.SHORTCUTS_CONTAINER)

        f.area.newItems.addGridItemAndEdit(GridItemSpec(LauncherItemType.QUICK_BUTTON))
        assertTrue(f.main.showQuickButtonSettingsBottomSheet)

        f.area.newItems.showContainerNotAdded(group)
        f.feedback.onUndo()

        assertTrue(f.main.gridItems.any { it.id == "group" })
        assertEquals(listOf("group"), f.links.openedEditors)
    }

    private companion object {
        const val SCROLL = "scroll"
        const val MAX_CHILD_SPAN = 3
    }
}
