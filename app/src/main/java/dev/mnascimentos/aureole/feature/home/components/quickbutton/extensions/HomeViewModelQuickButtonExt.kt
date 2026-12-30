package dev.mnascimentos.aureole.feature.home.components.quickbutton.extensions

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ContainerItemEntity
import dev.mnascimentos.aureole.core.data.model.ContainerItemType
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.QuickButtonAppearance
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.core.data.model.QuickButtonShortcuts
import dev.mnascimentos.aureole.core.data.model.ShortcutType
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.extensions.loadContainers
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.nameRes
import dev.mnascimentos.aureole.feature.home.extensions.saveOrOfferRetry
import dev.mnascimentos.aureole.feature.home.extensions.showUndo

fun HomeViewModel.onOpenQuickButtonSettings(id: String) {
    val state = uiState.value
    val gridItem = QuickButtonUtils.findItemById(state.gridItems, id)
    val model = gridItem?.quickButtonModel
        ?: QuickButtonUtils.findQuickButtonInContainers(groupsState.value.containers.values, id)
        ?: if (gridItem != null) QuickButtonModel(id = id) else return

    updateUiState {
        it.copy(
            showQuickButtonSettingsBottomSheet = true,
            activeQuickButtonId = id,
            activeQuickButtonModel = model
        )
    }
}

fun HomeViewModel.onCloseQuickButtonSettings() {
    updateUiState { state ->
        state.copy(
            showQuickButtonSettingsBottomSheet = false,
            activeQuickButtonId = null,
            activeQuickButtonModel = null
        )
    }
}

fun HomeViewModel.onOpenQuickButtonAppearance() {
    updateUiState { state ->
        state.copy(
            showQuickButtonSettingsBottomSheet = false,
            showQuickButtonAppearanceBottomSheet = true
        )
    }
}

fun HomeViewModel.onCloseQuickButtonAppearance() {
    updateUiState { state ->
        state.copy(
            showQuickButtonAppearanceBottomSheet = false,
            showQuickButtonSettingsBottomSheet = true
        )
    }
}

/** Saves the appearance and offers an "Undo" that brings back the previous one. */
fun HomeViewModel.onUpdateQuickButtonAppearance(appearance: QuickButtonAppearance) {
    val previous = uiState.value.activeQuickButtonModel?.appearance
    updateUiState { state ->
        val currentModel = state.activeQuickButtonModel ?: return@updateUiState state
        val updatedModel = currentModel.copy(appearance = appearance)
        state.copy(activeQuickButtonModel = updatedModel)
    }
    val state = uiState.value
    val id = state.activeQuickButtonId ?: return
    val model = state.activeQuickButtonModel ?: return
    saveQuickButtonModel(id, model)
    if (previous != null && previous != appearance) {
        showUndo(TextResource.fromResId(R.string.undo_quick_button_changed)) {
            applyQuickButtonModel(id) { it.copy(appearance = previous) }
        }
    }
}

fun HomeViewModel.onUpdateQuickButtonShortcuts(shortcuts: QuickButtonShortcuts) {
    val state = uiState.value
    val previous = state.activeQuickButtonModel?.shortcuts ?: return
    val buttonId = state.activeQuickButtonId
    if (buttonId == null) {
        // A model without a button id is only kept in state: nothing to save and nothing to undo.
        updateUiState { current ->
            current.copy(activeQuickButtonModel = current.activeQuickButtonModel?.copy(shortcuts = shortcuts))
        }
        return
    }
    applyQuickButtonShortcuts(buttonId, shortcuts)
    val changed = changedShortcut(previous, shortcuts)
    if (changed != null) {
        val appLabel = state.apps.find { it.packageName == changed.target }?.label
        val nameRes = changed.nameRes()
        val name: TextResource = when {
            changed.type == ShortcutType.OPEN_APP -> TextResource.fromString(appLabel ?: changed.target)
            nameRes != null -> TextResource.fromResId(nameRes)
            else -> TextResource.fromString(changed.target.ifEmpty { changed.displayName })
        }
        showUndo(TextResource.fromResId(R.string.home_undo_shortcut_changed, name)) {
            applyQuickButtonShortcuts(buttonId, previous)
        }
    }
}

private fun HomeViewModel.applyQuickButtonShortcuts(buttonId: String, shortcuts: QuickButtonShortcuts) {
    applyQuickButtonModel(buttonId) { it.copy(shortcuts = shortcuts) }
}

