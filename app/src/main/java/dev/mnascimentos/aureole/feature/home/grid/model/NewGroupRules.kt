package dev.mnascimentos.aureole.feature.home.grid.model

import dev.mnascimentos.aureole.core.data.model.LauncherItemType

/**
 * Whether a group of [type] with [childCount] items leaves the home when its editor closes (hub-widgets RF-21,
 * RF-22): only a group that [isNew], just added, and still empty. A group that was already on the home and became
 * empty stays, and so does any item that is not a group.
 */
fun shouldDropNewEmptyGroup(type: LauncherItemType?, childCount: Int, isNew: Boolean): Boolean {
    val isGroup = type == LauncherItemType.SCROLL_VIEW || type == LauncherItemType.SHORTCUTS_CONTAINER
    return isNew && isGroup && childCount <= 0
}
