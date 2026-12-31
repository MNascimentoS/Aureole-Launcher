package dev.mnascimentos.aureole.feature.home.components.containers.extensions

import androidx.compose.ui.unit.DpSize
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.feature.home.HomeViewModel

// The group editor actions of the home, passed on to the groups area (`ContainerEditLogic`, `ContainerDropLogic`).

/** Opens the editor on the group [panelId], read again from the database. */
fun HomeViewModel.openEditContainerDialog(panelId: String) = groups.containers.openEditContainerDialog(panelId)

/** Closes the editor; with a [panelId] it only closes if that container is still the one being edited. */
fun HomeViewModel.closeEditContainerDialog(panelId: String? = null) =
    groups.containers.closeEditContainerDialog(panelId)

/**
 * Saves the group closed in the editor, or any change to it, and offers what fits ("Group updated", "Group added to
 * the home", or "not added" for a new group closed empty).
 */
fun HomeViewModel.saveContainerModel(panel: ContainerModel) = groups.containers.saveContainerModel(panel)

/** Erases the group [panelId] for good, with its folders; their widgets are let go too. */
fun HomeViewModel.deleteContainerInstance(panelId: String) = groups.drops.deleteContainerInstance(panelId)

fun HomeViewModel.removeAppFromContainer(panelId: String, packageName: String) =
    groups.containers.removeAppFromContainer(panelId, packageName)

/** Opens "Customize group" right away on the group [panelId] just added from "Add component". */
fun HomeViewModel.openNewContainerEditor(panelId: String) = groups.containers.openNewContainerEditor(panelId)

/** The first group's tips were skipped or finished: they, and "Start here", never show again. */
fun HomeViewModel.markContainerTipsSeen() = groups.containers.markContainerTipsSeen()

/** Keeps in memory the size the group [panelId] has on the home, for the editor preview. */
fun HomeViewModel.recordContainerSize(panelId: String, size: DpSize) =
    groups.containers.recordContainerSize(panelId, size)
