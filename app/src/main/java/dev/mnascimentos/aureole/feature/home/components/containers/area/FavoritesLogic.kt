package dev.mnascimentos.aureole.feature.home.components.containers.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.containers.model.favoritesOf
import dev.mnascimentos.aureole.feature.home.components.containers.model.isLegacyFavoritesId
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.savedGridItems
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.withShowAllApps
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.withShowLabels
import dev.mnascimentos.aureole.feature.home.components.favorites.model.toggleFavoriteIn
import dev.mnascimentos.aureole.feature.home.extensions.offerUndo
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import kotlinx.coroutines.launch
import timber.log.Timber

/** The apps lists of the home: their favorites, the favorites sheet and the switches of each list. */
class FavoritesLogic(private val deps: GroupsAreaDeps) {
    private val holder get() = deps.holder

    /** Opens the favorites sheet of [containerId], or closes it. */
    fun setShowFavoritePicker(show: Boolean, containerId: String? = null) {
        holder.updateGroupsState {
            it.copy(
                showFavoritePickerDialog = show,
                activeFavoriteContainerId = if (show) (containerId ?: it.activeFavoriteContainerId) else null
            )
        }
    }

    /**
     * Customize › Add apps list: places a new apps list (even if the home has one) and opens its picker. The list
     * shows all apps, so it stays on the home even if the picker closes without favorites.
     */
    fun addAppsList() {
        val listId = deps.links.placeNewGridItem(LauncherItemType.APPS_LIST, alwaysNewId = true) ?: return
        setShowFavoritePicker(true, listId)
    }

    /** Adds or removes [packageName] from the favorites of the list and offers "Undo". */
    fun toggleFavorite(packageName: String, containerId: String? = null) {
        val groups = holder.groupsState.value
        val targetContainerId = containerId ?: groups.activeFavoriteContainerId ?: DEFAULT_LIST_ID
        val previousFavs = groups.favoritesOf(targetContainerId)
        val toggle = toggleFavoriteIn(previousFavs, packageName)
        val appName = holder.mainState.value.apps.find { it.packageName == packageName }?.label ?: packageName
        // The "added/removed" offer shows only once the database took the change; a refusal shows "Try again" instead.
        updateContainerFavorites(targetContainerId, toggle.favorites) {
            deps.undo.offerUndo(TextResource.fromResId(toggle.undoMessageRes, appName)) {
                updateContainerFavorites(targetContainerId, previousFavs)
            }
        }
    }

    /** Saves [newFavorites] as the favorites of the list the sheet is open for. */
    fun updateFavoritePackages(newFavorites: List<String>) {
        updateContainerFavorites(holder.groupsState.value.activeFavoriteContainerId ?: DEFAULT_LIST_ID, newFavorites)
    }

    /**
     * Saves [newFavorites] as the favorites of [containerId]; the screen follows only once the database took them.
     * When it refuses, the screen keeps what is saved (the favorite leaves the list) and "Couldn't save favorites"
     * offers "Try again", in place of the "added to favorites" offer; [onSaved] runs after the screen follows.
     */
    fun updateContainerFavorites(containerId: String, newFavorites: List<String>, onSaved: () -> Unit = {}) {
        deps.saves.saveOrOfferRetry(
            place = "favorites",
            message = TextResource.fromResId(R.string.home_save_favorites_failed),
            onSaved = {
                applyContainerFavorites(containerId, newFavorites)
                onSaved()
            },
        ) {
            deps.favorites.updateContainerFavorites(containerId, newFavorites)
        }
    }

    /**
     * "Show all apps" of the apps list [itemId]: applies at once in both orientations, inside scroll groups too,
     * and saves the layouts it changed (in the grid edit mode, the layout the edit started from).
     */
    fun setShowAllApps(itemId: String, show: Boolean) = applyListSwitch { it.withShowAllApps(itemId, show) }

    /** Labels switch of the apps list [itemId]: applies at once in both orientations and saves the layouts it changed. */
    fun setShowLabels(itemId: String, show: Boolean) = applyListSwitch { it.withShowLabels(itemId, show) }

    /**
     * Erases the saved favorites of the list [listId] (its row and, for the legacy list, the global favorites) and
     * returns what puts them back. The delete is immediate and the undo restores a snapshot, instead of deleting when
     * the 4 s offer expires: [dev.mnascimentos.aureole.core.undo.UndoController] has no expiry callback and a newer
     * offer silently drops the older one, so a delayed delete would leave orphan rows behind.
     */
    fun dropFavoritesList(listId: String): () -> Unit {
        val previous = holder.groupsState.value.favoritesOf(listId)
        val isLegacy = isLegacyFavoritesId(listId)
        deps.scope.launch {
            runCatching { deps.favorites.deleteFavorites(listId) }.onFailure { Timber.e(it) }
            if (isLegacy) deps.favorites.legacyFavorites = emptyList()
            holder.updateGroupsState {
                it.copy(
                    favoriteAppPackages = if (isLegacy) emptyList() else it.favoriteAppPackages,
                    containerFavorites = it.containerFavorites - listId
                )
            }
        }
        return { updateContainerFavorites(listId, previous) }
    }

    /** Applies [change] to the main area and saves each orientation whose saved layout it changed. */
    private fun applyListSwitch(change: (MainUiState) -> MainUiState) {
        val before = holder.mainState.value
        val after = change(before)
        if (after == before) return
        holder.updateAreas { it.copy(main = change(it.main)) }
        listOf(false, true).forEach { isLandscape ->
            val saved = after.savedGridItems(isLandscape)
            if (saved !== before.savedGridItems(isLandscape)) deps.links.saveGridItems(saved, isLandscape)
        }
    }

    private fun applyContainerFavorites(containerId: String, newFavorites: List<String>) {
        val updatedMap = holder.groupsState.value.containerFavorites.toMutableMap()
        updatedMap[containerId] = newFavorites
        // The global favorites follow the legacy list only; another list must not overwrite them.
        val isLegacy = isLegacyFavoritesId(containerId)
        if (isLegacy) deps.favorites.legacyFavorites = newFavorites
        holder.updateGroupsState {
            it.copy(
                favoriteAppPackages = if (isLegacy) newFavorites else it.favoriteAppPackages,
                containerFavorites = updatedMap
            )
        }
        deps.links.refreshApps()
    }

    private companion object {
        /** The list the favorites go to when none is named: the legacy one. */
        const val DEFAULT_LIST_ID = "default_favorites"
    }
}
