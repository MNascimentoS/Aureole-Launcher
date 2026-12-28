package dev.mnascimentos.aureole.core.data.model

private const val WIDGET_ID_SEPARATOR = ","

/** How the `widget_ids` column of `folders` stores the widgets of a folder: host ids, in order, comma separated. */
fun encodeWidgetIds(ids: List<Int>): String = ids.joinToString(WIDGET_ID_SEPARATOR)

/** The widget ids saved by [encodeWidgetIds]; blanks and anything that is not a number are skipped. */
fun parseWidgetIds(text: String?): List<Int> =
    text.orEmpty().split(WIDGET_ID_SEPARATOR).mapNotNull { it.trim().toIntOrNull() }.distinct()
