package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.feature.home.extensions.HomeSaves
import dev.mnascimentos.aureole.feature.home.grid.area.GridGate
import kotlinx.coroutines.Deferred

/**
 * [HomeStateStorage] over the real [repository]. A change the database refuses is offered again through [saves].
 * Until [gate] opens the home on screen is not the saved one, so nothing of it is saved.
 */
class HomeStateRepositoryStorage(
    private val repository: HomeStateRepository,
    private val saves: HomeSaves,
    private val gate: GridGate,
) : HomeStateStorage {
    override fun save(
        place: String,
        change: HomeChange,
        onFailed: suspend () -> Unit,
        onSaved: suspend () -> Unit
    ) {
        if (!gate.isOpen || change.isEmpty) return
        var write: Deferred<Unit>? = repository.apply(change)
        saves.saveOrOfferRetry(place = place, onFailed = onFailed, onSaved = onSaved) {
            val current = write ?: repository.write(change)
            write = null
            current.await()
        }
    }

    override suspend fun readGroups(shown: Set<String>): HomeGroupsRead = repository.readGroups(shown)
}
