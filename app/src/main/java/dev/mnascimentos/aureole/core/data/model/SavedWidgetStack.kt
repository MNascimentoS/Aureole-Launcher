package dev.mnascimentos.aureole.core.data.model

/**
 * What a widget group had saved when it was dropped: its widget ids and the dots it had saved, by dots key
 * (portrait and landscape). A key never saved is left out, so putting it back keeps the default.
 */
data class SavedWidgetStack(
    val stackId: String,
    val widgetIds: List<Int>,
    val dots: Map<String, Boolean>
)
