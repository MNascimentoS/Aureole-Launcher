package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.unskipping
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.visualDefaults
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.AppearancePicker
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingSignal
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.VisualChoice
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.resolveVisualClose
import dev.mnascimentos.aureole.feature.home.extensions.updateAppearanceState

/** The checklist of the onboarding: its rows, the Visual sheet, collapsing to the pill and the end of the tour. */
class OnboardingChecklistLogic(
    private val deps: OnboardingAreaDeps,
    private val layout: OnboardingLayoutLogic,
    private val progress: OnboardingProgressLogic,
) {
    private val holder = deps.holder

    /**
     * The Visual step opens its sheet (Palette | Font) on the home. Every other task opens its own screen or the
     * edit mode, so the list collapses to the pill first: the onboarding is the top layer and must not cover it.
     * A skipped task tapped again is taken back.
     */
    fun onTaskClick(task: OnboardingTask) {
        holder.updateOnboarding(OnboardingStage.CHECKLIST) { unskipping(task) }
        when (task) {
            OnboardingTask.CHOOSE_VISUAL -> openVisualSheet()
            else -> setChecklistExpanded(false)
        }
    }

    fun openVisualSheet(tab: AppearancePicker = AppearancePicker.PALETTE) {
        holder.updateOnboarding(OnboardingStage.CHECKLIST) { copy(activePicker = tab) }
    }

    /**
     * The Visual sheet closed, whichever way (no button): applies what was tapped, and the defaults of the tabs
     * left untouched the first time ([resolveVisualClose]), then completes the step.
     */
    fun closeVisualSheet(tapped: VisualChoice) {
        val onboarding = holder.mainState.value.onboarding
        if (onboarding.stage != OnboardingStage.CHECKLIST) return
        val isFirstVisit = OnboardingTask.CHOOSE_VISUAL !in onboarding.completedTasks
        val choice = resolveVisualClose(tapped, isFirstVisit, visualDefaults)
        choice.paletteName?.let(deps.links::selectPalette)
        choice.fontName?.let(deps.links::selectFont)
        choice.themedIcons?.let(::setThemedAppIcons)
        progress.onOnboardingSignal(OnboardingSignal.PICKER_CONFIRMED)
    }

    /** Turns the themed icons on or off, as the "Themed icons" switch of the settings does. */
    fun setThemedAppIcons(enabled: Boolean) {
        deps.storage.isThemedAppIconsEnabled = enabled
        holder.updateAppearanceState { it.copy(isThemedAppIconsEnabled = enabled) }
    }

    fun setChecklistExpanded(expanded: Boolean) {
        holder.updateOnboarding(OnboardingStage.CHECKLIST) { copy(isChecklistExpanded = expanded) }
    }

    fun expandChecklist() {
        holder.updateOnboarding(OnboardingStage.CHECKLIST) { copy(isChecklistExpanded = true) }
    }

    fun dismissChecklist() {
        if (holder.mainState.value.onboarding.stage != OnboardingStage.CHECKLIST) return
        // Before completing: completion adds the apps component, which would make the home look built.
        layout.applyDefaultLayoutWhereEmpty()
        holder.updateOnboarding(OnboardingStage.CHECKLIST) {
            copy(stage = OnboardingStage.COMPLETED, activePicker = null)
        }
    }

    fun finishCelebration() {
        holder.updateOnboarding(OnboardingStage.COMPLETED) { copy(isCelebrating = false) }
    }
}
