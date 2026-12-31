package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.core.data.model.OnboardingProgress
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.OnboardingReducer
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingSignal
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.toProgress
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.toUiState
import dev.mnascimentos.aureole.feature.home.grid.area.updateMain

/** The saved progress of the onboarding, the home app status, the signals of the other areas and the back press. */
class OnboardingProgressLogic(private val deps: OnboardingAreaDeps, private val layout: OnboardingLayoutLogic) {
    private val holder = deps.holder

    /**
     * Loads the stored progress on every resume. The in-memory state wins unless the stored one changed
     * outside the home (for example, Settings restarting the tour), so transient flags survive a resume.
     * Waits for the saved layouts: only they tell a fresh install from a home already built.
     */
    fun syncOnboarding() = deps.gate.whenOpen {
        val isDefaultLauncher = deps.storage.isDefaultLauncher()
        val saved = deps.storage.readProgress()
        val stored = saved ?: resolveFirstProgress()
        // Only the first resolution of a fresh install; replaying the welcome keeps the layout.
        if (saved == null && stored.stage == OnboardingStage.WELCOME) layout.startWithEmptyHome()
        holder.updateMain { state ->
            val current = state.onboarding
            val base = if (current.toProgress() == stored) current else stored.toUiState(isDefaultLauncher)
            state.copy(onboarding = base.withDefaultLauncher(isDefaultLauncher))
        }
    }

    /** Called when the user comes back from the home app role dialog or the system settings. */
    fun refreshDefaultLauncherStatus() {
        val isDefaultLauncher = deps.storage.isDefaultLauncher()
        holder.updateMain { state ->
            val signalled = OnboardingReducer.applySignal(state, OnboardingSignal.DEFAULT_HOME_RESULT)
            signalled.copy(onboarding = signalled.onboarding.withDefaultLauncher(isDefaultLauncher))
        }
    }

    fun onOnboardingSignal(signal: OnboardingSignal) {
        holder.updateMain { OnboardingReducer.applySignal(it, signal) }
    }

    /** Returns true when the onboarding consumed the back press. */
    fun onOnboardingBack(): Boolean {
        val handled = holder.mainState.value.onboarding.backTransition() ?: return false
        holder.updateMain { it.copy(onboarding = handled) }
        return true
    }

    private fun resolveFirstProgress(): OnboardingProgress {
        // Existing users already built their home; only fresh installs see the tour.
        val stage = if (deps.storage.lastSeenVersionCode == 0) OnboardingStage.WELCOME else OnboardingStage.COMPLETED
        return OnboardingProgress(stage = stage).also { deps.storage.writeProgress(it) }
    }
}

private fun OnboardingUiState.withDefaultLauncher(isDefaultLauncher: Boolean): OnboardingUiState {
    val refreshed = copy(isDefaultLauncher = isDefaultLauncher)
    // After an attempt the step stays to show the success message; otherwise it is skipped silently.
    val skipsDefaultHome = stage == OnboardingStage.DEFAULT_HOME && isDefaultLauncher && !defaultHomeAttempted
    return if (skipsDefaultHome) refreshed.copy(stage = OnboardingStage.GESTURES) else refreshed
}

private fun OnboardingUiState.backTransition(): OnboardingUiState? = when {
    activePicker != null -> copy(activePicker = null)
    stage == OnboardingStage.WELCOME && isChoosingPreset -> copy(isChoosingPreset = false)
    stage == OnboardingStage.WELCOME -> this
    stage == OnboardingStage.DEFAULT_HOME -> copy(stage = OnboardingStage.WELCOME)
    stage == OnboardingStage.CHECKLIST && isChecklistExpanded -> copy(isChecklistExpanded = false)
    else -> null
}
