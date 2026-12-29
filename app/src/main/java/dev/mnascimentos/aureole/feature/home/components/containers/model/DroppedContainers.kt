package dev.mnascimentos.aureole.feature.home.components.containers.model

import dev.mnascimentos.aureole.feature.home.model.MainUiState

/**
 * Groups just erased: [restore] writes them back, and [widgetIds] are the widgets of their folders, which keep
 * their host ids while that can still happen and are let go after it.
 */
data class DroppedContainers(
    val widgetIds: List<Int> = emptyList(),
    val restore: () -> Unit = {}
)

/**
 * Host ids of the widgets in the folders of the groups [panelIds], once each: they go with the groups. Reads the
 * folders on screen and the folders each group holds, since a folder's widgets are saved apart from the group.
 */
fun MainUiState.widgetIdsOfGroups(panelIds: Collection<String>): List<Int> {
    if (panelIds.isEmpty()) return emptyList()
    val ids = panelIds.toSet()
    val loose = folders.filter { it.panelId in ids }
    val inGroups = ids.mapNotNull { containers[it] }.flatMap { it.folders }
    return (loose + inGroups).flatMap { it.widgetIds }.distinct()
}
