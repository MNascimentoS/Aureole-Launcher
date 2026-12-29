package dev.mnascimentos.aureole.feature.home.components.containers.model

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DroppedContainersTest {

    private val tools = AppFolder(id = "tools", panelId = "group", name = "Tools", widgetIds = listOf(1, 2))
    private val games = AppFolder(id = "games", panelId = "other", name = "Games", widgetIds = listOf(3))
    private val loose = AppFolder(id = "loose", panelId = null, name = "Loose", widgetIds = listOf(4))

    @Test
    fun `the widgets of the folders of the erased group go with it, and only theirs`() {
        val state = MainUiState(folders = listOf(tools, games, loose))

        assertEquals(listOf(1, 2), state.widgetIdsOfGroups(listOf("group")))
        assertEquals(listOf(1, 2, 3), state.widgetIdsOfGroups(listOf("group", "other")))
    }

    @Test
    fun `a folder the group holds counts too, each widget once`() {
        val inGroup = AppFolder(id = "notes", panelId = "group", name = "Notes", widgetIds = listOf(2, 5))
        val state = MainUiState(
            folders = listOf(tools),
            containers = mapOf("group" to ContainerModel(id = "group", folders = listOf(tools, inGroup)))
        )

        assertEquals(listOf(1, 2, 5), state.widgetIdsOfGroups(listOf("group")))
    }

    @Test
    fun `no group or a group without widgets lets nothing go`() {
        val state = MainUiState(folders = listOf(tools.copy(widgetIds = emptyList()), loose))

        assertTrue(state.widgetIdsOfGroups(emptyList()).isEmpty())
        assertTrue(state.widgetIdsOfGroups(listOf("group")).isEmpty())
        assertTrue(DroppedContainers().widgetIds.isEmpty())
    }
}
