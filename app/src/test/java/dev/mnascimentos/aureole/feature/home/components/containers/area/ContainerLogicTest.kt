package dev.mnascimentos.aureole.feature.home.components.containers.area

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.ContainerItemEntity
import dev.mnascimentos.aureole.core.data.model.ContainerItemType
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.fakes.GroupsAreaFixture
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The app groups on the plain JVM: what loading, the editor, discarding and erasing a group leave on screen, what
 * they save and the offers they make, with fakes in place of the database and the other areas.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ContainerLogicTest {

    private fun TestScope.fixture() = GroupsAreaFixture(backgroundScope)

    private fun app(pkg: String) = ContainerItemEntity(
        id = "item_$pkg",
        panelId = PANEL,
        itemType = ContainerItemType.APP,
        packageName = pkg
    )

    private fun GroupsAreaFixture.withSavedGroup(model: ContainerModel) {
        containers.containers[model.id] = model
        holder.updateGroupsState { it.copy(containers = it.containers + (model.id to model)) }
    }

    @Test
    fun `loading creates the groups on the grid that were never saved, with the settings`() = runTest {
        val f = fixture()
        f.containers.containers["saved"] = ContainerModel(id = "saved")
        f.holder.updateAreas {
            val grid = listOf(
                LauncherItemState(id = "saved", type = LauncherItemType.SHORTCUTS_CONTAINER),
                LauncherItemState(id = PANEL, type = LauncherItemType.SHORTCUTS_CONTAINER)
            )
            it.copy(main = it.main.copy(gridItems = grid))
        }

        f.area.state.loadContainers()
        runCurrent()

        assertEquals(setOf("saved", PANEL), f.groups.containers.keys)
        assertEquals("Center", f.containers.containers.getValue(PANEL).position)
        assertTrue(f.containers.containers.getValue(PANEL).isExpandCell)
    }

    @Test
    fun `opening the editor reads the group again and marks it as the one edited`() = runTest {
        val f = fixture()
        f.containers.containers[PANEL] = ContainerModel(id = PANEL, title = "Saved")

        f.area.containers.openEditContainerDialog(PANEL)
        runCurrent()

        assertEquals(PANEL, f.groups.editingContainerId)
        assertTrue(f.groups.isEditContainerDialogVisible)
        assertEquals("Saved", f.groups.containers.getValue(PANEL).title)
        assertFalse(f.groups.editingContainerIsNew)
    }

    @Test
    fun `saving a changed group closes the editor and its undo saves it back as it was`() = runTest {
        val f = fixture()
        val before = ContainerModel(id = PANEL, title = "Before")
        f.withSavedGroup(before)
        f.area.containers.openEditContainerDialog(PANEL)
        runCurrent()

        f.area.containers.saveContainerModel(before.copy(title = "After"))
        runCurrent()

        assertEquals("After", f.containers.containers.getValue(PANEL).title)
        assertFalse(f.groups.isEditContainerDialogVisible)
        assertEquals(listOf(false), f.links.containerTasks)
        assertEquals(TextResource.fromResId(R.string.home_container_saved), f.undo.offers.single().first)

        f.undo.undoLast()
        runCurrent()
        assertEquals("Before", f.containers.containers.getValue(PANEL).title)
        assertEquals("Before", f.groups.containers.getValue(PANEL).title)
    }

    @Test
    fun `a group saved unchanged offers nothing`() = runTest {
        val f = fixture()
        val model = ContainerModel(id = PANEL)
        f.withSavedGroup(model)

        f.area.containers.saveContainerModel(model)
        runCurrent()

        assertTrue(f.undo.offers.isEmpty())
    }

    @Test
    fun `a new group closed with items says it was added and its undo takes it off the home`() = runTest {
        val f = fixture()
        f.area.containers.openNewContainerEditor(PANEL)
        runCurrent()
        assertTrue(f.groups.editingContainerIsNew)

        f.area.containers.saveContainerModel(ContainerModel(id = PANEL, items = listOf(app("a"))))
        runCurrent()
        assertEquals(TextResource.fromResId(R.string.home_container_added), f.undo.offers.single().first)
        assertEquals(listOf(true), f.links.containerTasks)

        f.undo.undoLast()
        runCurrent()
        assertEquals(listOf(PANEL), f.links.deletedGridItems)
        assertFalse(PANEL in f.containers.containers)
    }

    @Test
    fun `a new group closed empty leaves the home and says it was not added`() = runTest {
        val f = fixture()
        val item = LauncherItemState(id = PANEL, type = LauncherItemType.SHORTCUTS_CONTAINER)
        f.holder.updateAreas { it.copy(main = it.main.copy(gridItems = listOf(item))) }
        f.area.containers.openNewContainerEditor(PANEL)
        runCurrent()

        f.area.containers.saveContainerModel(ContainerModel(id = PANEL))
        runCurrent()

        assertEquals(listOf(PANEL), f.links.deletedGridItems)
        assertEquals(listOf(item), f.links.notAdded)
        assertFalse(PANEL in f.containers.containers)
        assertTrue(f.links.containerTasks.isEmpty())
        assertTrue(f.undo.offers.isEmpty())
    }

    @Test
    fun `a refused save puts the groups back and offers Try again`() = runTest {
        val f = fixture()
        val before = ContainerModel(id = PANEL, title = "Before")
        f.withSavedGroup(before)
        f.containers.failWrites = true

        f.area.containers.saveContainerModel(before.copy(title = "After"))
        runCurrent()

        assertEquals("Before", f.groups.containers.getValue(PANEL).title)
        assertEquals(TextResource.fromResId(R.string.home_save_retry), f.snackbar?.actionLabel)
        assertTrue(f.undo.offers.isEmpty())
    }

    @Test
    fun `removing an app saves the group without it`() = runTest {
        val f = fixture()
        f.withSavedGroup(
            ContainerModel(id = PANEL, items = listOf(app("a"), app("b")), appPackageNames = listOf("a", "b"))
        )

        f.area.containers.removeAppFromContainer(PANEL, "a")
        runCurrent()

        val saved = f.containers.containers.getValue(PANEL)
        assertEquals(listOf("b"), saved.items.map { it.packageName })
        assertEquals(listOf("b"), saved.appPackageNames)
    }

    @Test
    fun `erasing a group erases its folders, lets their widgets go and closes the editor`() = runTest {
        val f = fixture()
        f.withSavedGroup(ContainerModel(id = PANEL))
        f.folders.folders += AppFolder(id = "f", name = "F", panelId = PANEL, widgetIds = listOf(9))
        f.holder.updateGroupsState { it.copy(folders = f.folders.folders.toList()) }
        f.area.containers.openEditContainerDialog(PANEL)
        runCurrent()

        f.area.drops.deleteContainerInstance(PANEL)
        runCurrent()

        assertEquals(listOf(9), f.links.released)
        assertTrue(f.groups.containers.isEmpty())
        assertTrue(f.groups.folders.isEmpty())
        assertFalse(f.groups.isEditContainerDialogVisible)
        assertNull(f.groups.editingContainerId)
    }

    @Test
    fun `a group taken off both layouts is erased and its restore saves it back`() = runTest {
        val f = fixture()
        val model = ContainerModel(id = PANEL, title = "Kept")
        f.withSavedGroup(model)
        val item = LauncherItemState(id = PANEL, type = LauncherItemType.SHORTCUTS_CONTAINER)

        val dropped = f.area.drops.dropContainers(listOf(item))
        runCurrent()
        assertEquals(listOf(PANEL), f.containers.deleted)
        assertTrue(f.groups.containers.isEmpty())

        dropped.restore()
        runCurrent()
        assertEquals("Kept", f.groups.containers.getValue(PANEL).title)
    }

    @Test
    fun `a group still on the grid or removed during the grid edit is left alone`() = runTest {
        val f = fixture()
        f.withSavedGroup(ContainerModel(id = PANEL))
        val item = LauncherItemState(id = PANEL, type = LauncherItemType.SHORTCUTS_CONTAINER)
        f.holder.updateAreas { it.copy(main = it.main.copy(landscapeGridItems = listOf(item))) }

        assertTrue(f.area.drops.dropContainers(listOf(item)).widgetIds.isEmpty())

        f.holder.updateAreas { it.copy(main = it.main.copy(landscapeGridItems = emptyList(), isGridEditMode = true)) }
        f.area.drops.dropContainers(listOf(item))
        runCurrent()
        assertTrue(f.containers.deleted.isEmpty())
    }

    @Test
    fun `the tips seen are saved and the size of a group is kept once`() = runTest {
        val f = fixture()

        f.area.containers.markContainerTipsSeen()
        f.area.containers.recordContainerSize(PANEL, DpSize(10.dp, 20.dp))

        assertTrue(f.prefs.isContainerTipsSeen)
        assertTrue(f.groups.isContainerTipsSeen)
        assertEquals(DpSize(10.dp, 20.dp), f.groups.containerSizes[PANEL])
    }

    @Test
    fun `a group just created shows at once, empty`() = runTest {
        val f = fixture()

        f.area.state.refreshContainerInState(ContainerModel(id = PANEL))

        assertTrue(PANEL in f.groups.containers)
    }

    private companion object {
        const val PANEL = "panel"
    }
}
