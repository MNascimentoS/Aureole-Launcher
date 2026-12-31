package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.widgets.area.WidgetAreaLinks
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec

/** The other areas of the home, as the widget area of [viewModel] sees them. */
internal class HomeWidgetLinks(private val viewModel: HomeViewModel) : WidgetAreaLinks {
    override fun addGridItem(spec: GridItemSpec): String? = viewModel.grid.items.addGridItem(spec)

    override fun saveGridItems(items: List<LauncherItemState>, isLandscape: Boolean) =
        viewModel.gridStorage.saveGridItems(items, isLandscape)

    override fun takeWidgetForFolder(widgetId: Int): Boolean =
        viewModel.groups.folderWidgets.takeWidgetForFolder(widgetId)

    override suspend fun folderWidgetIds(): List<Int> =
        viewModel.folderRepository.getFolders().flatMap { it.widgetIds }

    override fun hostWidgetIds(): List<Int> = viewModel.hostWidgetIds()
}
