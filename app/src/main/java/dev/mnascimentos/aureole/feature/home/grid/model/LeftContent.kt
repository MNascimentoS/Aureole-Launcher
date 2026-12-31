package dev.mnascimentos.aureole.feature.home.grid.model

import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.repository.HomeChange
import dev.mnascimentos.aureole.core.data.repository.layoutChange
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.favoritesOf
import dev.mnascimentos.aureole.feature.home.components.containers.model.widgetIdsOfGroups
import dev.mnascimentos.aureole.feature.home.components.widgets.model.gridItemIdsInUse
import dev.mnascimentos.aureole.feature.home.grid.extensions.containerIds
import dev.mnascimentos.aureole.feature.home.grid.extensions.flattenWithChildren
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/**
 * What the items that left the home leave behind, as it was: the [groups] with their folders, the [favorites] of each
 * apps list and the widgets of those folders ([widgetIds]), which are let go once nothing can bring them back.
 */
data class LeftContent(
    val groups: List<ContainerModel> = emptyList(),
    val favorites: Map<String, List<String>> = emptyMap(),
    val widgetIds: List<Int> = emptyList()
) {
    /** [layout] saved together with everything here erased. */
    fun erasedWith(layout: HomeChange): HomeChange =
        layout.copy(deletedGroups = groups.map { it.id }, deletedFavorites = favorites.keys.toList())

    /** [layout] saved together with everything here back. */
    fun restoredWith(layout: HomeChange): HomeChange = layout.copy(restoredGroups = groups, savedFavorites = favorites)
}

/**
 * The content of [taken] (items just taken off, at any depth) that no layout holds anymore. An item still on the other
 * orientation, or on the layout an edit goes back to when cancelled, keeps its content.
 */
internal fun HomeAreas.contentLeftBy(taken: List<LauncherItemState>): LeftContent {
    val inUse = main.gridItemIdsInUse()
    return groups.contentOf(taken) { it !in inUse }
}

/** The content of the groups and apps lists among [items], at any depth, whose id [matches]. */
internal fun GroupsUiState.contentOf(
    items: List<LauncherItemState>,
    matches: (String) -> Boolean = { true }
): LeftContent {
    val groupIds = items.containerIds().distinct().filter(matches)
    val listIds = items.flattenWithChildren().filter { it.safeType == LauncherItemType.APPS_LIST }
        .map { it.id }.distinct().filter(matches)
    return LeftContent(
        groups = groupIds.mapNotNull { containers[it] },
        favorites = listIds.associateWith { favoritesOf(it) },
        widgetIds = widgetIdsOfGroups(groupIds)
    )
}

/** The layout on screen as the change to save; nothing during the grid edit, whose save comes later. */
internal fun MainUiState.layoutToSave(): HomeChange =
    if (isGridEditMode) HomeChange() else layoutChange(gridItems, isLandscape)
