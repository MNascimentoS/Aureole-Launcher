package dev.mnascimentos.aureole.feature.home.components.widgets.area

import dev.mnascimentos.aureole.core.data.repository.WidgetStackStorage
import dev.mnascimentos.aureole.feature.home.components.widgets.model.dotsAfterChange
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState

/** The dots of the widget groups, portrait and landscape: read, saved and kept in the widget area. */
class WidgetDotsLogic(private val holder: HomeAreasHolder, private val storage: WidgetStackStorage) {

    /** Fills both orientations of a group; landscape inherits the portrait value until it is toggled. */
    fun putDots(dotsMap: MutableMap<String, Boolean>, stackId: String) {
        val portraitKey = widgetDotsKey(stackId, isLandscape = false)
        val landscapeKey = widgetDotsKey(stackId, isLandscape = true)
        dotsMap[portraitKey] = storage.getWidgetDotsState(portraitKey)
        dotsMap[landscapeKey] = storage.getWidgetDotsState(landscapeKey, fallbackKey = portraitKey)
    }

    /**
     * Turns the dots of [stackId] on or off as it goes from [before] to [after] widgets,
     * in portrait and landscape; a change that crosses no turn keeps what the user chose.
     */
    fun applyDotsRule(stackId: String, before: Int, after: Int) {
        val saved = holder.widgetsState.value.widgetStackDots
        val portraitKey = widgetDotsKey(stackId, isLandscape = false)
        val updates = listOf(portraitKey, widgetDotsKey(stackId, isLandscape = true)).associateWith { key ->
            val fallback = portraitKey.takeIf { it != key }
            val current = saved[key] ?: storage.getWidgetDotsState(key, fallback)
            dotsAfterChange(before, after, current)
        }.filter { (key, value) -> saved[key] != value }
        if (updates.isEmpty()) return
        updates.forEach { (key, value) -> storage.setWidgetDotsState(key, value) }
        holder.updateWidgetsState { it.copy(widgetStackDots = it.widgetStackDots + updates) }
    }

    /** The dots of [stackId] in both orientations, as they are now: to put back with [restoreDots]. */
    fun dotsOf(stackId: String): Map<String, Boolean> {
        val dots = mutableMapOf<String, Boolean>()
        putDots(dots, stackId)
        return dots + holder.widgetsState.value.widgetStackDots.filterKeys { it in dots }
    }

    /** Puts back the [dots] read by [dotsOf], e.g. when a removal is undone. */
    fun restoreDots(dots: Map<String, Boolean>) {
        dots.forEach { (key, value) -> storage.setWidgetDotsState(key, value) }
        holder.updateWidgetsState { it.copy(widgetStackDots = it.widgetStackDots + dots) }
    }

    /** Turns the dots of [stackId] on or off in the orientation the home is in now. */
    fun toggleDots(stackId: String) {
        val key = widgetDotsKey(stackId, holder.mainState.value.isLandscape)
        val currentMap = holder.widgetsState.value.widgetStackDots
        val newVal = !(currentMap[key] ?: storage.getWidgetDotsState(key, fallbackKey = stackId))
        holder.updateWidgetsState { it.copy(widgetStackDots = currentMap + (key to newVal)) }
        storage.setWidgetDotsState(key, newVal)
    }
}
