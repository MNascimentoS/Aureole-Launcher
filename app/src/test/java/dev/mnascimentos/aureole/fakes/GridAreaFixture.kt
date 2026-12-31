package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.undo.UndoController
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.HomeFeedback
import dev.mnascimentos.aureole.feature.home.grid.area.GridArea
import dev.mnascimentos.aureole.feature.home.grid.area.GridAreaDeps
import dev.mnascimentos.aureole.feature.home.grid.area.GridGate
import dev.mnascimentos.aureole.feature.home.grid.model.gridLimitsFor
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope

/**
 * The grid area over fakes, for a plain JVM test: the loads and writes run in [scope] (the layouts are read on
 * [loadDispatcher]) and the snackbar is the real [HomeFeedback].
 */
class GridAreaFixture(
    scope: CoroutineScope,
    loadDispatcher: CoroutineDispatcher,
    val gate: GridGate = GridGate(isOpen = true),
) {
    val holder = HomeAreasHolder()
    val grid = FakeGridStorage()
    val containers = FakeContainerStorage(FakeFolderStorage())
    val favorites = FakeFavoritesStorage()
    val links = FakeGridAreaLinks()
    val controller = UndoController()
    val feedback = HomeFeedback(holder, controller, FakeTelemetry(), scope)
    val home = FakeHomeState(grid, containers, favorites, feedback)

    /** How many times the person saved the grid edit on their own (the onboarding layout step). */
    var layoutSaves = 0
        private set

    /** How many times the home was told to read the groups and widgets of the grid. */
    var opens = 0
        private set

    val area = GridArea(
        GridAreaDeps(
            holder = holder,
            grid = grid,
            home = home,
            containers = containers,
            links = links,
            onboarding = { layoutSaves++ },
            feedback = feedback,
            scope = scope,
            loadDispatcher = loadDispatcher,
            gate = gate,
            opened = { opens++ }
        )
    )

    init {
        // The portrait grid as the home measures it.
        holder.updateRaw { it.copy(main = it.main.copy(gridLimits = gridLimitsFor(isLandscape = false))) }
    }

    /** The main area as it is now. */
    val main get() = holder.mainState.value

    /** The snackbar offer of the main area. */
    val snackbar get() = main.undoSnackbar

    /** Puts [items] on screen as the portrait layout, outside the edit mode. */
    fun withLayout(vararg items: LauncherItemState) {
        holder.updateAreas {
            val list = items.toList()
            it.copy(main = it.main.copy(gridItems = list, portraitGridItems = list))
        }
    }
}
