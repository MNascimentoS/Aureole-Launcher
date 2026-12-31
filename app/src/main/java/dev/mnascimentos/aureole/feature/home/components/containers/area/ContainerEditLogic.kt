package dev.mnascimentos.aureole.feature.home.components.containers.area

import androidx.compose.ui.unit.DpSize
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupCloseOutcome
import dev.mnascimentos.aureole.feature.home.components.containers.model.groupCloseOutcome
import dev.mnascimentos.aureole.feature.home.components.containers.model.withContainerSize
import dev.mnascimentos.aureole.feature.home.components.containers.model.withEditContainerClosed
import dev.mnascimentos.aureole.feature.home.components.containers.model.withEditContainerOpened
import dev.mnascimentos.aureole.feature.home.extensions.offerUndo
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState

/** The group editor ("Customize group"): open, close and save a group, with the offers that follow. */
class ContainerEditLogic(
    private val deps: GroupsAreaDeps,
    private val state: GroupsStateLogic,
    private val drops: ContainerDropLogic,
) {
    private val holder get() = deps.holder

    /** Opens the editor on the group [panelId], read again from the database. */
    fun openEditContainerDialog(panelId: String) {
        deps.saves.saveOrOfferRetry(place = "group_open") {
            val panel = deps.containers.getContainer(panelId) ?: state.ensureContainer(panelId)
            val currentMap = holder.groupsState.value.containers.toMutableMap()
            currentMap[panelId] = panel

            holder.updateGroupsState { it.withEditContainerOpened(panelId).copy(containers = currentMap) }
        }
    }

    /** Closes the editor; with a [panelId] it only closes if that container is still the one being edited. */
    fun closeEditContainerDialog(panelId: String? = null) {
        holder.updateGroupsState { it.withEditContainerClosed(panelId) }
    }

    /**
     * Opens "Customize group" right away on the group [panelId] just added from "Add component": closing it
     * empty takes it off the grid, closing it with items says it was added.
     */
    fun openNewContainerEditor(panelId: String) {
        deps.saves.saveOrOfferRetry(place = "group_new") {
            val panel = state.ensureContainer(panelId)
            holder.updateGroupsState {
                it.withEditContainerOpened(panelId, isNew = true).copy(containers = it.containers + (panelId to panel))
            }
        }
    }

    /**
     * Saves the group closed in the editor, or any change to it, and offers what fits: "Group updated"
     * with an Undo that puts back how it was, "Group added to the home" with an Undo that removes a group just
     * added, or, for a group just added and closed empty, takes it off the grid and says it was not added, with
     * "Try again". A new group inside a scrolling group has no cell of its own: it leaves with no notice.
     */
    fun saveContainerModel(panel: ContainerModel) {
        val groups = holder.groupsState.value
        val isNew = groups.editingContainerIsNew && groups.editingContainerId == panel.id
        val outcome = groupCloseOutcome(previous = groups.containers[panel.id], saved = panel, isNew = isNew)
        if (outcome == GroupCloseOutcome.DiscardedEmpty) {
            val item = holder.mainState.value.gridItems.find { it.id == panel.id }
            drops.discardContainer(panel.id)
            item?.let(deps.links::showContainerNotAdded)
            return
        }
        deps.links.confirmContainerTaskOnSave(hasItems = panel.items.isNotEmpty())
        deps.saves.saveOrOfferRetry(
            place = "group_save",
            onFailed = { state.refreshContainersClosing(panel.id) },
            onSaved = {
                state.refreshContainersClosing(panel.id)
                offerGroupSaved(panel.id, outcome)
            },
        ) {
            deps.containers.saveContainer(panel)
        }
    }

    /** Takes the app [packageName] out of the group [panelId] and saves it as the editor does. */
    fun removeAppFromContainer(panelId: String, packageName: String) {
        val currentContainer = holder.groupsState.value.containers[panelId] ?: return
        val updatedContainer = currentContainer.copy(
            items = currentContainer.items.filterNot { it.packageName == packageName },
            appPackageNames = currentContainer.appPackageNames.filterNot { it == packageName }
        )
        saveContainerModel(updatedContainer)
    }

    /** The first group's tips were skipped or finished: they, and "Start here", never show again. */
    fun markContainerTipsSeen() {
        deps.prefs.isContainerTipsSeen = true
        holder.updateGroupsState { it.copy(isContainerTipsSeen = true) }
    }

    /** Keeps in memory the size the group [panelId] has on the home, for the editor preview. */
    fun recordContainerSize(panelId: String, size: DpSize) {
        if (holder.groupsState.value.containerSizes[panelId] == size) return
        holder.updateGroupsState { it.withContainerSize(panelId, size) }
    }

    private fun offerGroupSaved(panelId: String, outcome: GroupCloseOutcome) {
        when (outcome) {
            is GroupCloseOutcome.Updated -> deps.undo.offerUndo(TextResource.fromResId(R.string.home_container_saved)) {
                state.saveGroups(place = "group_undo") {
                    deps.containers.saveContainer(outcome.previous)
                }
            }
            GroupCloseOutcome.Added -> deps.undo.offerUndo(TextResource.fromResId(R.string.home_container_added)) {
                drops.discardContainer(panelId)
            }
            else -> Unit
        }
    }
}
