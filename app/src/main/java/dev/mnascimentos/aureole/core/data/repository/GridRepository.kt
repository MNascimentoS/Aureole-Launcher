package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.telemetry.DefaultTelemetryLogger
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import timber.log.Timber
import java.util.UUID

private const val TAG = "GridRepository"

/** Which layout a read returned: the saved one, the last one that read well, or the default. */
enum class GridSource { Read, LastGood, Default }

/** The [items] of one orientation and the [source] they came from. */
data class GridReadResult(val items: List<LauncherItemState>, val source: GridSource)

class GridRepository(
    private val context: Context,
    private val telemetry: TelemetryLogger = DefaultTelemetryLogger()
) {

    private val gson = Gson()
    private val prefs
        get() = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getGridItems(isLandscape: Boolean = false, isLeftHanded: Boolean = false): List<LauncherItemState> =
        readGridItems(isLandscape, isLeftHanded).items

    /**
     * Reads one orientation. A layout that reads well is also kept as the last good one. One that cannot be read is
     * copied aside (never overwritten by a save) and the last good one, or else the default, is returned.
     */
    fun readGridItems(isLandscape: Boolean = false, isLeftHanded: Boolean = false): GridReadResult {
        val key = if (isLandscape) KEY_LANDSCAPE_GRID_ITEMS else KEY_PORTRAIT_GRID_ITEMS
        var json = prefs.getString(key, null)
        if (json == null && !isLandscape) {
            json = prefs.getString(KEY_GRID_ITEMS, null)
        }
        if (json.isNullOrBlank()) {
            return GridReadResult(GridDefaults.getDefaultGridItems(isLandscape, isLeftHanded), GridSource.Read)
        }
        return runCatching { parseGridItems(json, isLandscape, isLeftHanded) }
            .onSuccess { items ->
                val lastGoodKey = lastGoodKey(isLandscape)
                val good = gson.toJson(items.map { it.withExplicitShowAllApps() })
                if (prefs.getString(lastGoodKey, null) != good) prefs.edit { putString(lastGoodKey, good) }
            }
            .map { items -> GridReadResult(items, GridSource.Read) }
            .getOrElse { e -> unreadable(json, e, isLandscape, isLeftHanded) }
    }

    private fun unreadable(json: String, e: Throwable, isLandscape: Boolean, isLeftHanded: Boolean): GridReadResult {
        Timber.tag(TAG).w(e, "Failed to parse or sanitize grid items JSON")
        telemetry.logHandledFailure("grid_read", e.javaClass.simpleName)
        val unreadableKey = if (isLandscape) KEY_LANDSCAPE_UNREADABLE else KEY_PORTRAIT_UNREADABLE
        if (prefs.getString(unreadableKey, null) != json) prefs.edit { putString(unreadableKey, json) }
        val lastGood = prefs.getString(lastGoodKey(isLandscape), null)?.takeIf { it.isNotBlank() }
            ?.let { runCatching { parseGridItems(it, isLandscape, isLeftHanded) }.getOrNull() }
        return if (lastGood != null) {
            GridReadResult(lastGood, GridSource.LastGood)
        } else {
            GridReadResult(GridDefaults.getDefaultGridItems(isLandscape, isLeftHanded), GridSource.Default)
        }
    }

    private fun parseGridItems(json: String, isLandscape: Boolean, isLeftHanded: Boolean): List<LauncherItemState> {
        val type = object : TypeToken<List<LauncherItemState>>() {}.type
        val items: List<LauncherItemState>? = gson.fromJson(json, type)
        // A saved empty list is a home the user (or the first run) left empty on purpose.
        return when {
            items == null -> error("The saved layout is a null JSON")
            items.isEmpty() -> emptyList()
            else -> migrated(items.filterNotNull().map { item -> sanitizeItem(item) }, isLandscape)
                .ifEmpty { GridDefaults.getDefaultGridItems(isLandscape, isLeftHanded) }
        }
    }

    /** [items] with the apps lists of an older version migrated, saved back the first time so it runs once. */
    private fun migrated(items: List<LauncherItemState>, isLandscape: Boolean): List<LauncherItemState> {
        val migrated = items.map { it.migrateLegacyAppsList() }
        if (migrated != items) saveGridItems(migrated, isLandscape)
        return migrated
    }

    private fun sanitizeItem(item: LauncherItemState): LauncherItemState {
        val sanitizedChildren = item.safeChildren.map { child -> sanitizeItem(child) }
        val rawId = item.id as String?
        val finalId = if (rawId.isNullOrBlank()) "item_${UUID.randomUUID()}" else rawId
        return item.copy(
            id = finalId,
            type = item.safeType,
            scrollOrientation = item.safeScrollOrientation,
            children = sanitizedChildren
        )
    }

    fun saveGridItems(items: List<LauncherItemState>, isLandscape: Boolean = false) {
        val key = if (isLandscape) KEY_LANDSCAPE_GRID_ITEMS else KEY_PORTRAIT_GRID_ITEMS
        val json = gson.toJson(items.map { it.withExplicitShowAllApps() })
        prefs.edit { putString(key, json) }
    }

    fun hasSavedLayout(): Boolean =
        listOf(KEY_GRID_ITEMS, KEY_PORTRAIT_GRID_ITEMS, KEY_LANDSCAPE_GRID_ITEMS).any { prefs.contains(it) }

    /** Whether the user's (or the first run's) landscape layout was ever saved, even as an empty home. */
    fun hasSavedLandscapeLayout(): Boolean = prefs.contains(KEY_LANDSCAPE_GRID_ITEMS)

    fun resetToDefault() {
        prefs.edit {
            remove(KEY_GRID_ITEMS)
            remove(KEY_PORTRAIT_GRID_ITEMS)
            remove(KEY_LANDSCAPE_GRID_ITEMS)
            remove(KEY_PORTRAIT_LAST_GOOD)
            remove(KEY_LANDSCAPE_LAST_GOOD)
        }
    }

    companion object {
        internal const val PREFS_NAME = "aureole_grid_prefs"
        internal const val KEY_GRID_ITEMS = "grid_items_json"
        internal const val KEY_PORTRAIT_GRID_ITEMS = "grid_items_portrait_json"
        internal const val KEY_LANDSCAPE_GRID_ITEMS = "grid_items_landscape_json"
        private fun lastGoodKey(isLandscape: Boolean) =
            if (isLandscape) KEY_LANDSCAPE_LAST_GOOD else KEY_PORTRAIT_LAST_GOOD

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
