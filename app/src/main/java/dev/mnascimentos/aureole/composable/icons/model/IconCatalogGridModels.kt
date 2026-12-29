package dev.mnascimentos.aureole.composable.icons.model

import dev.mnascimentos.aureole.core.designsystem.icons.AureoleIconCatalog
import dev.mnascimentos.aureole.core.designsystem.icons.AureoleIconCategory
import dev.mnascimentos.aureole.core.designsystem.icons.AureoleIconEntry

/** Columns of the icon catalog grid. */
const val ICON_GRID_COLUMNS = 5

/**
 * One cell of the catalog grid: the name of a category (spans the whole row), the name of the suggested group on
 * top, or one icon ([Icon.isSuggested] when it sits in that group, so the same icon can show twice).
 */
sealed interface IconGridItem {
    data class Header(val category: AureoleIconCategory) : IconGridItem

    data object SuggestedHeader : IconGridItem

    data class Icon(val entry: AureoleIconEntry, val isSuggested: Boolean = false) : IconGridItem
}

/** Icons suggested above the catalog, as its first category: their [keys] under the name [label]. */
data class IconGridSuggestions(val label: String, val keys: List<String>)

/**
 * The grid cells: the [suggested] icons first (keys that resolve to no icon left out, no repeats) under their own
 * header, then for each category its [IconGridItem.Header] followed by its icons, in catalog order.
 */
fun iconGridItems(
    entries: List<AureoleIconEntry> = AureoleIconCatalog.entries,
    suggested: List<String> = emptyList()
): List<IconGridItem> {
    val top = suggested.mapNotNull(AureoleIconCatalog::entryFor).distinctBy { it.key }
    val head = if (top.isEmpty()) {
        emptyList()
    } else {
        listOf(IconGridItem.SuggestedHeader) + top.map { IconGridItem.Icon(it, isSuggested = true) }
    }
    return head + AureoleIconCategory.entries.flatMap { category ->
        val icons = entries.filter { it.category == category }
        if (icons.isEmpty()) {
            emptyList()
        } else {
            listOf(IconGridItem.Header(category)) + icons.map { IconGridItem.Icon(it) }
        }
    }
}

/** True when the grid starts with the suggested group. */
fun iconGridHasSuggestions(items: List<IconGridItem>): Boolean = items.firstOrNull() == IconGridItem.SuggestedHeader

/** Categories that have icons, in the order of their headers (the chips). */
fun iconGridCategories(items: List<IconGridItem>): List<AureoleIconCategory> =
    items.filterIsInstance<IconGridItem.Header>().map { it.category }

/** Index of the header of [category] in [items]; 0 when it has none. */
fun iconGridHeaderIndex(items: List<IconGridItem>, category: AureoleIconCategory): Int =
    items.indexOfFirst { it is IconGridItem.Header && it.category == category }.coerceAtLeast(0)

/**
 * Category the cell at [index] belongs to: the one of the nearest header at or above it; null in the suggested group
 * (or an empty grid).
 */
fun iconGridCategoryAt(items: List<IconGridItem>, index: Int): AureoleIconCategory? {
    val last = index.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val header = (last downTo 0).asSequence().mapNotNull { items.getOrNull(it) }.firstOrNull { it.isHeader() }
    return when (header) {
        is IconGridItem.Header -> header.category
        IconGridItem.SuggestedHeader -> null
        else -> (items.firstOrNull() as? IconGridItem.Icon)?.entry?.category
    }
}

/** True for the name of a group (a category or the suggested one), which spans the whole row. */
fun IconGridItem.isHeader(): Boolean = this !is IconGridItem.Icon

/**
 * Cell the grid opens on: the top when it starts with the suggested group (the marked icon is among them), else the
 * header of the category of [selectedKey] (old keys included), else the first one.
 */
fun initialIconGridIndex(items: List<IconGridItem>, selectedKey: String?): Int {
    if (iconGridHasSuggestions(items)) return 0
    val category = AureoleIconCatalog.categoryOf(selectedKey) ?: return 0
    return iconGridHeaderIndex(items, category)
}

/** True when [entry] is the icon [selectedKey] stands for; an old key marks the icon it now resolves to. */
fun isIconSelected(entry: AureoleIconEntry, selectedKey: String?): Boolean =
    selectedKey != null && AureoleIconCatalog.resolveKey(selectedKey) == entry.key

/**
 * Pixels the chip row must scroll so the chip spanning [chipStart]..[chipEnd] sits entirely inside
 * [viewportStart]..[viewportEnd] (all in the row's coordinates). Zero when it is already inside; a chip wider than
 * the viewport lines up with the start.
 */
fun chipScrollDelta(chipStart: Int, chipEnd: Int, viewportStart: Int, viewportEnd: Int): Int = when {
    chipStart < viewportStart -> chipStart - viewportStart
    chipEnd > viewportEnd -> minOf(chipEnd - viewportEnd, chipStart - viewportStart)
    else -> 0
}
