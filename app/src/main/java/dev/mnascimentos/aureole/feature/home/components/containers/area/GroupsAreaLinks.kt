package dev.mnascimentos.aureole.feature.home.components.containers.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.repository.HomeChange
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.launch.LaunchRequest

/**
 * What the groups area asks of the other areas of the home: the grid places, saves and takes off items, the
 * onboarding judges the group task, the apps drawer follows the favorites, an app opens and the widget area keeps
 * or lets go the widgets of a folder.
 */
interface GroupsAreaLinks {
    /** Places a new item of [type] on the grid; its id, or null when there was no room. */
    fun placeNewGridItem(type: LauncherItemType, alwaysNewId: Boolean): String?

    /** Saves [items] as the layout of the orientation [isLandscape]. */
    fun saveGridItems(items: List<LauncherItemState>, isLandscape: Boolean)

    /** Takes the item [id] off the grid on screen and returns the layout to save (nothing during the grid edit). */
    fun takeOffGrid(id: String): HomeChange

    /** Says the group [item] just added left the home because it closed empty, with "Try again". */
    fun showContainerNotAdded(item: LauncherItemState)

    /** The group editor saved: the onboarding judges its group task ([hasItems]: the group holds something). */
    fun confirmContainerTaskOnSave(hasItems: Boolean)

    /** The favorites changed: the lists of apps follow. */
    fun refreshApps()

    /** Opens what [request] asks for. */
    fun launch(request: LaunchRequest)

    /** Queues [ids] for the widget host to delete: nothing shows them anymore. */
    fun releaseWidgets(ids: List<Int>)

    /** Offers [undo] with [message] while [widgetIds] keep their host ids; once the offer is gone they are let go. */
    fun offerUndoHoldingWidgets(message: TextResource, widgetIds: List<Int>, undo: () -> Unit)
}
