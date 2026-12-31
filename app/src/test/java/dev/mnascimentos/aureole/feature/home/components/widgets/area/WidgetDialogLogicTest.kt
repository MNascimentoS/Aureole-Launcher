package dev.mnascimentos.aureole.feature.home.components.widgets.area

import android.content.ComponentName
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.feature.home.components.overlays.OverlaySheetLogic
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** What opens over the home for widgets and groups, on the plain JVM: popup, resize, picker and sheets. */
class WidgetDialogLogicTest {

    private val holder = HomeAreasHolder()
    private val dialogs = WidgetDialogLogic(holder)
    private val sheets = OverlaySheetLogic(holder)

    private val widgets get() = holder.widgetsState.value
    private val groups get() = holder.groupsState.value

    @Test
    fun `the popup opens at the widget and the resize dialog takes its place`() {
        dialogs.openWidgetPopup(WIDGET, TOP)
        assertEquals(WIDGET, widgets.activeWidgetId)
        assertEquals(TOP, widgets.activeWidgetTopYPx)
        assertTrue(widgets.showWidgetPopup)

        dialogs.setShowWidgetResizeDialog(true)
        assertTrue(widgets.showWidgetResizeDialog)
        assertFalse(widgets.showWidgetPopup)

        dialogs.closeWidgetPopup()
        assertNull(widgets.activeWidgetId)
        assertEquals(0f, widgets.activeWidgetTopYPx)
        assertFalse(widgets.showWidgetResizeDialog)
    }

    @Test
    fun `closing the picker with nothing picked stops a folder from waiting for a widget`() {
        dialogs.setShowWidgetPicker(true)
        holder.updateWidgetsState { it.copy(targetWidgetFolderId = "folder") }

        dialogs.setShowWidgetPicker(false)

        assertFalse(widgets.showWidgetPicker)
        assertNull(widgets.targetWidgetFolderId)
    }

    @Test
    fun `the widget being bound, the target group and the sheet of a group are kept`() {
        dialogs.setPendingWidgetId(WIDGET)
        dialogs.setTargetWidgetStackId("group")
        dialogs.openWidgetStackBottomSheet(WIDGET, "group")

        assertEquals(WIDGET, widgets.pendingWidgetId)
        assertEquals("group", widgets.targetWidgetStackId)
        assertEquals("group", widgets.activeWidgetStackBottomSheet?.stackId)

        dialogs.closeWidgetStackBottomSheet()
        assertNull(widgets.activeWidgetStackBottomSheet)
    }

    @Test
    fun `the sheets of a group open and close`() {
        val app = AppInfo(
            label = "Alpha",
            packageName = "com.a",
            componentName = ComponentName("com.a", "MainActivity"),
            icon = ColorDrawable(Color.BLACK)
        )
        val folder = AppFolder(id = "f", name = "Work")

        sheets.openContainerAppBottomSheet(app, "panel")
        sheets.openContainerFolderBottomSheet(folder, "panel")
        sheets.openFolderAppBottomSheet(app, folder)
        assertEquals("panel", groups.activeContainerAppBottomSheet?.panelId)
        assertEquals(folder, groups.activeContainerFolderBottomSheet?.folder)
        assertEquals(app, groups.activeFolderAppBottomSheet?.app)

        sheets.closeContainerAppBottomSheet()
        sheets.closeContainerFolderBottomSheet()
        sheets.closeFolderAppBottomSheet()
        assertNull(groups.activeContainerAppBottomSheet)
        assertNull(groups.activeContainerFolderBottomSheet)
        assertNull(groups.activeFolderAppBottomSheet)
    }

    private companion object {
        const val WIDGET = 42
        const val TOP = 120f
    }
}
