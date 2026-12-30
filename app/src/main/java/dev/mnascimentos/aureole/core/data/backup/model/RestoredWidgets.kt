package dev.mnascimentos.aureole.core.data.backup.model

import dev.mnascimentos.aureole.core.data.model.encodeWidgetIds
import dev.mnascimentos.aureole.core.data.model.parseWidgetIds

/**
 * The widget preferences of a restored home without the widgets this phone does not have: a widget id the system
 * no longer knows ([isBound] false) leaves its stack, so the place shows up empty and the widget can be added again.
 * [isWidgetIdsKey] tells which keys hold a comma separated list of widget ids; any other value stays as it is.
 */
fun withBoundWidgetsOnly(
    values: Map<String, Any>,
    isWidgetIdsKey: (String) -> Boolean,
    isBound: (Int) -> Boolean
): Map<String, Any> = values.mapValues { (key, value) ->
    if (value is String && isWidgetIdsKey(key)) boundWidgetIds(value, isBound) else value
}

/** The comma separated widget ids of [text] without the ones the system no longer knows. */
fun boundWidgetIds(text: String, isBound: (Int) -> Boolean): String =
    encodeWidgetIds(parseWidgetIds(text).filter(isBound))
