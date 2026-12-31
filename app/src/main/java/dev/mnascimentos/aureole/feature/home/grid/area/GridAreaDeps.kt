package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.repository.ContainerStorage
import dev.mnascimentos.aureole.core.data.repository.GridStorage
import dev.mnascimentos.aureole.core.data.repository.HomeStateStorage
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.HomeFeedback
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope

/**
 * What every part of the grid area works with: the areas of [holder]; the layouts it reads and saves ([grid]), alone
 * or with the groups and favorites they hold ([home]), and the groups a quick button lives in ([containers]); the
 * other areas ([links], [onboarding]); the snackbar ([feedback]); the [scope] of its work, the [loadDispatcher] that
 * reads the layouts off the main thread, who learns when they were read ([reads]) and who lets go what a saved edit
 * took ([saves]); the [gate] that opens once the saved layouts are on screen, and what the home reads right after that
 * ([opened]).
 */
data class GridAreaDeps(
    val holder: HomeAreasHolder,
    val grid: GridStorage,
    val home: HomeStateStorage,
    val containers: ContainerStorage,
    val links: GridAreaLinks,
    val onboarding: GridOnboardingLinks,
    val feedback: HomeFeedback,
    val scope: CoroutineScope,
    val loadDispatcher: CoroutineDispatcher,
    val reads: GridReadLinks = GridReadLinks {},
    val saves: GridSaveLinks = GridSaveLinks {},
    val gate: GridGate = GridGate(isOpen = true),
    val opened: GridOpenedLinks = GridOpenedLinks {},
)

/** Saves [items] as the layout on screen in [state], unless the grid is being edited (its save comes later). */
internal fun GridStorage.saveUnlessEditing(state: MainUiState, items: List<LauncherItemState>) {
    if (!state.isGridEditMode) saveGridItems(items, state.isLandscape)
}

/** Changes only the main area (apps, grid, quick button and onboarding). */
internal fun HomeAreasHolder.updateMain(transform: (MainUiState) -> MainUiState) {
    updateAreas { it.copy(main = transform(it.main)) }
}
