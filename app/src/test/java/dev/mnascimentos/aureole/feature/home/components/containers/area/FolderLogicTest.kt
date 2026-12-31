package dev.mnascimentos.aureole.feature.home.components.containers.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.FolderDetails
import dev.mnascimentos.aureole.core.data.model.details
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.launch.LaunchPlace
import dev.mnascimentos.aureole.fakes.GroupsAreaFixture
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.NEW_FOLDER_DRAFT_ID
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState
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
 * The folders on the plain JVM: creating, changing, erasing and opening a folder and its widgets, what each leaves on
 * screen and saves, and the undos that put them back, with fakes in place of the database and the other areas.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FolderLogicTest {

    private fun TestScope.fixture() = GroupsAreaFixture(backgroundScope)

    private fun GroupsAreaFixture.withFolder(folder: AppFolder) {
        folders.folders += folder
        holder.updateGroupsState { it.copy(folders = folders.folders.toList()) }
    }

    private fun GroupsAreaFixture.intent(intent: FolderViewIntent) = area.folders.onFolderIntent(intent)

    @Test
    fun `a new folder in a group is saved there with its apps and widgets, then opened`() = runTest {
        val f = fixture()
        f.containers.containers[PANEL] = ContainerModel(id = PANEL)
        f.intent(FolderViewIntent.OpenCreateFolderDialog(PANEL))
        runCurrent()
        assertTrue(f.groups.isCreateFolderDialogVisible)

        f.intent(FolderViewIntent.SubmitFolderName(FolderDetails(name = "Work"), listOf("a"), listOf(5)))
        runCurrent()

        val saved = f.folders.folders.single()
        assertEquals("Work", saved.name)
        assertEquals(PANEL, saved.panelId)
        assertEquals(listOf("a"), saved.appPackageNames)
        assertEquals(listOf(5), saved.widgetIds)
        assertEquals(saved.id, f.groups.openedFolderId)
        assertFalse(f.groups.isCreateFolderDialogVisible)
        assertNull(f.groups.targetPanelIdForFolder)
    }

    @Test
    fun `a new folder outside a group is saved on its own`() = runTest {
        val f = fixture()

        f.intent(FolderViewIntent.SubmitFolderName(FolderDetails(name = "Loose")))
        runCurrent()

        assertNull(f.folders.folders.single().panelId)
        assertTrue(f.containers.containers.isEmpty())
    }

    @Test
    fun `saving a changed folder writes it and one undo puts name and apps back`() = runTest {
        val f = fixture()
        f.withFolder(AppFolder(id = FOLDER, name = "Old", appPackageNames = listOf("a")))

        f.intent(FolderViewIntent.SaveFolder(FOLDER, FolderDetails(name = "New"), listOf("a", "b")))
        runCurrent()
        assertEquals("New", f.folders.folder(FOLDER)?.name)
        assertEquals(listOf("a", "b"), f.folders.folder(FOLDER)?.appPackageNames)
        assertEquals(TextResource.fromResId(R.string.undo_folder_changed), f.undo.offers.single().first)

        f.undo.undoLast()
        runCurrent()
        assertEquals("Old", f.folders.folder(FOLDER)?.name)
        assertEquals(listOf("a"), f.folders.folder(FOLDER)?.appPackageNames)
        assertEquals("Old", f.groups.folders.single().name)
    }

    @Test
    fun `a folder saved unchanged offers nothing`() = runTest {
        val f = fixture()
        val folder = AppFolder(id = FOLDER, name = "Same", appPackageNames = listOf("a"))
        f.withFolder(folder)

        f.intent(FolderViewIntent.SaveFolder(FOLDER, folder.details(), listOf("a")))
        runCurrent()

        assertTrue(f.undo.offers.isEmpty())
    }

    @Test
    fun `an app taken out of a folder comes back to its place with the undo`() = runTest {
        val f = fixture()
        f.withFolder(AppFolder(id = FOLDER, name = "F", appPackageNames = listOf("a", "b", "c")))

        f.area.folderEdits.removeAppFromFolder(FOLDER, "b")
        runCurrent()
        assertEquals(listOf("a", "c"), f.folders.folder(FOLDER)?.appPackageNames)
        assertEquals(TextResource.fromResId(R.string.home_undo_removed_from_folder, "b"), f.undo.offers.single().first)

        f.undo.undoLast()
        runCurrent()
        assertEquals(listOf("a", "b", "c"), f.folders.folder(FOLDER)?.appPackageNames)
    }

    @Test
    fun `a folder erased closes and its undo puts it back, or lets its widgets go once the offer is gone`() =
        runTest {
            val f = fixture()
            val folder = AppFolder(id = FOLDER, name = "F", widgetIds = listOf(3))
            f.withFolder(folder)
            f.intent(FolderViewIntent.OpenFolder(FOLDER))
            runCurrent()
            assertEquals(FOLDER, f.groups.openedFolderId)

            f.intent(FolderViewIntent.DeleteFolder(FOLDER))
            runCurrent()
            assertTrue(f.folders.folders.isEmpty())
            assertNull(f.groups.openedFolderId)
            assertEquals(TextResource.fromResId(R.string.home_undo_folder_removed), f.undo.offers.single().first)

            f.undo.undoLast()
            runCurrent()
            assertEquals(listOf(folder), f.folders.folders)
            assertTrue(f.links.released.isEmpty())

            f.undo.discardLast()
            assertEquals(listOf(3), f.links.released)
        }

    @Test
    fun `an app opened from a folder launches from the folder and closes it`() = runTest {
        val f = fixture()
        f.withFolder(AppFolder(id = FOLDER, name = "F"))
        f.intent(FolderViewIntent.OpenFolder(FOLDER))
        runCurrent()

        f.intent(FolderViewIntent.LaunchApp("pkg"))
        runCurrent()

        assertEquals(LaunchPlace.Folder, f.links.launches.single().place)
        assertNull(f.groups.openedFolderId)
        assertNull(f.groups.activeFolder)
    }

    @Test
    fun `the app picker opens on the folder asked and the dialogs close`() = runTest {
        val f = fixture()
        f.withFolder(AppFolder(id = FOLDER, name = "F"))

        f.intent(FolderViewIntent.AddAppToFolder(FOLDER))
        runCurrent()
        assertTrue(f.groups.isAddAppToFolderDialogVisible)
        assertEquals(FOLDER, f.groups.activeFolder?.id)

        f.area.folderSheet.setAddAppToFolderDialogVisible(false)
        f.area.folderSheet.setRenameFolderDialogVisible(true)
        assertFalse(f.groups.isAddAppToFolderDialogVisible)
        assertTrue(f.groups.isRenameFolderDialogVisible)
    }

    @Test
    fun `a widget picked for a folder is saved as its last one`() = runTest {
        val f = fixture()
        f.withFolder(AppFolder(id = FOLDER, name = "F", widgetIds = listOf(1)))
        f.intent(FolderViewIntent.AddWidgetToFolder(FOLDER))
        runCurrent()
        assertEquals(FOLDER, f.holder.widgetsState.value.targetWidgetFolderId)

        assertTrue(f.area.folderWidgets.takeWidgetForFolder(2))
        runCurrent()

        assertEquals(listOf(1, 2), f.folders.folder(FOLDER)?.widgetIds)
        assertNull(f.holder.widgetsState.value.targetWidgetFolderId)
    }

    @Test
    fun `a widget not picked for a folder is not taken, and one for a folder gone is let go`() = runTest {
        val f = fixture()
        assertFalse(f.area.folderWidgets.takeWidgetForFolder(2))

        f.holder.updateWidgetsState { it.copy(targetWidgetFolderId = "gone") }
        assertTrue(f.area.folderWidgets.takeWidgetForFolder(2))
        runCurrent()

        assertEquals(listOf(2), f.links.released)
    }

    @Test
    fun `a widget picked for a new folder waits in the draft and can leave it`() = runTest {
        val f = fixture()
        f.holder.updateWidgetsState { it.copy(targetWidgetFolderId = NEW_FOLDER_DRAFT_ID) }

        f.area.folderWidgets.takeWidgetForFolder(4)
        assertEquals(listOf(4), f.holder.widgetsState.value.newFolderWidgetIds)

        f.intent(FolderViewIntent.RemoveFolderWidget(NEW_FOLDER_DRAFT_ID, 4))
        runCurrent()
        assertTrue(f.holder.widgetsState.value.newFolderWidgetIds.isEmpty())
    }

    @Test
    fun `a widget taken out of a folder is held for the undo, which puts it back`() = runTest {
        val f = fixture()
        f.withFolder(AppFolder(id = FOLDER, name = "F", widgetIds = listOf(1, 2)))

        f.intent(FolderViewIntent.RemoveFolderWidget(FOLDER, 1))
        runCurrent()
        assertEquals(listOf(2), f.folders.folder(FOLDER)?.widgetIds)
        assertEquals(listOf(1), f.links.heldForUndo.single().second)

        f.links.undoLastWidget()
        runCurrent()
        assertEquals(listOf(1, 2), f.folders.folder(FOLDER)?.widgetIds)
    }

    @Test
    fun `a refused folder write reloads the folders and offers Try again`() = runTest {
        val f = fixture()
        f.withFolder(AppFolder(id = FOLDER, name = "Old"))
        f.folders.failWrites = true

        f.intent(FolderViewIntent.SaveFolder(FOLDER, FolderDetails(name = "New"), emptyList()))
        runCurrent()

        assertEquals("Old", f.groups.folders.single().name)
        assertEquals(TextResource.fromResId(R.string.home_save_retry), f.snackbar?.actionLabel)
        assertTrue(f.telemetry.failures.single().first.startsWith("save_folder_"))
    }

    private companion object {
        const val PANEL = "panel"
        const val FOLDER = "folder"
    }
}
