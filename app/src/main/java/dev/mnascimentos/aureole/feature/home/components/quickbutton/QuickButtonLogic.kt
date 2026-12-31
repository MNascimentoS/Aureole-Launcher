package dev.mnascimentos.aureole.feature.home.components.quickbutton

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.QuickButtonAppearance
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.core.data.model.QuickButtonShortcuts
import dev.mnascimentos.aureole.core.data.model.ShortcutType
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions.QuickButtonUtils
import dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions.changedShortcut
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.nameRes
import dev.mnascimentos.aureole.feature.home.grid.area.GridAreaDeps
import dev.mnascimentos.aureole.feature.home.grid.area.updateMain

/**
 * The quick buttons of the home: their settings and appearance sheets, and the look and shortcuts saved on both
 * layouts and in the groups that hold them, each with an "Undo".
 */
class QuickButtonLogic(private val deps: GridAreaDeps) {
    private val holder get() = deps.holder

    /** Opens the settings of the quick button [id], on the grid or in a group; an unknown id opens nothing. */
    fun onOpenQuickButtonSettings(id: String) {
        val state = holder.mainState.value
        val gridItem = QuickButtonUtils.findItemById(state.gridItems, id)
        val model = gridItem?.quickButtonModel
            ?: QuickButtonUtils.findQuickButtonInContainers(holder.groupsState.value.containers.values, id)
            ?: if (gridItem != null) QuickButtonModel(id = id) else return

        holder.updateMain {
            it.copy(
                showQuickButtonSettingsBottomSheet = true,
                activeQuickButtonId = id,
                activeQuickButtonModel = model
            )
        }
    }

    fun onCloseQuickButtonSettings() {
        holder.updateMain { state ->
            state.copy(
                showQuickButtonSettingsBottomSheet = false,
                activeQuickButtonId = null,
                activeQuickButtonModel = null
            )
        }
    }

    fun onOpenQuickButtonAppearance() {
        holder.updateMain { state ->
            state.copy(
                showQuickButtonSettingsBottomSheet = false,
                showQuickButtonAppearanceBottomSheet = true
            )
        }
    }

    fun onCloseQuickButtonAppearance() {
        holder.updateMain { state ->
            state.copy(
                showQuickButtonAppearanceBottomSheet = false,
                showQuickButtonSettingsBottomSheet = true
            )
        }
    }

    /** Saves the appearance and offers an "Undo" that brings back the previous one. */
    fun onUpdateQuickButtonAppearance(appearance: QuickButtonAppearance) {
        val previous = holder.mainState.value.activeQuickButtonModel?.appearance
        holder.updateMain { state ->
            val currentModel = state.activeQuickButtonModel ?: return@updateMain state
            state.copy(activeQuickButtonModel = currentModel.copy(appearance = appearance))
        }
        val state = holder.mainState.value
        val id = state.activeQuickButtonId ?: return
        val model = state.activeQuickButtonModel ?: return
        saveQuickButtonModel(id, model)
        if (previous != null && previous != appearance) {
            deps.feedback.showUndo(TextResource.fromResId(R.string.undo_quick_button_changed)) {
                applyQuickButtonModel(id) { it.copy(appearance = previous) }
            }
        }
    }

    /** Saves the shortcuts and offers an "Undo" naming the shortcut that changed. */
    fun onUpdateQuickButtonShortcuts(shortcuts: QuickButtonShortcuts) {
        val state = holder.mainState.value
        val previous = state.activeQuickButtonModel?.shortcuts ?: return
        val buttonId = state.activeQuickButtonId
        if (buttonId == null) {
            keepShortcutsInState(shortcuts)
        } else {
            saveShortcuts(buttonId, previous, shortcuts)
        }
    }

    private fun keepShortcutsInState(shortcuts: QuickButtonShortcuts) {
        // A model without a button id is only kept in state: nothing to save and nothing to undo.
        holder.updateMain { current ->
            current.copy(activeQuickButtonModel = current.activeQuickButtonModel?.copy(shortcuts = shortcuts))
        }
    }

    private fun saveShortcuts(buttonId: String, previous: QuickButtonShortcuts, shortcuts: QuickButtonShortcuts) {
        val state = holder.mainState.value
        applyQuickButtonModel(buttonId) { it.copy(shortcuts = shortcuts) }
        val changed = changedShortcut(previous, shortcuts) ?: return
        val appLabel = state.apps.find { it.packageName == changed.target }?.label
        val nameRes = changed.nameRes()
        val name: TextResource = when {
            changed.type == ShortcutType.OPEN_APP -> TextResource.fromString(appLabel ?: changed.target)
            nameRes != null -> TextResource.fromResId(nameRes)
            else -> TextResource.fromString(changed.target.ifEmpty { changed.displayName })
        }
        deps.feedback.showUndo(TextResource.fromResId(R.string.home_undo_shortcut_changed, name)) {
            applyQuickButtonModel(buttonId) { it.copy(shortcuts = previous) }
        }
    }

    private fun applyQuickButtonModel(buttonId: String, change: (QuickButtonModel) -> QuickButtonModel) {
        val state = holder.mainState.value
        val model = if (state.activeQuickButtonId == buttonId) state.activeQuickButtonModel else null
        val target = model
            ?: QuickButtonUtils.findItemById(state.gridItems, buttonId)?.quickButtonModel
            ?: QuickButtonUtils.findQuickButtonInContainers(holder.groupsState.value.containers.values, buttonId)
            ?: return
        val updated = change(target)
        if (model != null) {
            holder.updateMain { it.copy(activeQuickButtonModel = updated) }
        }
        saveQuickButtonModel(buttonId, updated)
    }

    private fun saveQuickButtonModel(activeId: String, activeModel: QuickButtonModel) {
        val state = holder.mainState.value

        val updatedPortrait = QuickButtonUtils.updateQuickButtonInList(state.portraitGridItems, activeId, activeModel)
        val updatedLandscape = QuickButtonUtils.updateQuickButtonInList(state.landscapeGridItems, activeId, activeModel)
        val updatedCurrent = if (state.isLandscape) updatedLandscape else updatedPortrait

        deps.grid.saveGridItems(updatedPortrait, isLandscape = false)
        deps.grid.saveGridItems(updatedLandscape, isLandscape = true)

        val containers = holder.groupsState.value.containers
        val updatedContainers = QuickButtonUtils.updateQuickButtonInContainers(containers, activeId, activeModel)
        if (updatedContainers != containers) {
            deps.feedback.saveOrOfferRetry(place = "quick_button_groups", onFailed = { deps.links.loadContainers() }) {
                updatedContainers.values.forEach { container ->
                    if (containers[container.id] != container) {
                        deps.containers.saveContainer(container)
                    }
                }
            }
        }

        holder.updateAreas { areas ->
            areas.copy(
                main = areas.main.copy(
                    gridItems = updatedCurrent,
                    portraitGridItems = updatedPortrait,
                    landscapeGridItems = updatedLandscape
                ),
                groups = areas.groups.copy(containers = updatedContainers)
            )
        }
    }
}
