package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.containers.model.DroppedContainers
import dev.mnascimentos.aureole.feature.home.components.widgets.model.DroppedWidgetGroups

/**
 * What the grid area asks of the other areas of the home: the clock gives a new clock its look or drops it, the
 * groups open, create, drop and read again their groups and favorites, and the widget area keeps or lets go widgets.
 */
interface GridAreaLinks {
    /** A clock [id] was just added: it gets a config of its own. */
    fun giveNewClockItsConfig(id: String)

    /** The clock [id] left the home: drops its config and returns what puts it back, or null. */
    fun dropClockConfig(id: String): (() -> Unit)?

    /** Opens "Customize group" on the group [id] just added. */
    fun openNewContainerEditor(id: String)

    /** The apps list [id] left the home: erases its favorites and returns what puts them back. */
    fun dropFavoritesList(id: String): () -> Unit

    /** Erases the groups among [items] and returns what puts them back. */
    fun dropContainers(items: List<LauncherItemState>): DroppedContainers

    /** Creates the group [id] when it was never saved and shows it. */
    suspend fun ensureContainerShown(id: String)

    /** Reads every group again. */
    fun loadContainers()

    /**
     * The "Widgets" groups among [items] left the home: drops them and returns what puts them back. A group still on
     * a grid, or any removal during the grid edit, is left alone.
     */
    fun dropWidgetGroups(items: List<LauncherItemState>): DroppedWidgetGroups

    /** Offers [undo] with [message] while [widgetIds] keep their host ids; once the offer is gone they are let go. */
    fun offerUndoHoldingWidgets(message: TextResource, widgetIds: List<Int>, undo: () -> Unit)

    /** Queues [ids] for the widget host to delete: nothing shows them anymore. */
    fun releaseWidgets(ids: List<Int>)
}

/** What the grid area tells the onboarding: the person saved the grid edit on their own, with no task pending. */
fun interface GridOnboardingLinks {
    fun completeLayoutOnOwnSave()
}

/** What the grid area tells the home when the layouts were read; [isEveryLayoutRead] is false when one failed. */
fun interface GridReadLinks {
    fun markGridRead(isEveryLayoutRead: Boolean)
}

/**
 * What the grid area tells the widget area when the grid edit was saved: the "Widgets" groups it took from both
 * layouts ([before] is the layout the edit started from) are let go, since the saved edit has no undo.
 */
fun interface GridSaveLinks {
    fun releaseWidgetGroupsLeftOnSave(before: List<LauncherItemState>)
}

/** What the home reads as soon as the saved layouts are on screen for the first time: the groups and the widgets. */
fun interface GridOpenedLinks {
    fun readWhatTheGridHolds()
}
