package dev.mnascimentos.aureole.feature.home.components.widgets.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec

/**
 * What the widget area asks of the other areas of the home: the grid places and saves items, a folder can take
 * the widget just picked, and the system says which widget ids it holds for the launcher.
 */
interface WidgetAreaLinks {
    /** Places a new item on the grid; its id, or null when there was no room. */
    fun addGridItem(spec: GridItemSpec): String?

    /** Saves [items] as the layout of the orientation [isLandscape]. */
    fun saveGridItems(items: List<LauncherItemState>, isLandscape: Boolean)

    /** Hands [widgetId] to the folder the picker was opened for; false when it was not opened for one. */
    fun takeWidgetForFolder(widgetId: Int): Boolean

    /** Every widget id some folder holds. */
    suspend fun folderWidgetIds(): List<Int>

    /** The widget ids the system holds for this launcher. */
    fun hostWidgetIds(): List<Int>
}
