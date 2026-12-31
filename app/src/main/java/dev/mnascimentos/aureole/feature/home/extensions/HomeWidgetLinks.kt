package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.takeWidgetForFolder
import dev.mnascimentos.aureole.feature.home.components.widgets.area.WidgetAreaLinks
import dev.mnascimentos.aureole.feature.home.grid.extensions.addGridItem
import dev.mnascimentos.aureole.feature.home.grid.extensions.getGridRepository
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec

/** The other areas of the home, as the widget area of [viewModel] sees them. */
internal class HomeWidgetLinks(private val viewModel: HomeViewModel) : WidgetAreaLinks {
    override fun addGridItem(spec: GridItemSpec): String? = viewModel.addGridItem(spec)

    override fun saveGridItems(items: List<LauncherItemState>, isLandscape: Boolean) =
        viewModel.getGridRepository().saveGridItems(items, isLandscape)

    override fun takeWidgetForFolder(widgetId: Int): Boolean = viewModel.takeWidgetForFolder(widgetId)

    override suspend fun folderWidgetIds(): List<Int> =
        viewModel.folderRepository.getFolders().flatMap { it.widgetIds }

    override fun hostWidgetIds(): List<Int> = viewModel.hostWidgetIds()
}
