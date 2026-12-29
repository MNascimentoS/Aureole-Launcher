package dev.mnascimentos.aureole.feature.home.components.widgets.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.widgets.model.dotsAfterChange
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState

/** Fills both orientations of a group; landscape inherits the portrait value until it is toggled. */
internal fun HomeViewModel.putDots(dotsMap: MutableMap<String, Boolean>, stackId: String) {
    val portraitKey = widgetDotsKey(stackId, isLandscape = false)
    val landscapeKey = widgetDotsKey(stackId, isLandscape = true)
    dotsMap[portraitKey] = widgetRepository.getWidgetDotsState(portraitKey)
    dotsMap[landscapeKey] = widgetRepository.getWidgetDotsState(landscapeKey, fallbackKey = portraitKey)
}

/**
 * Turns the dots of [stackId] on or off as it goes from [before] to [after] widgets,
 * in portrait and landscape; a change that crosses no turn keeps what the user chose.
 */
internal fun HomeViewModel.applyDotsRule(stackId: String, before: Int, after: Int) {
    val portraitKey = widgetDotsKey(stackId, isLandscape = false)
    val updates = listOf(portraitKey, widgetDotsKey(stackId, isLandscape = true)).associateWith { key ->
        val fallback = portraitKey.takeIf { it != key }
        val current = widgetsState.value.widgetStackDots[key] ?: widgetRepository.getWidgetDotsState(key, fallback)
        dotsAfterChange(before, after, current)
    }.filter { (key, value) -> widgetsState.value.widgetStackDots[key] != value }
    if (updates.isEmpty()) return
    updates.forEach { (key, value) -> widgetRepository.setWidgetDotsState(key, value) }
    updateWidgetsState { it.copy(widgetStackDots = it.widgetStackDots + updates) }
}

/** The dots of [stackId] in both orientations, as they are now: to put back with [restoreDots]. */
internal fun HomeViewModel.dotsOf(stackId: String): Map<String, Boolean> {
    val dots = mutableMapOf<String, Boolean>()
    putDots(dots, stackId)
    return dots + widgetsState.value.widgetStackDots.filterKeys { it in dots }
}

/** Puts back the [dots] read by [dotsOf], e.g. when a removal is undone. */
internal fun HomeViewModel.restoreDots(dots: Map<String, Boolean>) {
    dots.forEach { (key, value) -> widgetRepository.setWidgetDotsState(key, value) }
    updateWidgetsState { it.copy(widgetStackDots = it.widgetStackDots + dots) }
}
