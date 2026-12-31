package dev.mnascimentos.aureole.feature.home.components.favorites.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel

// The favorites and apps list actions of the home, passed on to the groups area (`FavoritesLogic`).

/** Opens the favorites sheet of [containerId], or closes it. */
fun HomeViewModel.setShowFavoritePicker(show: Boolean, containerId: String? = null) =
    groups.favorites.setShowFavoritePicker(show, containerId)

/** Closes the picker. */
fun HomeViewModel.dismissFavoritePicker() = groups.favorites.setShowFavoritePicker(false)

/** Customize › Add apps list: places a new apps list (even if the home has one) and opens its picker. */
fun HomeViewModel.addAppsList() = groups.favorites.addAppsList()

fun HomeViewModel.toggleFavorite(packageName: String, containerId: String? = null) =
    groups.favorites.toggleFavorite(packageName, containerId)

fun HomeViewModel.updateFavoritePackages(newFavorites: List<String>) =
    groups.favorites.updateFavoritePackages(newFavorites)

/** Saves [newFavorites] as the favorites of [containerId]; the screen follows only once the database took them. */
fun HomeViewModel.updateContainerFavorites(
    containerId: String,
    newFavorites: List<String>,
    onSaved: () -> Unit = {},
) = groups.favorites.updateContainerFavorites(containerId, newFavorites, onSaved)

/** "Show all apps" of the apps list [itemId], in both orientations, saved at once. */
fun HomeViewModel.setShowAllApps(itemId: String, show: Boolean) = groups.favorites.setShowAllApps(itemId, show)

/** Labels switch of the apps list [itemId]: applies at once in both orientations and saves the layouts it changed. */
fun HomeViewModel.setShowLabels(itemId: String, show: Boolean) = groups.favorites.setShowLabels(itemId, show)

/** Erases the saved favorites of the list [listId] and returns what puts them back. */
internal fun HomeViewModel.dropFavoritesList(listId: String): () -> Unit = groups.favorites.dropFavoritesList(listId)
