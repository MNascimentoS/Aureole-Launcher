package dev.mnascimentos.aureole.composable.dialogs.model

import dev.mnascimentos.aureole.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FolderFormCloseTest {

    private val placeholder = "New folder"
    private val empty = FolderFormDraft(name = "")

    @Test
    fun `a new folder is made on close only when it holds an app or a widget`() {
        assertFalse(empty.savesOnClose(empty, placeholder, isEditing = false))
        assertFalse(empty.copy(name = "Bank", color = null).savesOnClose(empty, placeholder, isEditing = false))
        assertTrue(empty.copy(appPackageNames = listOf("a")).savesOnClose(empty, placeholder, isEditing = false))
        assertTrue(empty.copy(widgetIds = listOf(7)).savesOnClose(empty, placeholder, isEditing = false))
    }

    @Test
    fun `a saved folder saves on close only when something changed`() {
        val initial = FolderFormDraft(name = "Tools", icon = "build", appPackageNames = listOf("a"))

        assertFalse(initial.savesOnClose(initial, placeholder, isEditing = true))
        assertTrue(initial.copy(name = "Work").savesOnClose(initial, placeholder, isEditing = true))
        assertTrue(initial.copy(appPackageNames = emptyList()).savesOnClose(initial, placeholder, isEditing = true))
        // The widgets of a saved folder are written as they are picked, so they do not count here.
        assertFalse(initial.copy(widgetIds = listOf(3)).savesOnClose(initial, placeholder, isEditing = true))
    }

    @Test
    fun `holds something with apps or widgets`() {
        assertFalse(empty.holdsSomething())
        assertTrue(empty.copy(appPackageNames = listOf("a")).holdsSomething())
        assertTrue(empty.copy(widgetIds = listOf(1)).holdsSomething())
    }

    @Test
    fun `the icon line names the icon from its key`() {
        assertEquals("Folder", folderIconDisplayName("folder"))
        assertEquals("Account balance", folderIconDisplayName("account_balance"))
        // Quick button keys drop their prefix, old keys resolve first.
        assertEquals("Star", folderIconDisplayName("action_star"))
        assertEquals("Star", folderIconDisplayName("STAR"))
        assertEquals("Unknown key", folderIconDisplayName("unknown_key"))
    }

    @Test
    fun `the page of icons has its own title`() {
        assertEquals(
            R.string.home_folder_icon,
            folderFormTitleRes(FolderFormMode.ALL_ICONS, isEditing = true)
        )
    }
}
