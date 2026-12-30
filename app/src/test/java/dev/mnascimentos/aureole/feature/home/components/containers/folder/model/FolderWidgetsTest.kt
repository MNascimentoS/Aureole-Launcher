package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FolderWidgetsTest {

    private val folder = AppFolder(id = "f", panelId = "p", name = "Tools", widgetIds = listOf(1, 2))

    @Test
    fun `a widget added goes last, and only once`() {
        assertEquals(listOf(1, 2, 3), folder.withWidget(3).widgetIds)
        assertEquals(listOf(1, 2), folder.withWidget(2).widgetIds)
    }

    @Test
    fun `a widget taken out leaves the others in order`() {
        assertEquals(listOf(2), folder.withoutWidget(1).widgetIds)
        assertEquals(listOf(1, 2), folder.withoutWidget(9).widgetIds)
    }

    @Test
    fun `only folders of a group take widgets`() {
        assertTrue(folder.canHoldWidgets)
        assertFalse(folder.copy(panelId = null).canHoldWidgets)
    }

    @Test
    fun `opening the widget picker for a folder points the next widget at it, not at a group`() {
        val state = WidgetsUiState(isAddingWidgetGroup = true, targetWidgetStackId = "stack").pickingWidgetFor("f")

        assertEquals("f", state.targetWidgetFolderId)
        assertTrue(state.showWidgetPicker)
        assertFalse(state.isAddingWidgetGroup)
        assertNull(state.targetWidgetStackId)
    }

    @Test
    fun `closing the picker with nothing picked stops the folder from waiting`() {
        val closed = WidgetsUiState().pickingWidgetFor("f").afterWidgetPickerClosed()

        assertFalse(closed.showWidgetPicker)
        assertNull(closed.targetWidgetFolderId)
    }

    @Test
    fun `closing the picker while a widget is being bound keeps the folder`() {
        val closed = WidgetsUiState().pickingWidgetFor("f").copy(pendingWidgetId = 42).afterWidgetPickerClosed()

        assertFalse(closed.showWidgetPicker)
        assertEquals("f", closed.targetWidgetFolderId)
    }

    @Test
    fun `widgets to release are queued once and leave the queue when the host deleted them`() {
        val queued = WidgetsUiState().releasingWidgets(listOf(1, 2)).releasingWidgets(listOf(2, 3))
        assertEquals(listOf(1, 2, 3), queued.widgetIdsToRelease)
        assertEquals(queued, queued.releasingWidgets(emptyList()))

        assertEquals(listOf(3), queued.widgetsReleased(listOf(1, 2)).widgetIdsToRelease)
    }

    @Test
    fun `a widget picked for the folder being created waits in its draft, once`() {
        val state = WidgetsUiState().withNewFolderWidget(4).withNewFolderWidget(5).withNewFolderWidget(4)

        assertEquals(listOf(4, 5), state.newFolderWidgets())
        assertEquals(emptyList<Int>(), state.widgetIdsToRelease)
    }

    @Test
    fun `the x of a draft widget lets it go at once`() {
        val state = WidgetsUiState(newFolderWidgetIds = listOf(4, 5)).withoutNewFolderWidget(4)

        assertEquals(listOf(5), state.newFolderWidgets())
        assertEquals(listOf(4), state.widgetIdsToRelease)
        assertEquals(state, state.withoutNewFolderWidget(9))
    }

    @Test
    fun `Create takes the draft widgets without letting them go`() {
        val state = WidgetsUiState(newFolderWidgetIds = listOf(4, 5)).newFolderWidgetsTaken(listOf(4, 5))

        assertEquals(emptyList<Int>(), state.newFolderWidgets())
        assertEquals(emptyList<Int>(), state.widgetIdsToRelease)
    }

    @Test
    fun `closing without Create lets every draft widget go`() {
        val state = WidgetsUiState(newFolderWidgetIds = listOf(4, 5)).discardingNewFolderWidgets()

        assertEquals(emptyList<Int>(), state.newFolderWidgets())
        assertEquals(listOf(4, 5), state.widgetIdsToRelease)
        assertEquals(WidgetsUiState(), WidgetsUiState().discardingNewFolderWidgets())
    }

    private fun WidgetsUiState.newFolderWidgets() = newFolderWidgetIds
}
