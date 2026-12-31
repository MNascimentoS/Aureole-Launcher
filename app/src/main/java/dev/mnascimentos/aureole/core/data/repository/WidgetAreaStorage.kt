package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.model.SavedWidgetStack

/** What the widget area of the home reads and writes of the saved widget groups ([WidgetRepository]). */
interface WidgetStackStorage {
    /** The widget ids of the group [stackId]; the widget row falls back to its old list. */
    fun getWidgetIdsForStack(stackId: String): List<Int>

    /** Saves [ids] as the widgets of the group [stackId]. */
    fun saveWidgetIdsForStack(stackId: String, ids: List<Int>)

    /** The saved height of the widget row, in dp. */
    fun getSavedWidgetRowHeight(): Float

    /** Saves the height of the widget row, in dp. */
    fun saveWidgetRowHeight(heightDp: Float)

    /** Reads the dots of [key]; when it was never saved, inherits [fallbackKey] (or on). */
    fun getWidgetDotsState(key: String, fallbackKey: String? = null): Boolean

    /** Saves the dots of [key]. */
    fun setWidgetDotsState(key: String, showDots: Boolean)

    /** Saves the dots off, portrait and landscape, of every group in [stackIds]. */
    fun turnDotsOff(stackIds: Collection<String>)

    /** Erases the widgets and dots of the group [stackId] and returns what it had. */
    fun dropStack(stackId: String): SavedWidgetStack

    /** Writes back a group erased by [dropStack]. */
    fun restoreStack(saved: SavedWidgetStack)

    /** Every widget id some saved group or the widget row holds. */
    fun getAllSavedWidgetIds(): Set<Int>
}

/**
 * [WidgetStackStorage] over the real [repository]. A class of its own because the repository, which also lists the
 * widgets the system offers, has no room for more functions.
 */
class WidgetRepositoryStackStorage(private val repository: WidgetRepository) : WidgetStackStorage {
    override fun getWidgetIdsForStack(stackId: String): List<Int> = repository.getWidgetIdsForStack(stackId)

    override fun saveWidgetIdsForStack(stackId: String, ids: List<Int>) =
        repository.saveWidgetIdsForStack(stackId, ids)

    override fun getSavedWidgetRowHeight(): Float = repository.getSavedWidgetRowHeight()

    override fun saveWidgetRowHeight(heightDp: Float) = repository.saveWidgetRowHeight(heightDp)

    override fun getWidgetDotsState(key: String, fallbackKey: String?): Boolean =
        repository.getWidgetDotsState(key, fallbackKey)

    override fun setWidgetDotsState(key: String, showDots: Boolean) = repository.setWidgetDotsState(key, showDots)

    override fun turnDotsOff(stackIds: Collection<String>) = repository.turnDotsOff(stackIds)

    override fun dropStack(stackId: String): SavedWidgetStack = repository.dropStack(stackId)

    override fun restoreStack(saved: SavedWidgetStack) = repository.restoreStack(saved)

    override fun getAllSavedWidgetIds(): Set<Int> = repository.getAllSavedWidgetIds()
}

/** The one-time widget migrations the widget area runs on start ([WidgetSettings]). */
interface WidgetMigrationFlags {
    /** Whether the one-widget items of the home were already turned into "Widgets" groups. */
    var areSingleWidgetsMigrated: Boolean

    /** True, once, when the removed global dots switch was saved as off. */
    fun consumeLegacyWidgetDotsOff(): Boolean
}

/** What the system area of the home keeps of the release notes seen ([SystemSettings]). */
interface ReleaseNotesStorage {
    /** The build whose notes were last seen; 0 before any. */
    var lastSeenVersionCode: Int

    /** "x.y.z" of the last release note seen; null before any. */
    var lastSeenReleaseNotesVersion: String?
}
