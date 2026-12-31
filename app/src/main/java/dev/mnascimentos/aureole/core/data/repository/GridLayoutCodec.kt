package dev.mnascimentos.aureole.core.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import java.util.UUID

/** Turns the items of a layout into the saved JSON and back. */
internal class GridLayoutCodec {
    private val gson = Gson()

    fun encode(items: List<LauncherItemState>): String = gson.toJson(items.map { it.withExplicitShowAllApps() })

    /**
     * The items of [json], with missing fields filled in and the apps lists of an older version migrated. When it
     * lists items but none can be used it gives the [defaults]; an empty list is a home left empty on purpose.
     * Unreadable JSON throws.
     */
    fun decode(json: String, defaults: () -> List<LauncherItemState>): DecodedLayout {
        val type = object : TypeToken<List<LauncherItemState>>() {}.type
        val saved: List<LauncherItemState>? = gson.fromJson(json, type)
        checkNotNull(saved) { "The saved layout is a null JSON" }
        val items = saved.filterNotNull().map { sanitizeItem(it) }
        val migrated = items.map { it.migrateLegacyAppsList() }
        if (saved.isNotEmpty() && migrated.isEmpty()) return DecodedLayout(defaults(), isMigrated = false)
        return DecodedLayout(migrated, isMigrated = migrated != items)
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
}

/** The [items] of a saved layout; [isMigrated] says they changed from what is saved and should be saved back. */
internal data class DecodedLayout(val items: List<LauncherItemState>, val isMigrated: Boolean)
