package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.repository.HomeChange
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.launch.LaunchRequest
import dev.mnascimentos.aureole.feature.home.components.containers.area.GroupsAreaLinks

/**
 * The other areas as the groups area sees them: [placeItem] stands for the grid placing an item (null: no room);
 * everything asked is recorded. A widget undo is recorded with its ids and can be run or let go.
 */
class FakeGroupsAreaLinks(var placeItem: (LauncherItemType) -> String? = { null }) : GroupsAreaLinks {
    val placed = mutableListOf<LauncherItemType>()
    val savedLayouts = mutableListOf<Pair<List<LauncherItemState>, Boolean>>()
    val deletedGridItems = mutableListOf<String>()
    val notAdded = mutableListOf<LauncherItemState>()
    val containerTasks = mutableListOf<Boolean>()
    val launches = mutableListOf<LaunchRequest>()
    val released = mutableListOf<Int>()
    val heldForUndo = mutableListOf<Pair<TextResource, List<Int>>>()
    private val widgetUndos = mutableListOf<() -> Unit>()
    var appsRefreshed = 0
        private set

    override fun placeNewGridItem(type: LauncherItemType, alwaysNewId: Boolean): String? {
        placed += type
        return placeItem(type)
    }

    override fun saveGridItems(items: List<LauncherItemState>, isLandscape: Boolean) {
        savedLayouts += items to isLandscape
    }

    override fun takeOffGrid(id: String): HomeChange {
        deletedGridItems += id
        return HomeChange()
    }

    override fun showContainerNotAdded(item: LauncherItemState) {
        notAdded += item
    }

    override fun confirmContainerTaskOnSave(hasItems: Boolean) {
        containerTasks += hasItems
    }

    override fun refreshApps() {
        appsRefreshed++
    }

    override fun launch(request: LaunchRequest) {
        launches += request
    }

    override fun releaseWidgets(ids: List<Int>) {
        released += ids
    }

    override fun offerUndoHoldingWidgets(message: TextResource, widgetIds: List<Int>, undo: () -> Unit) {
        heldForUndo += message to widgetIds
        widgetUndos += undo
    }

    /** Runs the last widget undo offered. */
    fun undoLastWidget() = widgetUndos.last()()
}
