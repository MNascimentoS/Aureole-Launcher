package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.LayoutPreset
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.canTakeLayoutPreset
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.idOf
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.nameRes
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.onboardingLandscapeLayout
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.presetContainerModel
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.presetPortraitItems
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.LayoutPresetPlan
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.PresetGroupKind
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.PresetPlacement
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.applyingPreset
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.undoingPreset
import dev.mnascimentos.aureole.feature.home.extensions.updateClockState
import kotlinx.coroutines.launch

/**
 * The ready-made layouts of the welcome: they are worked out from the installed apps and one of them fills the
 * empty home (layouts, clock look, favorites and group) in one step, with a 4 s "Undo" that takes it all back.
 */
class OnboardingPresetLogic(private val deps: OnboardingAreaDeps) {
    private val holder = deps.holder

    /**
     * "Use a ready-made layout" on the welcome: shows the presets and works them out from the installed apps,
     * off the main thread. Only an empty home takes a preset, so the button is not there otherwise.
     */
    fun openPresets() {
        val state = holder.mainState.value
        if (!canTakeLayoutPreset(state.portraitGridItems, state.landscapeGridItems)) return
        holder.updateOnboarding(OnboardingStage.WELCOME) { copy(isChoosingPreset = true) }
        deps.scope.launch {
            val plans = runCatching { deps.links.readPresetPlans() }.getOrDefault(emptyList())
            holder.updateOnboarding(OnboardingStage.WELCOME) { copy(presetPlans = plans) }
        }
    }

    /** Back from the presets to the welcome (the system back does the same). */
    fun closePresets() {
        holder.updateOnboarding(OnboardingStage.WELCOME) { copy(isChoosingPreset = false) }
    }

    fun selectPreset(preset: LayoutPreset) {
        holder.updateOnboarding(OnboardingStage.WELCOME) { copy(selectedPreset = preset) }
    }

    /**
     * "Use <name>": saves the preset's home in both orientations, its clock look, favorites and group, and goes on
     * to the gestures with the steps it did already done. The 4 s "Undo" takes it all back. Nothing happens while
     * the plans are still being read or once the home has items.
     */
    fun applyPreset(preset: LayoutPreset) {
        val state = holder.mainState.value
        val onboarding = state.onboarding
        val plan = onboarding.presetPlans.firstOrNull { it.preset == preset }
        val isOpen = onboarding.stage == OnboardingStage.WELCOME &&
            canTakeLayoutPreset(state.portraitGridItems, state.landscapeGridItems)
        if (plan == null || !isOpen) return
        val isLeftHanded = deps.grid.isLeftHandedSaved()
        val portrait = presetPortraitItems(plan, isLeftHanded)
        deps.grid.saveGridItems(portrait, isLandscape = false)
        deps.grid.saveGridItems(onboardingLandscapeLayout(portrait, isLeftHanded), isLandscape = true)
        deps.gridLinks.loadGridItemsNow(state.isLandscape)
        val placement = PresetPlacement(
            clockId = portrait.idOf(LauncherItemType.CLOCK),
            appsListId = portrait.idOf(LauncherItemType.APPS_LIST),
            containerId = portrait.idOf(LauncherItemType.SHORTCUTS_CONTAINER)
        )
        savePresetContent(plan, placement)
        holder.updateOnboarding(OnboardingStage.WELCOME) { applyingPreset(plan) }
        offerPresetUndo(plan.preset, before = onboarding, placement = placement)
    }

    private fun savePresetContent(plan: LayoutPresetPlan, placement: PresetPlacement) {
        placement.clockId?.let { id ->
            val config = deps.clockConfigs.defaultConfig().copy(style = plan.spec.clockLayout.key)
            holder.updateClockState { it.copy(clockConfigs = it.clockConfigs + (id to config)) }
            deps.scope.launch { deps.clockConfigs.save(id, config) }
        }
        placement.appsListId?.takeIf { plan.favorites.isNotEmpty() }?.let { id ->
            deps.links.updateContainerFavorites(id, plan.favorites)
        }
        val containerId = placement.containerId?.takeIf { plan.groupKind != PresetGroupKind.NONE } ?: return
        deps.feedback.saveOrOfferRetry(
            place = "preset_group",
            onFailed = { deps.links.loadContainers() },
            onSaved = { deps.links.loadContainers() }
        ) {
            deps.containers.saveContainer(
                presetContainerModel(
                    plan = plan,
                    id = containerId,
                    position = deps.groupPrefs.containerPosition,
                    isExpandCell = deps.groupPrefs.isContainerExpandCell
                )
            )
        }
    }

    /**
     * The preset's "Layout <name> applied" with "Undo". It goes straight to the snackbar: the usual offers wait for
     * the end of the tour, but this one belongs to it.
     */
    private fun offerPresetUndo(preset: LayoutPreset, before: OnboardingUiState, placement: PresetPlacement) {
        val message = TextResource.fromResId(
            R.string.home_onboarding_preset_applied,
            TextResource.fromResId(preset.nameRes)
        )
        deps.feedback.showUndoDuringOnboarding(message) { undoPreset(before, placement) }
    }

    /** Back to the empty home and the welcome: the grid, the clock look, the favorites and the group all go. */
    private fun undoPreset(before: OnboardingUiState, placement: PresetPlacement) {
        deps.grid.saveGridItems(emptyList(), isLandscape = false)
        deps.grid.saveGridItems(emptyList(), isLandscape = true)
        deps.gridLinks.loadGridItemsNow(holder.mainState.value.isLandscape)
        holder.updateAreas { areas ->
            val state = areas.main
            val groups = areas.groups
            val clock = areas.clock
            areas.copy(
                main = state.copy(onboarding = state.onboarding.undoingPreset(before)),
                groups = groups.copy(
                    containerFavorites = placement.appsListId?.let { groups.containerFavorites - it }
                        ?: groups.containerFavorites
                ),
                clock = clock.copy(
                    clockConfigs = placement.clockId?.let { clock.clockConfigs - it } ?: clock.clockConfigs
                )
            )
        }
        deps.feedback.saveOrOfferRetry(
            place = "preset_undo",
            onFailed = { deps.links.loadContainers() },
            onSaved = { deps.links.loadContainers() }
        ) {
            placement.clockId?.let { deps.clockConfigs.remove(it) }
            placement.appsListId?.let { deps.favorites.deleteFavorites(it) }
            placement.containerId?.let { deps.containers.deleteContainer(it) }
        }
    }
}
