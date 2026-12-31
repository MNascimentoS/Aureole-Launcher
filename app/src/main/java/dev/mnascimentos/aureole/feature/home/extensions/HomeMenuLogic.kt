package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.data.repository.HomeTogglePrefs
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.DrawerAreaLogic
import dev.mnascimentos.aureole.feature.home.model.AllAppsOpenSource
import dev.mnascimentos.aureole.feature.home.model.withAllAppsDrawer

/**
 * The menus of the home: the toggles of the side panel (saved in [prefs]), the settings dialog, the Customize sheet
 * and the apps list, opened over the [drawer] search; opening it first closes the open folder ([closeFolder]).
 */
class HomeMenuLogic(
    private val holder: HomeAreasHolder,
    private val prefs: HomeTogglePrefs,
    private val drawer: DrawerAreaLogic,
    private val closeFolder: () -> Unit,
) {
    fun toggleLeftHandedMode() {
        val newValue = !holder.systemState.value.isLeftHandedMode
        prefs.isLeftHandedMode = newValue
        holder.updateSystemState { it.copy(isLeftHandedMode = newValue) }
    }

    fun toggleContainer() {
        val newValue = !holder.groupsState.value.isContainerEnabled
        prefs.isContainerEnabled = newValue
        holder.updateGroupsState { it.copy(isContainerEnabled = newValue) }
    }

    fun setContainerPosition(position: String) {
        prefs.containerPosition = position
        holder.updateGroupsState { it.copy(containerPosition = position) }
    }

    fun toggleHomeOpensAllApps() {
        val newValue = !holder.drawerState.value.homeButtonOpensAllApps
        prefs.homeButtonOpensAllApps = newValue
        holder.updateDrawerState { it.copy(homeButtonOpensAllApps = newValue) }
    }

    fun setShowSettingsDialog(show: Boolean) {
        holder.updateAreas { it.copy(main = it.main.copy(showSettingsDialog = show)) }
    }

    /** Opens or closes the apps list; [source] says where it comes in from (the edge scrub passes EDGE). */
    fun setAllAppsDrawerOpen(open: Boolean, source: AllAppsOpenSource = AllAppsOpenSource.BOTTOM) {
        if (open) closeFolder()
        val state = holder.drawerState.value
        val hadFilter = state.appliedSearchQuery.isNotEmpty() || state.searchQuery.isNotEmpty()
        holder.updateDrawerState { it.withAllAppsDrawer(open, source) }
        if (open) {
            holder.updateDrawerState { it.copy(searchQuery = "") }
            drawer.applySearchFilter("")
        } else if (hadFilter) {
            // Closing drops the search (withAllAppsDrawer): a search still waiting must not filter again, and the list
            // and the alphabet go back to every app.
            drawer.cancelPendingSearch()
            drawer.applySearchFilter("")
        }
    }

    fun setShowCustomizeBottomSheet(show: Boolean) {
        holder.updateAreas { it.copy(main = it.main.copy(showCustomizeBottomSheet = show, isCustomizeLeaving = false)) }
    }

    /** While the Customize leaves, back and the swipes are the home's again, even with its Undo on screen. */
    fun setCustomizeLeaving(isLeaving: Boolean) {
        holder.updateAreas {
            it.copy(main = it.main.copy(isCustomizeLeaving = isLeaving && it.main.showCustomizeBottomSheet))
        }
    }
}
