package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.db.HomeLayoutDao
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.telemetry.DefaultTelemetryLogger
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.StateFlow
import timber.log.Timber

private const val TAG = "GridRepository"

/** Which layout a read returned: the saved one, the last one that read well, or the default. */
enum class GridSource { Read, LastGood, Default }

/** The [items] of one orientation and the [source] they came from. */
data class GridReadResult(val items: List<LauncherItemState>, val source: GridSource)

/**
 * The home grid of both orientations. [load] reads it from the database once, off the main thread; from then on every
 * read comes from memory and every save changes the memory at once and goes to the database in the line of the home
 * writes. Until [load] is done nothing can be saved, so a grid not read yet is never overwritten.
 */
class GridRepository(
    context: Context,
    private val telemetry: TelemetryLogger = DefaultTelemetryLogger(),
    dao: HomeLayoutDao = AppDatabase.getInstance(context).homeLayoutDao(),
    queue: HomeWriteQueue = HomeWriteQueue(),
    recovery: StateFlow<DatabaseRecoveryState> = AppDatabase.recovery
) {

    private val codec = GridLayoutCodec()
    private val memory = HomeLayoutMemory(dao, queue, GridLayoutImport(context, dao) { recovery.value }, recovery)

    /** Whether the saved layouts are in memory. */
    val isLoaded: Boolean get() = memory.isLoaded

    /**
     * Brings the layouts of an older version into the database, if there are any, and reads them all. Later calls
     * return at once. While the database could not be recovered it waits for the person to decide what to do. Throws
     * when the database refuses, and the next call tries again.
     */
    suspend fun load() = memory.load()

    /** Reads the layouts again, after the whole home was restored from a copy. */
    suspend fun reload() = memory.reload()

    fun getGridItems(isLandscape: Boolean = false, isLeftHanded: Boolean = false): List<LauncherItemState> =
        readGridItems(isLandscape, isLeftHanded).items

    /**
     * Reads one orientation. A layout that reads well is also kept as the last good one. One that cannot be read is
     * copied aside (never overwritten by a save) and the last good one, or else the default, is returned.
     * Before [load] there is nothing to show: it returns no items, never the default layout.
     */
    fun readGridItems(isLandscape: Boolean = false, isLeftHanded: Boolean = false): GridReadResult {
        val saved = memory[isLandscape] ?: return GridReadResult(emptyList(), GridSource.Read)
        val defaults = { GridDefaults.getDefaultGridItems(isLandscape, isLeftHanded) }
        val json = saved.itemsJson
        if (json.isNullOrBlank()) {
            return GridReadResult(defaults(), GridSource.Read)
        }
        return runCatching { codec.decode(json, defaults) }
            .onSuccess {
                val good = codec.encode(it.items)
                if (memory.keepAsLastGood(isLandscape, json, good, it.isMigrated)) writeLayouts()
            }
            .map { GridReadResult(it.items, GridSource.Read) }
            .getOrElse { e -> unreadable(json, e, isLandscape, defaults) }
    }

    private fun unreadable(
        json: String,
        e: Throwable,
        isLandscape: Boolean,
        defaults: () -> List<LauncherItemState>
    ): GridReadResult {
        Timber.tag(TAG).w(e, "Failed to parse or sanitize grid items JSON")
        telemetry.logHandledFailure("grid_read", e.javaClass.simpleName)
        if (memory.change(isLandscape) { it.copy(unreadableJson = json) }) writeLayouts()
        val lastGood = memory[isLandscape]?.lastGoodJson?.takeIf { it.isNotBlank() }
            ?.let { runCatching { codec.decode(it, defaults).items }.getOrNull() }
        return if (lastGood != null) {
            GridReadResult(lastGood, GridSource.LastGood)
        } else {
            GridReadResult(defaults(), GridSource.Default)
        }
    }

    /** Changes the layout in memory at once; the result tells when, and if, the database took it. */
    fun saveGridItems(items: List<LauncherItemState>, isLandscape: Boolean = false): Deferred<Unit> {
        memory.change(isLandscape) { it.copy(itemsJson = codec.encode(items)) }
        return writeLayouts()
    }

    /**
     * Writes the layouts as they are in memory when its turn comes, so repeating a refused write never brings an
     * older layout back. Fails when the layouts were not read yet.
     */
    fun writeLayouts(): Deferred<Unit> = memory.write()

    /** Whether any layout was ever saved, even an empty one; before [load] it says yes, as nobody knows yet. */
    fun hasSavedLayout(): Boolean =
        !isLoaded || listOf(false, true).any { memory[it]?.itemsJson != null }

    /** Whether the user's (or the first run's) landscape layout was ever saved, even as an empty home. */
    fun hasSavedLandscapeLayout(): Boolean =
        !isLoaded || memory[true]?.itemsJson != null

    /** Forgets the saved layouts and the last good ones; the copies of unreadable ones stay. */
    fun resetToDefault(): Deferred<Unit> {
        listOf(false, true).forEach { isLandscape ->
            memory.change(isLandscape) { it.copy(itemsJson = null, lastGoodJson = null) }
        }
        return writeLayouts()
    }

    companion object {
        /** The preferences that held the layouts up to 0.9.98; [GridLayoutImport] moves them to the database. */
        internal const val PREFS_NAME = "aureole_grid_prefs"
        internal const val KEY_GRID_ITEMS = "grid_items_json"
        internal const val KEY_PORTRAIT_GRID_ITEMS = "grid_items_portrait_json"
        internal const val KEY_LANDSCAPE_GRID_ITEMS = "grid_items_landscape_json"
        internal const val KEY_PORTRAIT_LAST_GOOD = "grid_items_portrait_last_good_json"
        internal const val KEY_LANDSCAPE_LAST_GOOD = "grid_items_landscape_last_good_json"
        internal const val KEY_PORTRAIT_UNREADABLE = "grid_items_portrait_unreadable_json"
        internal const val KEY_LANDSCAPE_UNREADABLE = "grid_items_landscape_unreadable_json"

        /** Every key of this file that holds a layout. */
        internal val LAYOUT_KEYS = setOf(
            KEY_GRID_ITEMS,
            KEY_PORTRAIT_GRID_ITEMS,
            KEY_LANDSCAPE_GRID_ITEMS,
            KEY_PORTRAIT_LAST_GOOD,
            KEY_LANDSCAPE_LAST_GOOD,
            KEY_PORTRAIT_UNREADABLE,
            KEY_LANDSCAPE_UNREADABLE
        )
    }
}
