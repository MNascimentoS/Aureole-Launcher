package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import android.content.ComponentName
import android.graphics.drawable.ColorDrawable
import dev.mnascimentos.aureole.composable.dialogs.model.initialFolderDraft
import dev.mnascimentos.aureole.composable.dialogs.model.isChangedFrom
import dev.mnascimentos.aureole.composable.dialogs.model.toDetails
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FolderSheetModelsTest {

    private fun app(label: String) = AppInfo(
        label = label,
        packageName = "pkg.${label.lowercase()}",
        componentName = ComponentName("pkg.${label.lowercase()}", "Main"),
        icon = ColorDrawable()
    )

    @Test
    fun `Edit folder opens on Look, every other way in on Apps`() {
        assertEquals(FolderSheetTab.LOOK, folderSheetTabFor(isEditingLook = true, isEditingItems = false))
        assertEquals(FolderSheetTab.APPS, folderSheetTabFor(isEditingLook = false, isEditingItems = true))
        assertEquals(FolderSheetTab.APPS, folderSheetTabFor(isEditingLook = true, isEditingItems = true))
        assertEquals(FolderSheetTab.APPS, folderSheetTabFor(isEditingLook = false, isEditingItems = false))
    }

    @Test
    fun `the picker marks, reorders and finds the apps of the folder`() {
        val apps = listOf(app("Gallery"), app("Camera"), app("Camcorder"))
        val picker = FolderSheetPicker(apps, mutableListOf("pkg.gallery"))

        picker.toggle("pkg.camera")
        assertEquals(listOf("pkg.gallery", "pkg.camera"), picker.selected)
        assertEquals(listOf("Gallery", "Camera"), picker.trayApps.map { it.label })

        picker.move(0, 1)
        assertEquals(listOf("pkg.camera", "pkg.gallery"), picker.selected)

        assertFalse(picker.isSearching)
        picker.query = "camc"
        assertFalse(picker.isSearching)
        picker.debouncedQuery = "camc"
        assertTrue(picker.isSearching)
        assertEquals("Camcorder", picker.searchResults.first().label)

        picker.toggleBestMatch()
        assertTrue("pkg.camcorder" in picker.selected)
        assertEquals(listOf("Camcorder", "Camera", "Gallery"), picker.gridApps.map { it.label })
        assertEquals(picker.selected, picker.bodyParams(isLeftHanded = true).selectedPackages)
    }

    @Test
    fun `a new folder opens as its group asks, expanded outside a group or for an unknown one`() {
        val groups = mapOf(
            "grid" to ContainerModel(id = "grid", isGridFolderEnabled = true),
            "list" to ContainerModel(id = "list", isGridFolderEnabled = false)
        )
        assertTrue(MainUiState(containers = groups, targetPanelIdForFolder = "grid").newFolderOpensExpanded())
        assertFalse(MainUiState(containers = groups, targetPanelIdForFolder = "list").newFolderOpensExpanded())
        assertTrue(MainUiState(containers = groups, targetPanelIdForFolder = "gone").newFolderOpensExpanded())
        assertTrue(MainUiState(containers = groups).newFolderOpensExpanded())
    }

    @Test
    fun `the draft keeps how the folder opens apart from how it looks closed`() {
        val folder = AppFolder(id = "f", name = "Tools", displayAsGrid = true, opensExpanded = false)
        val draft = initialFolderDraft(folder)
        assertFalse(draft.opensExpanded)
        assertEquals(true, draft.displayAsGrid)
        assertEquals(false, draft.toDetails("New folder").opensExpanded)
        assertFalse(initialFolderDraft(null, newFolderOpensExpanded = false).opensExpanded)
        assertTrue(draft.copy(opensExpanded = true).isChangedFrom(draft, "New folder"))
    }
}
