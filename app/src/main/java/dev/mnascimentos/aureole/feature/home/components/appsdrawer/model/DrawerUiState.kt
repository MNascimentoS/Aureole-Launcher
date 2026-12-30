package dev.mnascimentos.aureole.feature.home.components.appsdrawer.model

import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.feature.home.model.AllAppsOpenSource

/**
 * The apps drawer area of the home: whether it is open, the search and its results, the alphabet scrubber, the
 * settings button and search bar of the list, and the gestures and shortcut that open it.
 */
data class DrawerUiState(
    val isAllAppsDrawerOpen: Boolean = false,
    /** The shortcut that opened the apps list; kept while it closes so it leaves the same way. */
    val allAppsOpenSource: AllAppsOpenSource = AllAppsOpenSource.BOTTOM,
    val homeButtonOpensAllApps: Boolean = true,
    val searchQuery: String = "",
    /** The query `filteredApps` was computed for: it trails `searchQuery` by the debounce. */
    val appliedSearchQuery: String = "",
    val filteredApps: List<AppInfo> = emptyList(),
    val alphabet: List<Char> = emptyList(),
    val letterIndexMap: Map<Char, Int> = emptyMap(),
    val isAlphabetScrubberDisabled: Boolean = false,
    /** With a finger on the alphabet the apps list keeps every app; off shows only the letter under it. */
    val isAllAppsShownWhileScrubbing: Boolean = false,
    val isSwipeDownNotificationsEnabled: Boolean = false,
    val isSwipeUpAllAppsEnabled: Boolean = false,
    val showSettingsButtonInAllApps: Boolean = true,
    val settingsButtonPosition: String = "Right",
    val showSearchBarInAllApps: Boolean = true,
    val searchIconPosition: String = "Left"
)
