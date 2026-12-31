package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.launch.LaunchRequest
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.area.GroupsAreaLinks
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.confirmContainerTaskOnSave
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.placeNewGridItem
import dev.mnascimentos.aureole.feature.home.grid.extensions.deleteGridItem
import dev.mnascimentos.aureole.feature.home.grid.extensions.getGridRepository
import dev.mnascimentos.aureole.feature.home.grid.extensions.showContainerNotAdded

/** The other areas of the home, as the groups area of [viewModel] sees them. */
internal class HomeGroupsLinks(private val viewModel: HomeViewModel) : GroupsAreaLinks {
    override fun placeNewGridItem(type: LauncherItemType, alwaysNewId: Boolean): String? =
        viewModel.placeNewGridItem(type, alwaysNewId)

    override fun saveGridItems(items: List<LauncherItemState>, isLandscape: Boolean) =
        viewModel.getGridRepository().saveGridItems(items, isLandscape)

    override fun deleteGridItem(id: String) = viewModel.deleteGridItem(id)

    override fun showContainerNotAdded(item: LauncherItemState) = viewModel.showContainerNotAdded(item)

    override fun confirmContainerTaskOnSave(hasItems: Boolean) = viewModel.confirmContainerTaskOnSave(hasItems)

    override fun refreshApps() = viewModel.drawerArea.onAppsChanged(viewModel.uiState.value.apps)

    override fun launch(request: LaunchRequest) {
        viewModel.launch(request)
    }

    override fun releaseWidgets(ids: List<Int>) = viewModel.widgetArea.release.releaseWidgets(ids)

    override fun offerUndoHoldingWidgets(message: TextResource, widgetIds: List<Int>, undo: () -> Unit) =
        viewModel.widgetArea.release.offerUndoHoldingWidgets(message, widgetIds, undo)
}
