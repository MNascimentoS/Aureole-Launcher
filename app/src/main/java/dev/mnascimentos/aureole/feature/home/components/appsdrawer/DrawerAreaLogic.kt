package dev.mnascimentos.aureole.feature.home.components.appsdrawer

import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.extensions.searchResultFor
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.extensions.withAppsList
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.extensions.withFavoriteAppsOf
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.extensions.withSearchOf
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.updateDrawerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * How long the search waits for the next letter before filtering. Filtering a few hundred apps takes a few
 * milliseconds, so the wait is almost all the delay the person sees: short, so results follow the typing.
 */
internal const val SEARCH_DEBOUNCE_MS = 100L

/**
 * The apps drawer area of the home: the list of apps and the search typed in it. It changes the areas of [holder]
 * and waits for the typing in [scope].
 */
class DrawerAreaLogic(private val holder: HomeAreasHolder, private val scope: CoroutineScope) {

    /** The search waiting for the typing to stop; a new letter cancels it. */
    private var searchJob: Job? = null

    /** Shows [query] in the field at once and filters the list once the typing stops. */
    fun onSearchQueryChanged(query: String) {
        holder.updateDrawerState { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = scope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            applySearchFilter(query)
        }
    }

    /** Filters the list and its alphabet for [query] now. */
    fun applySearchFilter(query: String) {
        val result = searchResultFor(holder.mainState.value.apps, query)
        holder.updateDrawerState {
            it.copy(
                appliedSearchQuery = result.appliedQuery,
                filteredApps = result.filteredApps,
                alphabet = result.alphabet,
                letterIndexMap = result.letterIndexMap
            )
        }
    }

    /** Drops a search still waiting for the typing to stop. */
    fun cancelPendingSearch() {
        searchJob?.cancel()
    }

    /** A new list of [apps]: the home, the drawer (keeping its search) and the favorites follow in one step. */
    fun onAppsChanged(apps: List<AppInfo>) {
        holder.updateAreas {
            it.copy(
                main = it.main.withAppsList(apps),
                drawer = it.drawer.withSearchOf(apps),
                groups = it.groups.withFavoriteAppsOf(apps)
            )
        }
    }
}
