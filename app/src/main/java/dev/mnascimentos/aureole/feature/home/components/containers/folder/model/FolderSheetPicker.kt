package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.moveTrayApp
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.searchFolderApps
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.selectedTrayApps
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.toggleBestSearchResult
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.togglePackageSelection

/**
 * The apps of the folder sheet's Apps tab: [selected] is the choice, in order, and [query] what is typed in the
 * search ([debouncedQuery] follows it after a pause, and only then the results show). [initialQuery] starts the
 * search already done (screenshots).
 */
class FolderSheetPicker(allApps: List<AppInfo>, val selected: MutableList<String>, initialQuery: String = "") {
    var query: String by mutableStateOf(initialQuery)
    var debouncedQuery: String by mutableStateOf(initialQuery)

    /** Every app in grid order: they all stay, marked or not, so nothing jumps away when tapped. */
    val gridApps: List<AppInfo> = sortedForPickerGrid(allApps) { it.label }
    private val sortedApps = allApps.sortedBy { it.label.lowercase() }
    private val appsByPackage = allApps.associateBy { it.packageName }

    val isSearching: Boolean
        get() = query.isNotBlank() && debouncedQuery.isNotBlank()

    val searchResults: List<AppInfo> by derivedStateOf { searchFolderApps(sortedApps, debouncedQuery) }

    /** The chosen apps, in order, for the pill and its tray. */
    val trayApps: List<AppInfo> by derivedStateOf { selectedTrayApps(selected.toList(), appsByPackage) }

    fun toggle(pkg: String) = togglePackageSelection(selected, pkg)

    /** Enter in the search: the best match for what is typed right now, not for the debounced query. */
    fun toggleBestMatch() {
        toggleBestSearchResult(selected, searchFolderApps(sortedApps, query))
    }

    /** A swap in the tray: the app at [from] now sits at [to]. */
    fun move(from: Int, to: Int) = moveTrayApp(selected, trayApps.map { it.packageName }, from, to)

    /** What the browse grid draws. */
    fun bodyParams(isLeftHanded: Boolean): FolderAppPickerBodyParams = FolderAppPickerBodyParams(
        searchQuery = query,
        gridApps = gridApps,
        selectedPackages = selected,
        isSearching = isSearching,
        searchResults = searchResults,
        trayApps = trayApps,
        isLeftHandedMode = isLeftHanded
    )
}
