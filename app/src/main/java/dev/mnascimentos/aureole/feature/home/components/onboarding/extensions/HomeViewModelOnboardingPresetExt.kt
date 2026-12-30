package dev.mnascimentos.aureole.feature.home.components.onboarding.extensions

import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.LayoutPreset
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.extensions.loadContainers
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.updateContainerFavorites
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.LayoutPresetPlan
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.PresetGroupKind
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.PresetPlacement
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.applyingPreset
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.planAll
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.undoingPreset
import dev.mnascimentos.aureole.feature.home.extensions.saveOrOfferRetry
import dev.mnascimentos.aureole.feature.home.extensions.updateClockState
import dev.mnascimentos.aureole.feature.home.grid.extensions.loadGridItemsNow
import kotlinx.coroutines.launch

/**
 * "Use a ready-made layout" on the welcome: shows the presets and works them out from the installed apps,
 * off the main thread. Only an empty home takes a preset, so the button is not there otherwise.
 */
fun HomeViewModel.openPresets() {
    val state = uiState.value
    if (!canTakeLayoutPreset(state.portraitGridItems, state.landscapeGridItems)) return
    updateOnboarding(OnboardingStage.WELCOME) { copy(isChoosingPreset = true) }
    viewModelScope.launch {
        val plans = runCatching { appRepository.readPresetCatalog().planAll() }.getOrDefault(emptyList())
        updateOnboarding(OnboardingStage.WELCOME) { copy(presetPlans = plans) }
    }
}

/** Back from the presets to the welcome (the system back does the same). */
fun HomeViewModel.closePresets() {
    updateOnboarding(OnboardingStage.WELCOME) { copy(isChoosingPreset = false) }
}

fun HomeViewModel.selectPreset(preset: LayoutPreset) {
    updateOnboarding(OnboardingStage.WELCOME) { copy(selectedPreset = preset) }
}

/**
 * "Use <name>": saves the preset's home in both orientations, its clock look, favorites and group, and goes on to
 * the gestures with the steps it did already done. The 4 s "Undo" takes it all back. Nothing
 * happens while the plans are still being read or once the home has items.
 */
fun HomeViewModel.applyPreset(preset: LayoutPreset) {
    val state = uiState.value
    val onboarding = state.onboarding
    val plan = onboarding.presetPlans.firstOrNull { it.preset == preset }
    val isOpen = onboarding.stage == OnboardingStage.WELCOME &&
        canTakeLayoutPreset(state.portraitGridItems, state.landscapeGridItems)
    if (plan == null || !isOpen) return
    val isLeftHanded = systemSettings.isLeftHandedMode
    val portrait = presetPortraitItems(plan, isLeftHanded)
    gridRepository.saveGridItems(portrait, isLandscape = false)
    gridRepository.saveGridItems(onboardingLandscapeLayout(portrait, isLeftHanded), isLandscape = true)
    loadGridItemsNow(state.isLandscape)
    val placement = PresetPlacement(
        clockId = portrait.idOf(LauncherItemType.CLOCK),
        appsListId = portrait.idOf(LauncherItemType.APPS_LIST),
        containerId = portrait.idOf(LauncherItemType.SHORTCUTS_CONTAINER)
    )
    savePresetContent(plan, placement)
    updateOnboarding(OnboardingStage.WELCOME) { applyingPreset(plan) }
    offerPresetUndo(plan.preset, before = onboarding, placement = placement)
}

private fun HomeViewModel.savePresetContent(plan: LayoutPresetPlan, placement: PresetPlacement) {
    placement.clockId?.let { id ->
        val config = clockConfigRepository.defaultConfig().copy(style = plan.spec.clockLayout.key)
        updateClockState { it.copy(clockConfigs = it.clockConfigs + (id to config)) }
        viewModelScope.launch { clockConfigRepository.save(id, config) }
    }
    placement.appsListId?.takeIf { plan.favorites.isNotEmpty() }?.let { id ->
        updateContainerFavorites(id, plan.favorites)
    }
    val containerId = placement.containerId?.takeIf { plan.groupKind != PresetGroupKind.NONE } ?: return
    saveOrOfferRetry(place = "preset_group", onFailed = { loadContainers() }, onSaved = { loadContainers() }) {
        containerRepository.saveContainer(
            presetContainerModel(
                plan = plan,
                id = containerId,
                position = groupSettings.containerPosition,
                isExpandCell = groupSettings.isContainerExpandCell
            )
        )
    }
}

/**
 * The preset's "Layout <name> applied" with "Undo". It goes straight to the controller: the usual offers
 * wait for the end of the tour, but this one belongs to it.
 */
private fun HomeViewModel.offerPresetUndo(preset: LayoutPreset, before: OnboardingUiState, placement: PresetPlacement) {
    val message = TextResource.fromResId(
        R.string.home_onboarding_preset_applied,
        TextResource.fromResId(preset.nameRes)
    )
    undoController.show(message) { undoPreset(before, placement) }
    syncUndoState()
}

/** Back to the empty home and the welcome: the grid, the clock look, the favorites and the group all go. */
private fun HomeViewModel.undoPreset(before: OnboardingUiState, placement: PresetPlacement) {
    gridRepository.saveGridItems(emptyList(), isLandscape = false)
    gridRepository.saveGridItems(emptyList(), isLandscape = true)
    loadGridItemsNow(uiState.value.isLandscape)
    updateAreas { areas ->
        val state = areas.main
        val groups = areas.groups
        val clock = areas.clock
        areas.copy(
            main = state.copy(onboarding = state.onboarding.undoingPreset(before)),
            groups = groups.copy(
                containerFavorites = placement.appsListId?.let { groups.containerFavorites - it }
                    ?: groups.containerFavorites
            ),
            clock = clock.copy(clockConfigs = placement.clockId?.let { clock.clockConfigs - it } ?: clock.clockConfigs)
        )
    }
    saveOrOfferRetry(place = "preset_undo", onFailed = { loadContainers() }, onSaved = { loadContainers() }) {
        placement.clockId?.let { clockConfigRepository.remove(it) }
        placement.appsListId?.let { favoriteContainerRepository.deleteContainer(it) }
        placement.containerId?.let { containerRepository.deleteContainer(it) }
    }
}
