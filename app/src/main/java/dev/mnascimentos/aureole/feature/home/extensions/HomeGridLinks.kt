package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.widgets.model.DroppedWidgetGroups
import dev.mnascimentos.aureole.feature.home.grid.area.GridAreaLinks

/** The other areas of the home, as the grid area of [viewModel] sees them. */
internal class HomeGridLinks(private val viewModel: HomeViewModel) : GridAreaLinks {
    override fun giveNewClockItsConfig(id: String) = viewModel.clock.giveNewClockItsConfig(id)

    override fun dropClockConfig(id: String): (() -> Unit)? = viewModel.clock.dropClockConfig(id)

    override fun openNewContainerEditor(id: String) = viewModel.groups.containers.openNewContainerEditor(id)

    override fun showFavorites(favorites: Map<String, List<String>?>) {
        val lists = viewModel.groups.favorites
        val erased = favorites.filterValues { it == null }.keys
        if (erased.isNotEmpty()) lists.forgetFavorites(erased)
        favorites.forEach { (id, apps) -> if (apps != null) lists.showFavorites(id, apps) }
    }

    override suspend fun refreshGroups() = viewModel.groups.state.refreshContainers()

    override suspend fun ensureContainerShown(id: String) {
        val groups = viewModel.groups.state
        groups.refreshContainerInState(groups.ensureContainer(id))
    }

    override fun loadContainers() = viewModel.groups.state.loadContainers()

    override fun dropWidgetGroups(items: List<LauncherItemState>): DroppedWidgetGroups =
        viewModel.widgetArea.release.dropWidgetGroups(items)

    override fun offerUndoHoldingWidgets(message: TextResource, widgetIds: List<Int>, undo: () -> Unit) =
        viewModel.widgetArea.release.offerUndoHoldingWidgets(message, widgetIds, undo)

    override fun releaseWidgets(ids: List<Int>) = viewModel.widgetArea.release.releaseWidgets(ids)
}
