package dev.mnascimentos.aureole.feature.home.components.containers.area

import dev.mnascimentos.aureole.core.data.repository.ContainerStorage
import dev.mnascimentos.aureole.core.data.repository.FavoritesStorage
import dev.mnascimentos.aureole.core.data.repository.FolderStorage
import dev.mnascimentos.aureole.core.data.repository.GroupPrefs
import dev.mnascimentos.aureole.core.data.repository.HomeStateStorage
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.HomeSaves
import dev.mnascimentos.aureole.feature.home.extensions.HomeUndoOffers
import dev.mnascimentos.aureole.feature.home.grid.area.GridGate
import kotlinx.coroutines.CoroutineScope

/**
 * What every part of the groups area works with: the areas of [holder]; what is saved together with
 * the grid ([home]); the groups, folders, favorites and group
 * settings it saves; the other areas ([links]); its undos ([undo]) and writes ([saves]); the [scope] of its reads;
 * and the [gate] that opens once the saved layouts are on screen.
 */
data class GroupsAreaDeps(
    val holder: HomeAreasHolder,
    val home: HomeStateStorage,
    val containers: ContainerStorage,
    val folders: FolderStorage,
    val favorites: FavoritesStorage,
    val prefs: GroupPrefs,
    val links: GroupsAreaLinks,
    val undo: HomeUndoOffers,
    val saves: HomeSaves,
    val scope: CoroutineScope,
    val gate: GridGate = GridGate(isOpen = true),
)
