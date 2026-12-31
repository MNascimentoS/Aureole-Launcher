package dev.mnascimentos.aureole.feature.home.components.containers.model

/**
 * Host ids of the widgets in the folders of the groups [panelIds], once each: they go with the groups. Reads the
 * folders on screen and the folders each group holds, since a folder's widgets are saved apart from the group.
 */
fun GroupsUiState.widgetIdsOfGroups(panelIds: Collection<String>): List<Int> {
    if (panelIds.isEmpty()) return emptyList()
    val ids = panelIds.toSet()
    val loose = folders.filter { it.panelId in ids }
    val inGroups = ids.mapNotNull { containers[it] }.flatMap { it.folders }
    return (loose + inGroups).flatMap { it.widgetIds }.distinct()
}
