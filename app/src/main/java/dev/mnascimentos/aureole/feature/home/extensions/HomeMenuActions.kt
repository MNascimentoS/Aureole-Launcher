package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.model.AllAppsOpenSource

// The menu actions of the home, passed on to `HomeMenuLogic`.

fun HomeViewModel.toggleLeftHandedMode() = menus.toggleLeftHandedMode()

fun HomeViewModel.toggleContainer() = menus.toggleContainer()

fun HomeViewModel.setContainerPosition(position: String) = menus.setContainerPosition(position)

fun HomeViewModel.toggleHomeOpensAllApps() = menus.toggleHomeOpensAllApps()

fun HomeViewModel.setShowSettingsDialog(show: Boolean) = menus.setShowSettingsDialog(show)

/** Opens or closes the apps list; [source] says where it comes in from (the edge scrub passes EDGE). */
fun HomeViewModel.setAllAppsDrawerOpen(open: Boolean, source: AllAppsOpenSource = AllAppsOpenSource.BOTTOM) =
    menus.setAllAppsDrawerOpen(open, source)

fun HomeViewModel.setShowCustomizeBottomSheet(show: Boolean) = menus.setShowCustomizeBottomSheet(show)

/** While the Customize leaves, back and the swipes are the home's again, even with its Undo on screen. */
fun HomeViewModel.setCustomizeLeaving(isLeaving: Boolean) = menus.setCustomizeLeaving(isLeaving)
