package dev.mnascimentos.aureole.fakes

import android.content.Context
import dev.mnascimentos.aureole.core.data.db.HomeLayoutDao
import dev.mnascimentos.aureole.core.data.db.HomeLayoutEntity
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import kotlinx.coroutines.runBlocking

/** The table of layouts in memory. A set [failure] refuses every write; [writes] counts the ones that worked. */
class FakeHomeLayoutDao(vararg saved: HomeLayoutEntity) : HomeLayoutDao {
    @Volatile
    var rows: Map<String, HomeLayoutEntity> = saved.associateBy { it.orientation }
        private set

    @Volatile
    var failure: Exception? = null

    /** Refuses every read while set. */
    @Volatile
    var readFailure: Exception? = null

    @Volatile
    var writes = 0
        private set

    override suspend fun getLayouts(): List<HomeLayoutEntity> {
        readFailure?.let { throw it }
        return rows.values.toList()
    }

    override suspend fun saveLayouts(layouts: List<HomeLayoutEntity>) {
        failure?.let { throw it }
        writes++
        rows = rows + layouts.associateBy { it.orientation }
    }
}

/** A grid of its own, already read, so a view model built over it shows its layouts at once. */
fun loadedGridRepository(context: Context): GridRepository =
    GridRepository(context, dao = FakeHomeLayoutDao()).also { runBlocking { it.load() } }
