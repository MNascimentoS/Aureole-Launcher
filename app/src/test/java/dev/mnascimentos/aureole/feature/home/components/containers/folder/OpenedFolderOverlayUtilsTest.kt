package dev.mnascimentos.aureole.feature.home.components.containers.folder

import dev.mnascimentos.aureole.core.data.model.AppFolder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenedFolderOverlayUtilsTest {

    @Test
    fun `a folder opens expanded or as a popup by its own choice, whatever it shows closed`() {
        val expanded = AppFolder(id = "f1", name = "F1", displayAsGrid = false, opensExpanded = true)
        assertTrue(OpenedFolderOverlayUtils.isGridFolderMode(expanded))
        val popup = AppFolder(id = "f2", name = "F2", panelId = "p1", displayAsGrid = true, opensExpanded = false)
        assertFalse(OpenedFolderOverlayUtils.isGridFolderMode(popup))
    }

    @Test
    fun `a folder set to Popup opens as a list every time, even in a group that had the grid on`() {
        val list = AppFolder(id = "f1", name = "Streaming", panelId = "p1", opensExpanded = false)
        val grid = AppFolder(id = "f2", name = "Games", panelId = "p1", opensExpanded = true)

        val opened = OpenedFolderOverlayUtils.folderToOpen(listOf(list, grid), "f1")

        assertEquals(list, opened)
        assertFalse(OpenedFolderOverlayUtils.isGridFolderMode(opened ?: grid))
        assertEquals(grid, OpenedFolderOverlayUtils.folderToOpen(listOf(list, grid), "f2"))
        assertNull(OpenedFolderOverlayUtils.folderToOpen(listOf(list), "gone"))
    }
}
