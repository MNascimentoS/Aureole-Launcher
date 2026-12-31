package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import dev.mnascimentos.aureole.core.data.db.HomeLayoutDao
import dev.mnascimentos.aureole.core.data.db.HomeLayoutEntity
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first

/**
 * The table of layouts ([dao]) in memory: read once by [load], after [layoutImport] had its say, and written back
 * through [queue]. Nothing changes or is written before it was read.
 */
internal class HomeLayoutMemory(
    private val dao: HomeLayoutDao,
    private val queue: HomeWriteQueue,
    private val layoutImport: GridLayoutImport,
    private val recovery: StateFlow<DatabaseRecoveryState>
) {

    @Volatile
    private var layouts: Map<String, HomeLayoutEntity>? = null

    /** Whether the table is in memory. */
    val isLoaded: Boolean get() = layouts != null

    /** Reads the table, once, waiting while the database could not be recovered; throws when it cannot be read. */
    suspend fun load() {
        while (!isLoaded) {
            recovery.first { it != DatabaseRecoveryState.Failed }
            queue.enqueue { if (!isLoaded) readLayouts() }.await()
        }
    }

    /** Reads the table again. */
    suspend fun reload() = queue.enqueue {
        // Dropped first: if the read fails, what was here before must not be saved over the new table.
        layouts = null
        readLayouts()
    }.await()

    private suspend fun readLayouts() {
        if (layoutImport.run()) layouts = dao.getLayouts().associateBy { it.orientation }
    }

    /** One orientation; with nothing in it when it was never saved, null while the table was not read. */
    operator fun get(isLandscape: Boolean): HomeLayoutEntity? {
        val orientation = orientationOf(isLandscape)
        return layouts?.let { it[orientation] ?: HomeLayoutEntity(orientation) }
    }

    /** Applies [change] to one orientation; false when nothing changed or the table was not read yet. */
    @Synchronized
    fun change(isLandscape: Boolean, change: (HomeLayoutEntity) -> HomeLayoutEntity): Boolean {
        val before = get(isLandscape) ?: return false
        val after = change(before)
        if (after != before) layouts = layouts.orEmpty() + (after.orientation to after)
        return after != before
    }

    /**
     * Keeps [good], what was read from [json], as the last good layout, and as the saved one too when it was
     * migrated. A layout saved again while this one was being read stays as it is. False when nothing changed.
     */
    fun keepAsLastGood(isLandscape: Boolean, json: String, good: String, isMigrated: Boolean): Boolean =
        change(isLandscape) { saved ->
            when {
                saved.itemsJson != json -> saved
                isMigrated -> saved.copy(itemsJson = good, lastGoodJson = good)
                else -> saved.copy(lastGoodJson = good)
            }
        }

    /** Writes the layouts as they are when its turn comes; fails when the table was not read yet. */
    fun write(): Deferred<Unit> = queue.enqueue {
        dao.saveLayouts(checkNotNull(layouts) { "The layouts were not read yet" }.values.toList())
    }

    private fun orientationOf(isLandscape: Boolean) =
        if (isLandscape) HomeLayoutEntity.LANDSCAPE else HomeLayoutEntity.PORTRAIT
}
