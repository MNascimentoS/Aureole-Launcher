package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.data.model.OnboardingProgress
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.OnboardingReducer
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.isAreaTaskEditorOpen
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.toProgress
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.WallpaperUiState
import kotlinx.coroutines.flow.StateFlow

/**
 * The state of every area of the home and the one way to change it, apart from the view model, so the logic of
 * each area can change it in a plain JVM test. A change goes through the onboarding rules ([reduceMain]), saves
 * the onboarding progress when it moved ([writeOnboardingProgress], outside the lock) and then runs
 * [afterUpdate] with the areas before it (the onboarding effects of the view model).
 */
class HomeAreasHolder(
    private val writeOnboardingProgress: (OnboardingProgress) -> Unit = {},
    private val afterUpdate: (previous: HomeAreas) -> Unit = {},
    reduceMain: (previous: HomeAreas, next: HomeAreas) -> MainUiState = ::reduceWithOnboarding,
) {
    private val store = HomeAreasStore(reduceMain)

    val mainState: StateFlow<MainUiState> = store.mainState
    val clockState: StateFlow<ClockUiState> = store.clockState
    val widgetsState: StateFlow<WidgetsUiState> = store.widgetsState
    val groupsState: StateFlow<GroupsUiState> = store.groupsState
    val appearanceState: StateFlow<AppearanceUiState> = store.appearanceState
    val wallpaperState: StateFlow<WallpaperUiState> = store.wallpaperState
    val drawerState: StateFlow<DrawerUiState> = store.drawerState
    val systemState: StateFlow<SystemUiState> = store.systemState

    /** Every area as it is now. */
    val areas: HomeAreas
        get() = store.value

    /** Changes several areas in one step: a view never sees one of them changed and the other not yet. */
    fun updateAreas(transform: (HomeAreas) -> HomeAreas) {
        val previous = store.update(transform)
        val before = previous.main.onboarding.toProgress()
        val after = store.value.main.onboarding.toProgress()
        // Persisted outside the update, which holds a lock.
        if (after != before) writeOnboardingProgress(after)
        afterUpdate(previous)
    }

    /** Changes the areas without the onboarding rules, the progress and the effects. */
    fun updateRaw(transform: (HomeAreas) -> HomeAreas) {
        store.updateRaw(transform)
    }
}

/** The onboarding rules every change of the home goes through. */
private fun reduceWithOnboarding(previous: HomeAreas, next: HomeAreas): MainUiState = OnboardingReducer.reduce(
    previous = previous,
    next = next,
    isAreaEditorOpen = next.isAreaTaskEditorOpen
)
