package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.data.model.SavedWidgetStack
import dev.mnascimentos.aureole.core.data.repository.WidgetStackStorage
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey

/** The saved widget groups in memory, with the same fallbacks as the real repository. */
class FakeWidgetStackStorage : WidgetStackStorage {
    val stacks = mutableMapOf<String, List<Int>>()
    val dots = mutableMapOf<String, Boolean>()
    var rowHeight = DEFAULT_ROW_HEIGHT

    override fun getWidgetIdsForStack(stackId: String): List<Int> = stacks[stackId].orEmpty()

    override fun saveWidgetIdsForStack(stackId: String, ids: List<Int>) {
        stacks[stackId] = ids
    }

    override fun getSavedWidgetRowHeight(): Float = rowHeight

    override fun saveWidgetRowHeight(heightDp: Float) {
        rowHeight = heightDp
    }

    override fun getWidgetDotsState(key: String, fallbackKey: String?): Boolean =
        dots[key] ?: fallbackKey?.let { dots[it] } ?: true

    override fun setWidgetDotsState(key: String, showDots: Boolean) {
        dots[key] = showDots
    }

    override fun turnDotsOff(stackIds: Collection<String>) {
        stackIds.forEach { id ->
            dots[widgetDotsKey(id, isLandscape = false)] = false
            dots[widgetDotsKey(id, isLandscape = true)] = false
        }
    }

    override fun dropStack(stackId: String): SavedWidgetStack {
        val keys = listOf(widgetDotsKey(stackId, isLandscape = false), widgetDotsKey(stackId, isLandscape = true))
        val saved = SavedWidgetStack(
            stackId = stackId,
            widgetIds = getWidgetIdsForStack(stackId),
            dots = keys.filter { it in dots }.associateWith { dots.getValue(it) }
        )
        stacks.remove(stackId)
        keys.forEach { dots.remove(it) }
        return saved
    }

    override fun restoreStack(saved: SavedWidgetStack) {
        saveWidgetIdsForStack(saved.stackId, saved.widgetIds)
        saved.dots.forEach { (key, value) -> setWidgetDotsState(key, value) }
    }

    override fun getAllSavedWidgetIds(): Set<Int> = stacks.values.flatten().toSet()

    private companion object {
        const val DEFAULT_ROW_HEIGHT = 160f
    }
}
