package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.repository.ClockConfigStorage
import dev.mnascimentos.aureole.core.data.repository.ContainerStorage
import dev.mnascimentos.aureole.core.data.repository.FavoritesStorage
import dev.mnascimentos.aureole.core.data.repository.GridStorage
import dev.mnascimentos.aureole.core.data.repository.GroupPrefs
import dev.mnascimentos.aureole.core.data.repository.OnboardingStorage
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.onboardingHomePeekMillis
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.HomeFeedback
import dev.mnascimentos.aureole.feature.home.grid.area.GridGate
import dev.mnascimentos.aureole.feature.home.grid.area.updateMain
import kotlinx.coroutines.CoroutineScope
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.homeReturnSettleMillis as systemReturnSettleMillis

/**
 * What every part of the onboarding works with: the areas of [holder]; the progress and settings it keeps
 * ([storage]); the layouts ([grid]), groups ([containers]), favorites ([favorites]), group settings ([groupPrefs])
 * and clock looks ([clockConfigs]) a task or a preset writes; the other areas ([gridLinks], [links]); the snackbar
 * ([feedback]), the [scope] of its work and the [waits] of the home peek and the return to the home; and
 * the [gate] that opens once the saved layouts are on screen.
 */
data class OnboardingAreaDeps(
    val holder: HomeAreasHolder,
    val storage: OnboardingStorage,
    val grid: GridStorage,
    val containers: ContainerStorage,
    val favorites: FavoritesStorage,
    val groupPrefs: GroupPrefs,
    val clockConfigs: ClockConfigStorage,
    val gridLinks: OnboardingGridLinks,
    val links: OnboardingAreaLinks,
    val feedback: HomeFeedback,
    val scope: CoroutineScope,
    val waits: OnboardingWaits = OnboardingWaits(),
    val gate: GridGate = GridGate(isOpen = true),
)

/**
 * How long the home shows alone after a task ([homePeekMillis]) and how long it waits, back from another screen,
 * before it counts as shown ([homeReturnSettleMillis]); both follow the system animations, read when they start.
 */
data class OnboardingWaits(
    val homePeekMillis: () -> Long = { onboardingHomePeekMillis() },
    val homeReturnSettleMillis: () -> Long = { systemReturnSettleMillis() },
)

/** Changes the onboarding with [transform] only while it is at [stage]. */
internal fun HomeAreasHolder.updateOnboarding(
    stage: OnboardingStage,
    transform: OnboardingUiState.() -> OnboardingUiState
) {
    updateMain { state ->
        if (state.onboarding.stage != stage) state else state.copy(onboarding = state.onboarding.transform())
    }
}
