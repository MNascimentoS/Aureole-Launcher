package dev.mnascimentos.aureole.feature.home.components.widgets.model

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.parseWidgetIds
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.data.repository.isWidgetIdsKey

/** The old widget row keeps its list and dots under this id. */
private const val TOP_WIDGETS_STACK = "top_widgets"

/**
 * What the home read on this launch. [isGridRead] and [isFoldersRead] say the first reads are done; [hasGridFailed]
 * says a layout could not be read (the last good one or the default is on screen instead).
 */
data class HomeReads(
    val isGridRead: Boolean = false,
    val hasGridFailed: Boolean = false,
    val isFoldersRead: Boolean = false
) {
    val isDone: Boolean get() = isGridRead && isFoldersRead

    /** Done, and every layout read well. */
    val isReadWell: Boolean get() = isDone && !hasGridFailed
}

/**
 * Everything the clean-up of widgets nothing uses looks at, taken at one moment.
 *
 * [hostIds] are the ids the widget host holds; [widgetPrefs] the saved widget lists and dots; [layouts] the items
 * of both orientations; [otherUses] every widget held elsewhere (folders, the folder being created, the widget being
 * added, the ones on screen and the ones already queued to go); [cited] the widgets the copies of the home hold, null
 * when a copy could not be read.
 */
data class StrayWidgetsInput(
    val reads: HomeReads,
    val isRestorePending: Boolean,
    val cited: Set<Int>?,
    val hostIds: List<Int>,
    val widgetPrefs: Map<String, *>,
    val layouts: List<LauncherItemState>,
    val otherUses: Set<Int>
)

/** The widgets to let go ([widgetIds]) and the saved keys of groups no layout has anymore ([groupKeys]). */
data class StrayWidgets(
    val widgetIds: List<Int> = emptyList(),
    val groupKeys: List<String> = emptyList()
)

/**
 * The widgets of the host nothing uses, and the keys of the groups gone from both layouts. Nothing at all when a
 * read failed or is not done, when a restore is pending, or when a copy of the home could not be read: then what
 * looks unused may still be someone's.
 */
fun StrayWidgetsInput.strayWidgets(): StrayWidgets {
    if (!reads.isReadWell || isRestorePending || cited == null) return StrayWidgets()
    val groups = layouts.widgetGroupIds().toSet() + TOP_WIDGETS_STACK
    val groupKeys = widgetPrefs.keys.filter { it.isGroupKey() && !it.belongsToAny(groups) }
    val kept = widgetPrefs.filterKeys { isWidgetIdsKey(it) && it !in groupKeys }.values
        .filterIsInstance<String>()
        .flatMap(::parseWidgetIds)
    val inUse = kept.toSet() + otherUses + cited
    return StrayWidgets(widgetIds = hostIds.distinct().filterNot { it in inUse }, groupKeys = groupKeys)
}

private val GROUP_KEY_PREFIXES = listOf(WidgetRepository.KEY_WIDGET_IDS_PREFIX, WidgetRepository.KEY_WIDGET_DOTS_PREFIX)

private fun String.isGroupKey(): Boolean = GROUP_KEY_PREFIXES.any { startsWith("${it}_") }

private fun String.belongsToAny(groups: Set<String>): Boolean = groups.any { group ->
    this == "${WidgetRepository.KEY_WIDGET_IDS_PREFIX}_$group" ||
        listOf(false, true).any { this == "${WidgetRepository.KEY_WIDGET_DOTS_PREFIX}_${widgetDotsKey(group, it)}" }
}
