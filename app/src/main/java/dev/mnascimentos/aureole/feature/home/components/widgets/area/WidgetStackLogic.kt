package dev.mnascimentos.aureole.feature.home.components.widgets.area

import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.repository.WidgetStackStorage
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.widgets.model.getWidgetIdsForStack
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.HomeUndoOffers
import dev.mnascimentos.aureole.feature.home.extensions.offerUndo
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState

/** The id of the widget row, the first widget group of the home. */
private const val TOP_WIDGETS = "top_widgets"

/** The widgets of each group and of the widget row: add, remove and reorder, saved at once, with their undos. */
class WidgetStackLogic(
    private val holder: HomeAreasHolder,
    private val storage: WidgetStackStorage,
    private val dots: WidgetDotsLogic,
    private val release: WidgetReleaseLogic,
    private val undoOffers: HomeUndoOffers,
) {
    /** The group a widget action is for: [targetStackId], the one the picker or sheet is for, or the widget row. */
    fun resolveTargetStackId(targetStackId: String?): String {
        val widgets = holder.widgetsState.value
        return targetStackId
            ?: widgets.targetWidgetStackId
            ?: widgets.activeWidgetStackBottomSheet?.stackId
            ?: holder.mainState.value.editingGridItem?.id
            ?: TOP_WIDGETS
    }

    /** Adds [widgetId] at the end of the group it is for, when it is not there yet. */
    fun addWidgetToStack(widgetId: Int, targetStackId: String?) {
        val stackId = resolveTargetStackId(targetStackId)
        val currentMap = holder.widgetsState.value.widgetStacks
        val currentList = currentMap[stackId] ?: holder.widgetsState.value.getWidgetIdsForStack(stackId)
        if (currentList.contains(widgetId)) return
        val newList = currentList + widgetId
        val updatedMap = currentMap + (stackId to newList)
        holder.updateWidgetsState {
            it.copy(
                widgetStacks = updatedMap,
                topWidgetIds = if (stackId == TOP_WIDGETS) newList else it.topWidgetIds,
                targetWidgetStackId = null
            )
        }
        storage.saveWidgetIdsForStack(stackId, newList)
        dots.applyDotsRule(stackId, before = currentList.size, after = newList.size)
    }

    /** Takes [widgetId] out of the group it is for. */
    fun removeWidgetId(widgetId: Int, targetStackId: String?) {
        val stackId = resolveTargetStackId(targetStackId)
        val currentMap = holder.widgetsState.value.widgetStacks
        val currentList = currentMap[stackId] ?: holder.widgetsState.value.getWidgetIdsForStack(stackId)
        val newList = currentList - widgetId
        val updatedMap = currentMap + (stackId to newList)
        holder.updateWidgetsState {
            it.copy(
                widgetStacks = updatedMap,
                topWidgetIds = if (stackId == TOP_WIDGETS) newList else it.topWidgetIds
            )
        }
        storage.saveWidgetIdsForStack(stackId, newList)
        dots.applyDotsRule(stackId, before = currentList.size, after = newList.size)
    }

    /** Saves [newWidgetIds] as the widgets of the group it is for, in that order. */
    fun reorderWidgets(newWidgetIds: List<Int>, targetStackId: String?) {
        val stackId = resolveTargetStackId(targetStackId)
        val updatedMap = holder.widgetsState.value.widgetStacks + (stackId to newWidgetIds)
        holder.updateWidgetsState {
            it.copy(
                widgetStacks = updatedMap,
                topWidgetIds = if (stackId == TOP_WIDGETS) newWidgetIds else it.topWidgetIds
            )
        }
        storage.saveWidgetIdsForStack(stackId, newWidgetIds)
    }

    /**
     * Takes [widgetId] out of the stack and offers "Undo", which puts the stack back as it was. The widget keeps its
     * host id while the offer lasts, so undoing brings the same widget back; after it, the id is let go. Nothing
     * happens (and no undo is offered) when the widget is not in the stack.
     */
    fun removeWidgetWithUndo(widgetId: Int, targetStackId: String?) {
        val stackId = resolveTargetStackId(targetStackId)
        val previous = currentWidgetIds(stackId)
        if (widgetId !in previous) return
        val previousDots = dots.dotsOf(stackId)
        removeWidgetId(widgetId, stackId)
        // Undo puts the widget back and the dots as they were, before the removal turned them off.
        release.offerUndoHoldingWidgets(TextResource.fromResId(R.string.home_undo_widget_removed), listOf(widgetId)) {
            reorderWidgets(previous, stackId)
            dots.restoreDots(previousDots)
        }
    }

    /**
     * Saves [newWidgetIds] as the order of the stack and offers "Undo", which restores the previous order. Call it
     * once per gesture (when the drag ends), not at every swap. An unchanged order offers no undo.
     */
    fun reorderWidgetsWithUndo(newWidgetIds: List<Int>, targetStackId: String?) {
        val stackId = resolveTargetStackId(targetStackId)
        val previous = currentWidgetIds(stackId)
        if (previous == newWidgetIds) return
        reorderWidgets(newWidgetIds, stackId)
        undoOffers.offerUndo(TextResource.fromResId(R.string.home_undo_widget_order_changed)) {
            reorderWidgets(previous, stackId)
        }
    }

    /** Shows the widget row at [height] and saves it. */
    fun setWidgetRowHeight(height: Dp) {
        holder.updateWidgetsState { it.copy(widgetRowHeight = height) }
        storage.saveWidgetRowHeight(height.value)
    }

    private fun currentWidgetIds(stackId: String): List<Int> = holder.widgetsState.value.getWidgetIdsForStack(stackId)
}
