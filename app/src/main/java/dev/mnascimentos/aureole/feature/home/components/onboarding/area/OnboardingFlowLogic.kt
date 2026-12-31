package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.core.data.model.GestureCoachStep
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingSignal
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.currentGestureStep

/** The welcome, the home app step and the gesture coach of the onboarding. */
class OnboardingFlowLogic(private val deps: OnboardingAreaDeps, private val progress: OnboardingProgressLogic) {
    private val holder = deps.holder

    fun startOnboarding() {
        holder.updateOnboarding(OnboardingStage.WELCOME) {
            copy(stage = if (isDefaultLauncher) OnboardingStage.GESTURES else OnboardingStage.DEFAULT_HOME)
        }
    }

    /** Nothing essential is lost: setting the home app is the first checklist item. */
    fun skipIntro() {
        holder.updateOnboarding(OnboardingStage.WELCOME) {
            copy(stage = OnboardingStage.CHECKLIST, isChecklistExpanded = true)
        }
    }

    /** Leaves the home app step, either after "Not now" or after its success message. */
    fun postponeDefaultHome() {
        holder.updateOnboarding(OnboardingStage.DEFAULT_HOME) { copy(stage = OnboardingStage.GESTURES) }
    }

    fun skipGestures() {
        holder.updateOnboarding(OnboardingStage.GESTURES) {
            copy(
                stage = OnboardingStage.CHECKLIST,
                completedSteps = GestureCoachStep.entries.toSet(),
                succeededStep = null,
                isChecklistExpanded = true
            )
        }
    }

    /** Performs the current gesture for the user; the reducer then completes the step. */
    fun showMeGesture() {
        val state = holder.mainState.value
        if (state.onboarding.stage != OnboardingStage.GESTURES) return
        val step = state.onboarding.currentGestureStep(
            holder.drawerState.value.isAlphabetScrubberDisabled,
            state.isLandscape
        )
        when (step) {
            GestureCoachStep.OPEN_APPS -> deps.links.openAppsDrawer()
            GestureCoachStep.ALPHABET_SCRUB -> {
                deps.links.openAppsDrawer()
                progress.onOnboardingSignal(OnboardingSignal.ALPHABET_SCRUBBED)
            }
            GestureCoachStep.CUSTOMIZE -> deps.links.openCustomize()
            null -> Unit
        }
    }
}
