package dev.mnascimentos.aureole.feature.home.components.overlays.model

/**
 * The days of the calendar preview of "App widgets" (RF-18), week by week: null before the first day, so day 1 falls
 * on [firstWeekday] (0 = the first column), then 1 to [days]; the last week is filled with null.
 */
fun calendarWeeks(
    firstWeekday: Int = CustomizeMetrics.SAMPLE_FIRST_WEEKDAY,
    days: Int = CustomizeMetrics.SAMPLE_MONTH_DAYS,
    columns: Int = CustomizeMetrics.WEEK_DAYS
): List<List<Int?>> {
    val cells = List<Int?>(firstWeekday) { null } + (1..days).toList()
    val padded = cells + List(((columns - cells.size % columns) % columns)) { null }
    return padded.chunked(columns)
}
