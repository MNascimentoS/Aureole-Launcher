package dev.mnascimentos.aureole.feature.home.components.appsdrawer.extensions

import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.feature.home.HomeViewModel

// The apps drawer actions of the home, passed on to the drawer area (`DrawerAreaLogic`).

/** Shows [query] in the field at once and filters the list once the typing stops. */
fun HomeViewModel.onSearchQueryChanged(query: String) = drawerArea.onSearchQueryChanged(query)

/** A new list of [apps]: the home, the drawer (keeping its search) and the favorites follow in one step. */
fun HomeViewModel.updateAppsState(apps: List<AppInfo>) = drawerArea.onAppsChanged(apps)