private fun HomeViewModel.applyQuickButtonModel(buttonId: String, change: (QuickButtonModel) -> QuickButtonModel) {
    val state = uiState.value
    val model = if (state.activeQuickButtonId == buttonId) state.activeQuickButtonModel else null
    val target = model
        ?: QuickButtonUtils.findItemById(state.gridItems, buttonId)?.quickButtonModel
        ?: QuickButtonUtils.findQuickButtonInContainers(groupsState.value.containers.values, buttonId)
        ?: return
    val updated = change(target)
    if (model != null) {
        updateUiState { it.copy(activeQuickButtonModel = updated) }
    }
    saveQuickButtonModel(buttonId, updated)
}

private fun HomeViewModel.saveQuickButtonModel(activeId: String, activeModel: QuickButtonModel) {
    val state = uiState.value

    val updatedPortrait = QuickButtonUtils.updateQuickButtonInList(state.portraitGridItems, activeId, activeModel)
    val updatedLandscape = QuickButtonUtils.updateQuickButtonInList(state.landscapeGridItems, activeId, activeModel)
    val updatedCurrent = if (state.isLandscape) updatedLandscape else updatedPortrait

    gridRepository.saveGridItems(updatedPortrait, isLandscape = false)
    gridRepository.saveGridItems(updatedLandscape, isLandscape = true)

    val containers = groupsState.value.containers
    val updatedContainers = QuickButtonUtils.updateQuickButtonInContainers(containers, activeId, activeModel)
    if (updatedContainers != containers) {
        saveOrOfferRetry(place = "quick_button_groups", onFailed = { loadContainers() }) {
            updatedContainers.values.forEach { container ->
                if (containers[container.id] != container) {
                    containerRepository.saveContainer(container)
                }
            }
        }
    }

    updateAreas { areas ->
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

internal object QuickButtonUtils {
    fun findItemById(items: List<LauncherItemState>, id: String): LauncherItemState? {
        return items.firstNotNullOfOrNull { item ->
            if (item.id == id) item else findItemById(item.safeChildren, id)
        }
    }

    private fun isMatchingQuickButton(item: ContainerItemEntity, id: String): Boolean {
        if (item.itemType != ContainerItemType.QUICK_BUTTON) return false
        return item.quickButtonId == id || item.id == id || item.quickButtonModel?.id == id
    }

    fun findQuickButtonInContainers(containers: Collection<ContainerModel>, id: String): QuickButtonModel? {
        return containers.firstNotNullOfOrNull { container ->
            container.quickButtons.find { it.id == id } ?: container.items.firstNotNullOfOrNull { item ->
                if (isMatchingQuickButton(item, id)) {
                    item.quickButtonModel ?: item.quickButtonId?.let { qbId -> QuickButtonModel(id = qbId) }
                } else {
                    null
                }
            }
        }
    }

    fun updateQuickButtonInList(
        items: List<LauncherItemState>,
        activeId: String,
        activeModel: QuickButtonModel
    ): List<LauncherItemState> {
        return items.map { item ->
            if (item.id == activeId) {
                item.copy(quickButtonModel = activeModel)
            } else if (item.children != null) {
                item.copy(children = updateQuickButtonInList(item.safeChildren, activeId, activeModel))
            } else {
                item
            }
        }
    }

    fun updateQuickButtonInContainers(
        containers: Map<String, ContainerModel>,
        activeId: String,
        activeModel: QuickButtonModel
    ): Map<String, ContainerModel> {
        val result = containers.toMutableMap()
        for ((panelId, container) in containers) {
            val hasInQuickButtons = container.quickButtons.any { it.id == activeId }
            val hasInItems = container.items.any { item -> isMatchingQuickButton(item, activeId) }

            if (hasInQuickButtons || hasInItems) {
                val updatedQuickButtons = container.quickButtons.map { qb ->
                    if (qb.id == activeId) activeModel else qb
                }.let { list ->
                    if (list.none { it.id == activeId }) list + activeModel else list
                }

                val updatedItems = container.items.map { item ->
                    if (isMatchingQuickButton(item, activeId)) {
                        item.copy(
                            quickButtonId = activeModel.id
                        ).also { it.quickButtonModel = activeModel }
                    } else {
                        item
                    }
                }

                result[panelId] = container.copy(
                    quickButtons = updatedQuickButtons,
                    items = updatedItems
                )
            }
        }
        return result
    }
}
