package dev.mnascimentos.aureole.core.data.repository

import androidx.core.content.edit
import dev.mnascimentos.aureole.core.data.model.SavedWidgetStack
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey

/**
 * Erases the widget ids and the dots (portrait and landscape) of the group [stackId] and returns what it had,
 * for [restoreStack] to write back.
 */
fun WidgetRepository.dropStack(stackId: String): SavedWidgetStack {
    val dotsKeys = listOf(widgetDotsKey(stackId, isLandscape = false), widgetDotsKey(stackId, isLandscape = true))
    val saved = SavedWidgetStack(
        stackId = stackId,
        widgetIds = getWidgetIdsForStack(stackId),
        dots = dotsKeys
            .filter { prefs.contains("${WidgetRepository.KEY_WIDGET_DOTS_PREFIX}_$it") }
            .associateWith { prefs.getBoolean("${WidgetRepository.KEY_WIDGET_DOTS_PREFIX}_$it", true) }
    )
    prefs.edit {
        remove("${WidgetRepository.KEY_WIDGET_IDS_PREFIX}_$stackId")
        dotsKeys.forEach { remove("${WidgetRepository.KEY_WIDGET_DOTS_PREFIX}_$it") }
    }
    return saved
}

/** Writes back a group erased by [dropStack]. */
fun WidgetRepository.restoreStack(saved: SavedWidgetStack) {
    saveWidgetIdsForStack(saved.stackId, saved.widgetIds)
    saved.dots.forEach { (key, value) -> setWidgetDotsState(key, value) }
}

/** Every widget id some saved group or the widget row holds, including groups no longer on the grid. */
fun WidgetRepository.getAllSavedWidgetIds(): Set<Int> =
    prefs.all
        .filterKeys {
            it == WidgetRepository.KEY_TOP_WIDGET_IDS || it.startsWith("${WidgetRepository.KEY_WIDGET_IDS_PREFIX}_")
        }
        .values
        .flatMap { value -> (value as? String).orEmpty().split(",").mapNotNull { it.toIntOrNull() } }
        .toSet()
