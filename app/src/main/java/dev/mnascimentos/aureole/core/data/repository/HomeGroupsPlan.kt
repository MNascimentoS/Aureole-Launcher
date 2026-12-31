package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.db.HomeLayoutEntity
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import dev.mnascimentos.aureole.feature.home.grid.extensions.containerIds
import dev.mnascimentos.aureole.feature.home.grid.extensions.missingContainerIds

/** Where the items of a stored layout come from: saved, the default of one never saved, or what stands in for it. */
internal enum class StoredSource { Saved, Default, Unreadable }

/** The [items] the home shows for the stored [row]. */
internal data class StoredLayout(
    val row: HomeLayoutEntity,
    val items: List<LauncherItemState>,
    val source: StoredSource
)

/** Reads [row] with no side effect: the saved items, the default ones when never saved, or the last good ones. */
internal fun GridLayoutCodec.readStored(row: HomeLayoutEntity): StoredLayout {
    val defaults = { GridDefaults.getDefaultGridItems(isLandscape = row.orientation == HomeLayoutEntity.LANDSCAPE) }
    fun read(json: String?) = json?.takeIf { it.isNotBlank() }?.let { runCatching { decode(it, defaults).items } }
    val saved = read(row.itemsJson) ?: return StoredLayout(row, defaults(), StoredSource.Default)
    return saved.fold(
        onSuccess = { StoredLayout(row, it, StoredSource.Saved) },
        onFailure = {
            StoredLayout(row, read(row.lastGoodJson)?.getOrNull() ?: defaults(), StoredSource.Unreadable)
        }
    )
}

/**
 * What to do with the groups that do not match the grid: [withoutContent] are on a saved layout with nothing saved
 * for them, and leave it; [toCreate] belong to a layout never saved, and are born with it; [leftovers] are saved but
 * on no layout. [isTidy] says both layouts read well, the only time a group is taken for lost or left over.
 */
internal data class GroupsPlan(
    val withoutContent: Set<String> = emptySet(),
    val toCreate: Set<String> = emptySet(),
    val leftovers: Set<String> = emptySet(),
    val isTidy: Boolean = false
)

/**
 * Compares the saved [groups] with both [layouts]. A group in [shown] (on screen or in an edit) is never a leftover.
 * With a restore pending the home saved is not whole yet, so nothing is decided.
 */
internal fun planGroups(
    layouts: List<StoredLayout>,
    groups: Set<String>,
    shown: Set<String>,
    isRestorePending: Boolean
): GroupsPlan {
    if (isRestorePending) return GroupsPlan()
    val (saved, standIns) = layouts.partition { it.source == StoredSource.Saved }
    val isTidy = layouts.none { it.source == StoredSource.Unreadable }
    val lost = if (isTidy) saved.flatMap { it.items }.missingContainerIds(groups).toSet() else emptySet()
    val onLayouts = layouts.flatMap { it.items }.containerIds().toSet()
    return GroupsPlan(
        withoutContent = lost,
        toCreate = standIns.flatMap { it.items }.missingContainerIds(groups).toSet() - lost,
        leftovers = if (isTidy) groups - onLayouts - shown else emptySet(),
        isTidy = isTidy
    )
}

/** The items without the ones in [ids], at any depth; a scrolling group stays, even if it ends up empty. */
internal fun List<LauncherItemState>.withoutItems(ids: Set<String>): List<LauncherItemState> =
    filterNot { it.id in ids }.map { item ->
        if (item.safeChildren.isEmpty()) item else item.copy(children = item.safeChildren.withoutItems(ids))
    }
