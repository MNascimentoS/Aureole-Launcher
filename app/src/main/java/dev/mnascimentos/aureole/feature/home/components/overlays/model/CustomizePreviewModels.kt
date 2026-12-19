package dev.mnascimentos.aureole.feature.home.components.overlays.model

import dev.mnascimentos.aureole.composable.dialogs.model.FOLDER_ICON_FALLBACK
import kotlin.random.Random

/** How many apps the group and list previews of the widget hub show. */
const val PREVIEW_APPS = 3

/**
 * What the previews with app icons draw (customize-hub-changes RF-05).
 *
 * @property apps The apps drawn from the installed ones: up to [PREVIEW_APPS], never a fake one (D-04 C).
 * @property folderIcon Key of the icon of the preview's folder, drawn from the folder icons.
 */
data class HubPreviewSample<T>(val apps: List<T>, val folderIcon: String)

/**
 * [count] of the installed [apps], drawn with [random]. With fewer than [count] installed it is the ones there are,
 * and none with no app: the preview never completes itself with fake apps (D-04 C).
 */
fun <T> previewApps(apps: List<T>, random: Random, count: Int = PREVIEW_APPS): List<T> =
    apps.shuffled(random).take(count)

/** One of the folder icon [keys], drawn with [random]; the generic folder when there is none. */
fun previewFolderIcon(keys: List<String>, random: Random): String =
    keys.randomOrNull(random) ?: FOLDER_ICON_FALLBACK

/** The draw of one opening of a preview: the same [seed] always gives the same apps and folder icon. */
fun <T> hubPreviewSample(apps: List<T>, folderIcons: List<String>, seed: Int): HubPreviewSample<T> {
    val random = Random(seed)
    return HubPreviewSample(apps = previewApps(apps, random), folderIcon = previewFolderIcon(folderIcons, random))
}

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
