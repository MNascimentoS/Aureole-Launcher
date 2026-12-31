package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemState

/**
 * One change of the home, saved whole or not at all: the layouts it changes ([portrait], [landscape]; null keeps the
 * one there is), the groups with their folders and the favorites of the apps lists.
 */
data class HomeChange(
    val portrait: List<LauncherItemState>? = null,
    val landscape: List<LauncherItemState>? = null,
    /** Groups erased with their folders. */
    val deletedGroups: List<String> = emptyList(),
    /** Groups saved as they are here. */
    val savedGroups: List<ContainerModel> = emptyList(),
    /** Groups an undo brings back: saved only when they are gone, so one still there is never made older. */
    val restoredGroups: List<ContainerModel> = emptyList(),
    /** Groups just placed on the home: created with the initial values when they do not exist yet. */
    val newGroups: List<String> = emptyList(),
    val deletedFavorites: List<String> = emptyList(),
    val savedFavorites: Map<String, List<String>> = emptyMap(),
    /** Back to the first home: every layout, group, folder and favorite is erased, before the rest of the change. */
    val erasesHome: Boolean = false,
) {
    val isEmpty: Boolean get() = this == HomeChange()
}

/** The change of one layout only: [items] in the orientation [isLandscape]. */
fun layoutChange(items: List<LauncherItemState>, isLandscape: Boolean): HomeChange =
    if (isLandscape) HomeChange(landscape = items) else HomeChange(portrait = items)

/**
 * The groups saved, after the ones that do not match the grid were settled: [withoutContent] left the grid because
 * nothing was saved for them, and [erased] were saved but on no layout.
 */
data class HomeGroupsRead(
    val groups: List<ContainerModel>,
    val withoutContent: Set<String> = emptySet(),
    val erased: List<ContainerModel> = emptyList(),
)

/** How the areas of the home save what has to change together ([HomeStateRepository]). */
interface HomeStateStorage {
    /**
     * Saves [change] whole. The layouts are the new ones at once for whoever reads them; [onSaved] runs once the
     * database took everything. When it refuses, nothing of [change] is there, [onFailed] runs and "Try again" shows.
     */
    fun save(
        place: String,
        change: HomeChange,
        onFailed: suspend () -> Unit = {},
        onSaved: suspend () -> Unit = {},
    )

    /** Reads the groups after everything already asked to be saved; the groups in [shown] are never erased. */
    suspend fun readGroups(shown: Set<String>): HomeGroupsRead
}
