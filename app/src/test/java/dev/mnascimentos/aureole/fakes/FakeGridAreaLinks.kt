package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.widgets.model.DroppedWidgetGroups
import dev.mnascimentos.aureole.feature.home.grid.area.GridAreaLinks

/**
 * The other areas as the grid area sees them: everything asked is recorded. What a dropped item gives back
 * ([groupWidgets]) is set by the test, and each restore is recorded in [restored]; the widget
 * undos offered are kept in [widgetUndos].
 */
class FakeGridAreaLinks : GridAreaLinks {
    val newClocks = mutableListOf<String>()
    val droppedClocks = mutableListOf<String>()
    val openedEditors = mutableListOf<String>()
    val forgottenLists = mutableListOf<String>()
    val shownContainers = mutableListOf<String>()
    val released = mutableListOf<Int>()
    val heldForUndo = mutableListOf<Pair<TextResource, List<Int>>>()
    val restored = mutableListOf<String>()
    val widgetUndos = mutableListOf<() -> Unit>()
    var groupWidgets: List<Int> = emptyList()
    var containerLoads = 0
        private set
    var groupRefreshes = 0
        private set

    override fun giveNewClockItsConfig(id: String) {
        newClocks += id
    }

    override fun dropClockConfig(id: String): (() -> Unit) {
        droppedClocks += id
        return { restored += "clock:$id" }
    }

    override fun openNewContainerEditor(id: String) {
        openedEditors += id
    }

    override fun showFavorites(favorites: Map<String, List<String>?>) =
        favorites.forEach { (id, apps) -> if (apps == null) forgottenLists += id else restored += "favorites:$id" }

    override suspend fun refreshGroups() {
        groupRefreshes++
    }

    override suspend fun ensureContainerShown(id: String) {
        shownContainers += id
    }

    override fun loadContainers() {
        containerLoads++
    }

    override fun dropWidgetGroups(items: List<LauncherItemState>): DroppedWidgetGroups =
        DroppedWidgetGroups(groupWidgets) { restored += "widgets" }

    override fun offerUndoHoldingWidgets(message: TextResource, widgetIds: List<Int>, undo: () -> Unit) {
        heldForUndo += message to widgetIds
        widgetUndos += undo
    }

    override fun releaseWidgets(ids: List<Int>) {
        released += ids
    }
}
