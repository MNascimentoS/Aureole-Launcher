package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.shouldPreloadWidgets
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.coachNeedsSwipeUp
import dev.mnascimentos.aureole.feature.home.extensions.updateDrawerState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import kotlinx.coroutines.launch

/**
 * What the onboarding does after every change of the home, in this order: judges a pending task whose screen
 * closed, turns the swipe up on for the gesture coach, keeps a way to the apps when the tour ends and reads the
 * widget providers ahead of the checklist.
 */
internal class OnboardingEffects(
    private val deps: OnboardingAreaDeps,
    private val tasks: OnboardingTaskLogic,
    private val layout: OnboardingLayoutLogic,
) {
    private val holder = deps.holder

    fun afterUpdate(previous: HomeAreas) {
        tasks.confirmPendingTask(previous)
        enableSwipeUpForCoach(previous.main)
        layout.ensureAppsOnCompletion(previous.main)
        preloadWidgetsOnChecklist(previous.main)
    }

    /** Turns the swipe up on when the tour reaches the gesture coach, so the first gesture it teaches works. */
    private fun enableSwipeUpForCoach(previous: MainUiState) {
        val state = holder.mainState.value
        val isSwipeUpOn = holder.drawerState.value.isSwipeUpAllAppsEnabled
        if (!coachNeedsSwipeUp(previous.onboarding.stage, state.onboarding.stage, isSwipeUpOn)) return
        deps.storage.isSwipeUpAllAppsEnabled = true
        holder.updateDrawerState { it.copy(isSwipeUpAllAppsEnabled = true) }
    }

    /** Reads the widget providers in the background when [shouldPreloadWidgets]; the repository keeps them. */
    private fun preloadWidgetsOnChecklist(previous: MainUiState) {
        if (!shouldPreloadWidgets(previous.onboarding, holder.mainState.value.onboarding)) return
        // Ahead of time (the checklist opened), only when nothing is cached yet.
        deps.scope.launch { deps.links.preloadWidgets() }
    }
}
