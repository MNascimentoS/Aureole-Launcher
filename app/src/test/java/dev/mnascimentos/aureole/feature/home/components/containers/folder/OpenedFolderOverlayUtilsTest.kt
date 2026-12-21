package dev.mnascimentos.aureole.feature.home.components.containers.folder

import dev.mnascimentos.aureole.core.data.model.AppFolder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenedFolderOverlayUtilsTest {

    @Test
    fun `a folder opens as a grid or a list by its own choice, whatever its group says`() {
        assertTrue(OpenedFolderOverlayUtils.isGridFolderMode(AppFolder(id = "f1", name = "F1", displayAsGrid = true)))
        val inGroup = AppFolder(id = "f2", name = "F2", panelId = "p1", displayAsGrid = false)
        assertFalse(OpenedFolderOverlayUtils.isGridFolderMode(inGroup))
    }

    @Test
    fun `a folder that shows its icon opens as a list every time, even in a group that had the grid on`() {
        val list = AppFolder(id = "f1", name = "Streaming", panelId = "p1", displayAsGrid = false)
        val grid = AppFolder(id = "f2", name = "Games", panelId = "p1", displayAsGrid = true)

        val opened = OpenedFolderOverlayUtils.folderToOpen(listOf(list, grid), "f1")

        assertEquals(list, opened)
        assertFalse(OpenedFolderOverlayUtils.isGridFolderMode(opened ?: grid))
        assertEquals(grid, OpenedFolderOverlayUtils.folderToOpen(listOf(list, grid), "f2"))
        assertNull(OpenedFolderOverlayUtils.folderToOpen(listOf(list), "gone"))
    }
}
