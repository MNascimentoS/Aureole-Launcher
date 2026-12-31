package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.core.data.repository.HomeChange
import dev.mnascimentos.aureole.feature.home.grid.model.LeftContent

/** The groups and favorites that leave the home with their items, and come back with them, in the same save. */
class GridContentLogic(private val deps: GridAreaDeps) {

    /** Saves [layout] and erases [left] with it; [onErased] runs once the database took both. */
    fun erase(layout: HomeChange, left: LeftContent, onErased: () -> Unit = {}) = deps.home.save(
        place = if (left.groups.isEmpty()) PLACE_GRID else "groups_delete",
        change = left.erasedWith(layout),
        onFailed = { refresh(left) }
    ) {
        deps.links.showFavorites(left.favorites.mapValues { null })
        refresh(left)
        onErased()
    }

    /** Saves [layout] and puts [left] back with it. */
    fun restore(layout: HomeChange, left: LeftContent) = deps.home.save(
        place = if (left.groups.isEmpty()) PLACE_GRID else "groups_restore",
        change = left.restoredWith(layout),
        onFailed = { refresh(left) }
    ) {
        deps.links.showFavorites(left.favorites)
        refresh(left)
    }

    private suspend fun refresh(left: LeftContent) {
        if (left.groups.isNotEmpty()) deps.links.refreshGroups()
    }

    private companion object {
        const val PLACE_GRID = "grid"
    }
}
