package dev.mnascimentos.aureole.feature.home.components.containers.model

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormDraft
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormMode
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.ContainerItemEntity
import dev.mnascimentos.aureole.core.data.model.ContainerItemType
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pure rules of the group sheet. */
class GroupSheetModelsTest {

    @Test
    fun `the alignment labels should follow the position of the group`() {
        assertEquals(
            R.string.home_container_group_align_top,
            alignmentLabelRes(GroupAlignment.START, isLyingDown = false)
        )
        assertEquals(
            R.string.home_container_group_align_bottom,
            alignmentLabelRes(GroupAlignment.END, isLyingDown = false)
        )
        assertEquals(
            R.string.home_container_group_align_left,
            alignmentLabelRes(GroupAlignment.START, isLyingDown = true)
        )
        assertEquals(
            R.string.home_container_group_align_right,
            alignmentLabelRes(GroupAlignment.END, isLyingDown = true)
        )
        assertEquals(
            R.string.home_container_group_align_center,
            alignmentLabelRes(GroupAlignment.CENTER, isLyingDown = true)
        )
    }

    @Test
    fun `an old spread alignment should keep its value with no option marked`() {
        assertEquals(0, alignmentIndexOf("Top"))
        assertEquals(2, alignmentIndexOf("Bottom"))
        assertEquals(-1, alignmentIndexOf("Space Between"))
        assertEquals(-1, alignmentIndexOf("Space Evenly"))
    }

    @Test
    fun `the orientation should read and write standing and lying down`() {
        assertTrue(isLyingDown("Horizontal"))
        assertFalse(isLyingDown("Vertical"))
        assertEquals("Horizontal", orientationOf(isLyingDown = true))
        assertEquals("Vertical", orientationOf(isLyingDown = false))
    }

    @Test
    fun `the preview should show three slots in an empty group and one after the items`() {
        assertEquals(3, addSlotCountFor(0))
        assertEquals(1, addSlotCountFor(4))
    }

    @Test
    fun `a new folder should need two apps or more`() {
        assertFalse(canCreateFolder(0))
        assertFalse(canCreateFolder(1))
        assertTrue(canCreateFolder(2))
        assertEquals(listOf(2, 1, 0, 0), listOf(0, 1, 2, 5).map { appsMissingForFolder(it) })
        assertEquals(listOf("a", "b"), toggledSelection(listOf("a"), "b"))
        assertEquals(listOf("b"), toggledSelection(listOf("a", "b"), "a"))
    }

    @Test
    fun `closing the sheet should pick the snackbar for what happened`() {
        val before = ContainerModel(id = "p")
        val withItem = before.copy(items = listOf(item()))

        assertEquals(GroupCloseOutcome.Unchanged, groupCloseOutcome(before, before, isNew = false))
        assertEquals(GroupCloseOutcome.Updated(before), groupCloseOutcome(before, withItem, isNew = false))
        assertEquals(GroupCloseOutcome.Added, groupCloseOutcome(before, withItem, isNew = true))
        assertEquals(GroupCloseOutcome.DiscardedEmpty, groupCloseOutcome(before, before, isNew = true))
        assertEquals(GroupCloseOutcome.Unchanged, groupCloseOutcome(null, withItem, isNew = false))
    }

    @Test
    fun `back from a page should return to the tab it came from`() {
        val nav = GroupSheetNav()
        nav.selectTab(GroupTab.APPEARANCE)
        nav.open(GroupSheetPage.Color(GroupColorTarget.BACKGROUND))

        assertTrue(nav.isOnPage)
        assertTrue(nav.back())
        assertEquals(GroupSheetPage.Tabs, nav.page)
        assertEquals(GroupTab.APPEARANCE, nav.tab)
        assertFalse(nav.back())
    }

    @Test
    fun `opening New folder should start an empty draft on the Apps tab`() {
        val nav = GroupSheetNav()
        nav.open(GroupSheetPage.NewFolder)
        nav.editFolderDraft(FolderFormDraft(name = "Work", appPackageNames = listOf("a")))
        nav.selectFolderTab(FolderSheetTab.LOOK)
        nav.back()

        nav.open(GroupSheetPage.NewFolder)

        // A group with grid folders on (the default) starts the folder previewing its apps and opening expanded.
        assertEquals(FolderFormDraft(name = "", displayAsGrid = true), nav.folderDraft)
        assertEquals(FolderSheetTab.APPS, nav.folderTab)
        assertTrue(nav.isOnFolderPage)
    }

    @Test
    fun `opening a folder of the group should start from its apps and look`() {
        val nav = GroupSheetNav()
        nav.openFolder(AppFolder(id = "f", name = "Work", icon = "work", appPackageNames = listOf("a", "b")))

        assertEquals(listOf("a", "b"), nav.folderDraft.appPackageNames)
        assertEquals(FolderSheetTab.APPS, nav.folderTab)
        assertTrue(nav.isOnFolderPage)
    }

    @Test
    fun `picking the Look tab always opens on the form`() {
        val nav = GroupSheetNav()
        nav.openFolder(AppFolder(id = "f", name = "Work"))
        nav.folderMode = FolderFormMode.ALL_ICONS

        nav.selectFolderTab(FolderSheetTab.LOOK)

        assertEquals(FolderFormMode.FORM, nav.folderMode)
        assertEquals(FolderSheetTab.LOOK, nav.folderTab)
    }

    @Test
    fun `back from the icon grid of a folder should return to its form first`() {
        val nav = GroupSheetNav()
        nav.openFolder(AppFolder(id = "f", name = "Work"))
        nav.folderMode = FolderFormMode.ALL_ICONS

        assertTrue(nav.back())
        assertEquals(GroupSheetPage.FolderEditor("f"), nav.page)
        assertEquals(FolderFormMode.FORM, nav.folderMode)
        assertTrue(nav.back())
        assertEquals(GroupSheetPage.Tabs, nav.page)
    }

    private fun item() = ContainerItemEntity(
        id = "i",
        panelId = "p",
        itemType = ContainerItemType.APP,
        packageName = "pkg",
        orderIndex = 0
    )
}
