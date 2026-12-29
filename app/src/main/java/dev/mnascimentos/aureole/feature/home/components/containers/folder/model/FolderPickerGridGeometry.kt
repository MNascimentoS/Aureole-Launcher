package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.mnascimentos.aureole.core.search.normalizeForSearch

/** Layout restrictions of the picker's alphabet that no spacing token covers. */
object FolderPickerMetrics {
    /** Distance between two letters: fixed, so the strip stays under the thumb however tall the grid is. */
    val LetterStep = 20.dp

    /** Air under the last letter, at the bottom of the grid. */
    val LetterBottomGap = 8.dp

    /** Width of the alphabet column next to the grid. */
    val AlphabetGutter = 24.dp
    val LetterSize = 11.sp

    /** Pill of the chosen apps above the search field. */
    val PillHeight = 40.dp

    /** The open tray (the card "In the folder"): the pill's background grows up to it from its base. */
    val TrayCardHeight = 120.dp
    val PillIconOverlap = 8.dp
    const val PillIconCount = 5

    /** The "Done" button that closes the open tray. */
    val TrayDoneWidth = 60.dp
    val TrayDoneHeight = 28.dp
}

/** Pill <-> card of the tray: what leaves fades out in this time, while the background grows. */
const val TRAY_FADE_OUT_MS = 120

/** What arrives fades in in this time, after [TRAY_FADE_IN_DELAY_MS]. */
const val TRAY_FADE_IN_MS = 200
const val TRAY_FADE_IN_DELAY_MS = 150

/** Letter of the scrubber that gathers every label that does not start with a letter. */
const val NON_LETTER_BUCKET = '#'

/** Test tag of the browse grid, where the hold-and-slide gesture lives. */
const val FOLDER_PICKER_GRID_TEST_TAG = "folder_picker_grid"

/** Test tag of the picker's alphabet column, pinned at the bottom of the grid. */
const val FOLDER_PICKER_SCRUBBER_TEST_TAG = "folder_picker_scrubber"

private const val REMAINING_CELL_KEY_PREFIX = "rem_"

/** Lazy key of the grid cell of an app that is not in the folder. */
fun remainingCellKey(pkg: String): String = REMAINING_CELL_KEY_PREFIX + pkg

/** Package behind a picker lazy key, or null for headers and any other item. */
fun packageOfPickerKey(key: Any): String? {
    val text = key as? String ?: return null
    return if (text.startsWith(REMAINING_CELL_KEY_PREFIX)) text.removePrefix(REMAINING_CELL_KEY_PREFIX) else null
}

/**
 * Bounds of one visible lazy item, in pixels relative to the top start of the grid, as
 * `LazyGridState.layoutInfo.visibleItemsInfo` gives them.
 */
data class PickerCellBounds(
    val key: Any,
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int
)

/** Package of the app under ([x], [y]), or null when the point is on a header, a gap or outside the grid. */
fun hitTestCell(x: Float, y: Float, visibleItems: List<PickerCellBounds>): String? {
    val hit = visibleItems.firstOrNull { item ->
        x >= item.x && x < item.x + item.width && y >= item.y && y < item.y + item.height
    } ?: return null
    return packageOfPickerKey(hit.key)
}

/**
 * How far to scroll this frame while a selection drag sits near an edge: negative near the top, positive
 * near the bottom, growing up to [maxStepPx] as the finger goes deeper into the [edgePx] band.
 */
fun edgeAutoScrollDelta(y: Float, viewportHeight: Float, edgePx: Float, maxStepPx: Float): Float {
    if (viewportHeight <= 0f || edgePx <= 0f) return 0f
    val bottomEdge = viewportHeight - edgePx
    return when {
        y < edgePx -> -maxStepPx * ((edgePx - y) / edgePx).coerceAtMost(1f)
        y > bottomEdge -> maxStepPx * ((y - bottomEdge) / edgePx).coerceAtMost(1f)
        else -> 0f
    }
}

/** Scrubber letter of [label]: its first letter without accents, or [NON_LETTER_BUCKET]. */
fun scrubberLetterOf(label: String): Char {
    val first = normalizeForSearch(label.trim()).firstOrNull() ?: return NON_LETTER_BUCKET
    return if (first.isLetter()) first.uppercaseChar() else NON_LETTER_BUCKET
}

/**
 * First lazy index of each scrubber letter in [items], in the order the letters first appear. [offset] is
 * the lazy index of the first item, so the result can be fed straight to `scrollToItem`.
 */
fun <T> letterIndex(items: List<T>, offset: Int = 0, label: (T) -> String): Map<Char, Int> {
    val index = LinkedHashMap<Char, Int>()
    items.forEachIndexed { position, item ->
        index.getOrPut(scrubberLetterOf(label(item))) { offset + position }
    }
    return index
}

/** Order of the apps in the grid: alphabetical, ignoring case and accents. */
fun <T> sortedForPickerGrid(items: List<T>, label: (T) -> String): List<T> =
    items.sortedBy { normalizeForSearch(label(it)) }

/** Lazy index of the first grid cell: nothing comes before it (the drag hint lives in the empty tray). */
const val FIRST_GRID_CELL_INDEX = 0

/**
 * Share of a grid [gridHeightPx] tall that the alphabet column takes when it is pinned at the bottom with a fixed
 * [stepPx] per letter and [bottomPx] of air under the last one. A grid shorter than that gets the whole height, so
 * the step shrinks to fit instead of the letters overflowing.
 */
fun pickerScrubberFraction(gridHeightPx: Float, letterCount: Int, stepPx: Float, bottomPx: Float): Float {
    if (gridHeightPx <= 0f || letterCount <= 0) return 1f
    return ((letterCount * stepPx + bottomPx) / gridHeightPx).coerceIn(0f, 1f)
}
