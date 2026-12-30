package dev.mnascimentos.aureole.feature.home.components.favorites.extensions

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.extensions.updateAppsState
import dev.mnascimentos.aureole.feature.home.components.containers.model.favoritesOf
import dev.mnascimentos.aureole.feature.home.components.containers.model.isLegacyFavoritesId
import dev.mnascimentos.aureole.feature.home.components.favorites.model.toggleFavoriteIn
import dev.mnascimentos.aureole.feature.home.extensions.saveOrOfferRetry
import dev.mnascimentos.aureole.feature.home.extensions.showUndo
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState

/** Opens the favorites sheet of [containerId], or closes it. */
fun HomeViewModel.setShowFavoritePicker(show: Boolean, containerId: String? = null) {
    updateGroupsState {
        it.copy(
            showFavoritePickerDialog = show,
            activeFavoriteContainerId = if (show) (containerId ?: it.activeFavoriteContainerId) else null
        )
    }
}

fun HomeViewModel.toggleFavorite(packageName: String, containerId: String? = null) {
    val targetContainerId = containerId ?: groupsState.value.activeFavoriteContainerId ?: "default_favorites"
    val previousFavs = groupsState.value.favoritesOf(targetContainerId)
    val toggle = toggleFavoriteIn(previousFavs, packageName)
    val appName = uiState.value.apps.find { it.packageName == packageName }?.label ?: packageName
    // The "added/removed" offer shows only once the database took the change; a refusal shows "Try again" instead.
    updateContainerFavorites(targetContainerId, toggle.favorites) {
        showUndo(TextResource.fromResId(toggle.undoMessageRes, appName)) {
            updateContainerFavorites(targetContainerId, previousFavs)
        }
    }
}

fun HomeViewModel.updateFavoritePackages(newFavorites: List<String>) {
    val targetContainerId = groupsState.value.activeFavoriteContainerId ?: "default_favorites"
    updateContainerFavorites(targetContainerId, newFavorites)
}

/**
 * Saves [newFavorites] as the favorites of [containerId]; the screen follows only once the database took them. When
 * it refuses, the screen keeps what is saved (the favorite leaves the list) and "Couldn't save favorites" offers
 * "Try again", in place of the "added to favorites" offer; [onSaved] runs after the screen follows.
 */
fun HomeViewModel.updateContainerFavorites(
    containerId: String,
    newFavorites: List<String>,
    onSaved: () -> Unit = {},
) {
    saveOrOfferRetry(
        place = "favorites",
        message = TextResource.fromResId(R.string.home_save_favorites_failed),
        onSaved = {
            applyContainerFavorites(containerId, newFavorites)
            onSaved()
        },
    ) {
        favoriteContainerRepository.updateContainerFavorites(containerId, newFavorites)
    }
}

private fun HomeViewModel.applyContainerFavorites(containerId: String, newFavorites: List<String>) {
    val updatedMap = groupsState.value.containerFavorites.toMutableMap()
    updatedMap[containerId] = newFavorites
    // The global favorites follow the legacy list only; another list must not overwrite them.
    val isLegacy = isLegacyFavoritesId(containerId)
    if (isLegacy) groupSettings.favoriteAppPackages = newFavorites
    updateGroupsState {
        it.copy(
            favoriteAppPackages = if (isLegacy) newFavorites else it.favoriteAppPackages,
            containerFavorites = updatedMap
        )
    }
    updateAppsState(uiState.value.apps)
}
