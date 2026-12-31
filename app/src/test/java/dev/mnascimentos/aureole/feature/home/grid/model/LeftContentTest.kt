package dev.mnascimentos.aureole.feature.home.grid.model

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.repository.HomeChange
import dev.mnascimentos.aureole.core.data.repository.layoutChange
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** What an item that leaves the home takes with it, and when it is still in use. */
class LeftContentTest {

    private val group = LauncherItemState(id = "group", type = LauncherItemType.SHORTCUTS_CONTAINER)
    private val list = LauncherItemState(id = "list", type = LauncherItemType.APPS_LIST)
    private val model = ContainerModel(
        id = "group",
        folders = listOf(AppFolder(id = "f", name = "F", panelId = "group", widgetIds = listOf(7)))
    )
    private val groups = GroupsUiState(
        containers = mapOf("group" to model),
        containerFavorites = mapOf("list" to listOf("a"))
    )

    private fun leftBy(main: MainUiState, vararg taken: LauncherItemState) =
        HomeAreas(main = main, groups = groups).contentLeftBy(taken.toList())

    @Test
    fun `an item gone from both layouts leaves its content, also from inside a scrolling group`() {
        val scroll = LauncherItemState(id = "s", type = LauncherItemType.SCROLL_VIEW, children = listOf(group, list))

        val left = leftBy(MainUiState(), scroll)

        assertEquals(listOf(model), left.groups)
        assertEquals(mapOf("list" to listOf("a")), left.favorites)
        assertEquals(listOf(7), left.widgetIds)
    }

    @Test
    fun `an item still on the other layout keeps its content`() {
        assertEquals(LeftContent(), leftBy(MainUiState(landscapeGridItems = listOf(group, list)), group, list))
    }

    @Test
    fun `an item on the layout an edit goes back to keeps its content`() {
        val editing = MainUiState(isGridEditMode = true, cachedPortraitGridItems = listOf(group, list))

        assertEquals(LeftContent(), leftBy(editing, group, list))
        assertTrue(editing.layoutToSave().isEmpty)
    }

    @Test
    fun `the content goes and comes back in the same change as the layout`() {
        val left = leftBy(MainUiState(), group, list)
        val layout = layoutChange(emptyList(), isLandscape = true)

        assertEquals(
            HomeChange(landscape = emptyList(), deletedGroups = listOf("group"), deletedFavorites = listOf("list")),
            left.erasedWith(layout)
        )
        assertEquals(listOf(model), left.restoredWith(layout).restoredGroups)
        assertEquals(mapOf("list" to listOf("a")), left.restoredWith(layout).savedFavorites)
    }
}
