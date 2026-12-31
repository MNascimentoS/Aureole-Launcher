package dev.mnascimentos.aureole.feature.home.components.widgets.area

import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.repository.WidgetMigrationFlags
import dev.mnascimentos.aureole.core.data.repository.WidgetStackStorage
import dev.mnascimentos.aureole.feature.home.components.widgets.model.migrateSingleWidgets
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.updateWidgetsState

/** The id of the widget row, the first widget group of the home. */
private const val TOP_WIDGETS = "top_widgets"

/** The saved widget groups, read into the widget area on start, after the one-time widget migrations. */
class WidgetLoadLogic(
    private val holder: HomeAreasHolder,
    private val storage: WidgetStackStorage,
    private val flags: WidgetMigrationFlags,
    private val dots: WidgetDotsLogic,
    private val release: WidgetReleaseLogic,
    private val links: WidgetAreaLinks,
) {
    /**
     * Reads the widgets and dots of the widget row and of every widget group of both layouts, then lets go of the
     * host ids nothing uses.
     */
    fun loadWidgetSettings() {
        migrateSingleWidgetsOnce()
        val topIds = storage.getWidgetIdsForStack(TOP_WIDGETS)
        val savedHeight = storage.getSavedWidgetRowHeight()

        val widgetMap = mutableMapOf<String, List<Int>>()
        widgetMap[TOP_WIDGETS] = topIds

        val main = holder.mainState.value
        fun processItem(item: LauncherItemState) {
            if (item.safeType == LauncherItemType.WIDGET_LIST) {
                val stackId = item.safeId
                widgetMap[stackId] = storage.getWidgetIdsForStack(stackId)
            }
            item.safeChildren.forEach { child -> processItem(child) }
        }
        (main.portraitGridItems + main.landscapeGridItems).forEach { item -> processItem(item) }

        // The old global switch is gone: when it was off, every existing group keeps its dots off (once).
        if (flags.consumeLegacyWidgetDotsOff()) storage.turnDotsOff(widgetMap.keys)
        val dotsMap = mutableMapOf<String, Boolean>()
        widgetMap.keys.forEach { stackId -> dots.putDots(dotsMap, stackId) }

        holder.updateWidgetsState {
            it.copy(
                topWidgetIds = topIds,
                widgetStacks = widgetMap,
                widgetRowHeight = savedHeight.dp,
                widgetStackDots = dotsMap
            )
        }
        release.releaseOrphanWidgetIds()
    }

    /**
     * Turns the one-widget items of the saved layouts into "Widgets" groups, once:
     * same id, cell and size, the widget in the group's list and its dots off, in portrait and landscape.
     */
    private fun migrateSingleWidgetsOnce() {
        if (flags.areSingleWidgetsMigrated) return
        val state = holder.mainState.value
        val portrait = state.portraitGridItems.migrateSingleWidgets()
        val landscape = state.landscapeGridItems.migrateSingleWidgets()
        if (portrait.hasChanges) links.saveGridItems(portrait.items, isLandscape = false)
        if (landscape.hasChanges) links.saveGridItems(landscape.items, isLandscape = true)
        val stacks = portrait.stacks + landscape.stacks
        stacks.forEach { (groupId, ids) -> storage.saveWidgetIdsForStack(groupId, ids) }
        storage.turnDotsOff(stacks.keys)
        if (stacks.isNotEmpty()) {
            holder.updateAreas { areas ->
                val main = areas.main
                val migrated = main.copy(portraitGridItems = portrait.items, landscapeGridItems = landscape.items)
                areas.copy(main = migrated.copy(gridItems = if (main.isLandscape) landscape.items else portrait.items))
            }
        }
        flags.areSingleWidgetsMigrated = true
    }
}
