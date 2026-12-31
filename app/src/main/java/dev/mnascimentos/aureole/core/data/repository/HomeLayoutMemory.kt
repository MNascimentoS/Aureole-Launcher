package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import dev.mnascimentos.aureole.core.data.db.HomeLayoutDao
import dev.mnascimentos.aureole.core.data.db.HomeLayoutEntity
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import timber.log.Timber

private const val TAG = "HomeLayoutMemory"

/**
 * The table of layouts ([dao]) in memory: read once by [load], after [layoutImport] had its say, and written back
 * through [queue]. Nothing changes or is written before it was read.
 */
internal class HomeLayoutMemory(
    val dao: HomeLayoutDao,
    private val queue: HomeWriteQueue,
    private val layoutImport: GridLayoutImport,
    private val recovery: StateFlow<DatabaseRecoveryState>
) {

    @Volatile
    private var layouts: Map<String, HomeLayoutEntity>? = null

    /** How many times the table was read: a write asked for before the last read is about another home. */
    @Volatile
    private var reads = 0

    /** Whether the table is in memory. */
    val isLoaded: Boolean get() = layouts != null

    /** Reads the table, once, waiting while the database could not be recovered; throws when it cannot be read. */
    suspend fun load() {
        while (!isLoaded) {
            recovery.first { it != DatabaseRecoveryState.Failed }
            queue.enqueue { if (!isLoaded) readLayouts() }.await()
        }
    }

    /**
     * Runs [replace], which puts another home in the database, in its turn, and reads the table again right after, so
     * no other write gets in between. Nothing is read when [replace] says the home is still the same. A failed read
     * leaves the memory empty for the next [load].
     */
    suspend fun replaceHome(replace: suspend () -> Boolean) = queue.enqueue {
        if (!replace()) return@enqueue
        synchronized(this) {
            // Dropped first: even if the read fails, what was here before must not be saved over the new table.
            layouts = null
            reads++
        }
        runCatching { readLayouts() }.onFailure { Timber.tag(TAG).w(it, "Could not read the new home") }
    }.await()

    private suspend fun readLayouts() {
        if (!layoutImport.run()) return
        val rows = dao.getLayouts().associateBy { it.orientation }
        synchronized(this) {
            layouts = rows
            reads++
        }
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

    /**
     * Writes the layouts as they are now, in its turn: a later change, whose groups are not saved yet, never goes with
     * them. [together] runs the save given to it with whatever has to be written along. Fails when the table was not
     * read yet; does nothing when it was read again meanwhile (a restored home is not overwritten by the old one).
     */
    @Synchronized
    fun write(together: suspend (saveLayouts: suspend () -> Unit) -> Unit = { it() }): Deferred<Unit> {
        val rows = layouts
        val read = reads
        return queue.enqueue {
            checkNotNull(rows) { "The layouts were not read yet" }
            if (read == reads) together { dao.saveLayouts(rows.values.toList()) }
        }
    }

    /** Runs [work] in its turn, after every write already asked for. */
    fun inLine(work: suspend () -> Unit): Deferred<Unit> = queue.enqueue(work)
}

/** Both orientations as they are in the table, with nothing in the ones never saved. */
internal suspend fun HomeLayoutDao.storedLayouts(): List<HomeLayoutEntity> {
    val rows = getLayouts().associateBy { it.orientation }
    return listOf(false, true).map { orientationOf(it) }.map { rows[it] ?: HomeLayoutEntity(it) }
}

private fun orientationOf(isLandscape: Boolean) =
    if (isLandscape) HomeLayoutEntity.LANDSCAPE else HomeLayoutEntity.PORTRAIT
