package dev.mnascimentos.aureole.feature.home.components.widgets.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.repository.WidgetStackStorage
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.hasItemOnAnyLayout
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.releasingWidgets
import dev.mnascimentos.aureole.feature.home.components.widgets.model.DroppedWidgetGroups
import dev.mnascimentos.aureole.feature.home.components.widgets.model.backFromUndo
import dev.mnascimentos.aureole.feature.home.components.widgets.model.gridItemIdsInUse
import dev.mnascimentos.aureole.feature.home.components.widgets.model.holdingForUndo
import dev.mnascimentos.aureole.feature.home.components.widgets.model.lettingGoAfterUndo
import dev.mnascimentos.aureole.feature.home.components.widgets.model.orphanWidgetIds
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetGroupIds
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetGroupsLeft
import dev.mnascimentos.aureole.feature.home.components.widgets.model.withWidgetGroups
import dev.mnascimentos.aureole.feature.home.components.widgets.model.withoutWidgetGroups
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.HomeUndoOffers
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The host ids of the widgets: kept while an "Undo" can bring their widget back, and let go (queued for the widget
 * host to delete) once nothing shows them.
 */
class WidgetReleaseLogic(
    private val holder: HomeAreasHolder,
    private val storage: WidgetStackStorage,
    private val dots: WidgetDotsLogic,
    private val links: WidgetAreaLinks,
    private val undoOffers: HomeUndoOffers,
    private val scope: CoroutineScope,
) {
    /**
     * Offers [undo] with [message] while [widgetIds] keep their host ids. Once the offer is gone (it expires or
     * another one replaces it), the ids no widget group shows are let go; undoing keeps them.
     */
    fun offerUndoHoldingWidgets(message: TextResource, widgetIds: List<Int>, undo: () -> Unit) {
        holder.updateWidgetsState { it.holdingForUndo(widgetIds) }
        undoOffers.offerUndo(message, { holder.updateWidgetsState { it.lettingGoAfterUndo(widgetIds) } }) {
            holder.updateWidgetsState { it.backFromUndo(widgetIds) }
            undo()
        }
    }

    /**
     * Erases the "Widgets" groups among [items] (their widget list and dots) and returns what puts them back. A
     * group still on a grid (the other layout, or the layout an edit goes back to), or any removal during the grid
     * edit (which can be cancelled), is left alone. The widgets are only listed: the caller lets them go once nothing
     * can bring the groups back.
     */
    fun dropWidgetGroups(items: List<LauncherItemState>): DroppedWidgetGroups {
        val state = holder.mainState.value
        if (state.isGridEditMode) return DroppedWidgetGroups()
        val stillOnGrid = state.gridItemIdsInUse()
        return eraseWidgetGroups(
            items.widgetGroupIds().filterNot { state.hasItemOnAnyLayout(it) || it in stillOnGrid }
        )
    }

    /**
     * Saving the grid edit: the "Widgets" groups it took from both layouts ([before] is the layout the edit started
     * from) lose their widget list and dots, and their widgets are let go, since the saved edit has no undo.
     */
    fun releaseWidgetGroupsLeftOnSave(before: List<LauncherItemState>) {
        val state = holder.mainState.value
        val left = widgetGroupsLeft(before, state.portraitGridItems + state.landscapeGridItems)
        releaseWidgets(eraseWidgetGroups(left).widgetIds)
    }

    /**
     * Lets go of the host ids nothing uses: no saved group, no folder, not the widget being added and not waiting
     * for an "Undo". Clears what earlier versions left behind when a widget or a group was removed.
     */
    fun releaseOrphanWidgetIds() {
        // Read first: an id allocated after this is never in the list.
        val hostIds = links.hostWidgetIds()
        if (hostIds.isEmpty()) return
        scope.launch {
            val inFolders = links.folderWidgetIds()
            val inUse = storage.getAllSavedWidgetIds() + inFolders
            releaseWidgets(orphanWidgetIds(hostIds, inUse, holder.widgetsState.value))
        }
    }

    /** Queues [ids] for the widget host to delete: nothing shows them anymore. */
    fun releaseWidgets(ids: List<Int>) {
        holder.updateWidgetsState { it.releasingWidgets(ids) }
    }

    private fun eraseWidgetGroups(groupIds: List<String>): DroppedWidgetGroups {
        if (groupIds.isEmpty()) return DroppedWidgetGroups()
        val shown = groupIds.flatMap { holder.widgetsState.value.widgetStacks[it].orEmpty() }
        val savedDots = groupIds.fold(emptyMap<String, Boolean>()) { all, id -> all + dots.dotsOf(id) }
        val saved = groupIds.map { storage.dropStack(it) }
        holder.updateWidgetsState { it.withoutWidgetGroups(groupIds) }
        return DroppedWidgetGroups(widgetIds = (saved.flatMap { it.widgetIds } + shown).distinct()) {
            saved.forEach { storage.restoreStack(it) }
            holder.updateWidgetsState { it.withWidgetGroups(saved, savedDots) }
        }
    }
}
