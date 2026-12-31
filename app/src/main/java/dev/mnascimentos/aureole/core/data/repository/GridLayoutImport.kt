package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.core.content.edit
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.db.HomeLayoutDao
import dev.mnascimentos.aureole.core.data.db.HomeLayoutEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Moves the grid saved in the preferences by older versions into the database. The preferences are only erased after
 * the database holds the layouts, so an import cut short at any point runs again on the next launch.
 */
class GridLayoutImport(
    private val context: Context,
    private val dao: HomeLayoutDao,
    private val recovery: () -> DatabaseRecoveryState = { AppDatabase.recovery.value }
) {

    /**
     * Runs the import, if there is anything to import. Returns false when it was put off because the database could
     * not be recovered: the grid is still only in the preferences. A failed write throws and keeps the preferences.
     */
    suspend fun run(): Boolean = withContext(Dispatchers.IO) {
        if (recovery() == DatabaseRecoveryState.Failed) return@withContext false
        val prefs = context.getSharedPreferences(GridRepository.PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.all.orEmpty().filterKeys { it in GridRepository.LAYOUT_KEYS }
        if (saved.isNotEmpty()) {
            dao.importLayouts(homeLayoutsFromPreferences(saved))
            prefs.edit(commit = true) { saved.keys.forEach { remove(it) } }
        }
        true
    }
}

/**
 * The rows of the grid kept in the preferences [values], one per orientation with something saved. The portrait layout
 * falls back to the key used before each orientation had its own. The JSON goes as it is, readable or not.
 */
internal fun homeLayoutsFromPreferences(values: Map<String, *>): List<HomeLayoutEntity> {
    fun text(key: String) = values[key] as? String
    return listOf(
        HomeLayoutEntity(
            orientation = HomeLayoutEntity.PORTRAIT,
            itemsJson = text(GridRepository.KEY_PORTRAIT_GRID_ITEMS) ?: text(GridRepository.KEY_GRID_ITEMS),
            lastGoodJson = text(GridRepository.KEY_PORTRAIT_LAST_GOOD),
            unreadableJson = text(GridRepository.KEY_PORTRAIT_UNREADABLE)
        ),
        HomeLayoutEntity(
            orientation = HomeLayoutEntity.LANDSCAPE,
            itemsJson = text(GridRepository.KEY_LANDSCAPE_GRID_ITEMS),
            lastGoodJson = text(GridRepository.KEY_LANDSCAPE_LAST_GOOD),
            unreadableJson = text(GridRepository.KEY_LANDSCAPE_UNREADABLE)
        )
    ).filter { it.itemsJson != null || it.lastGoodJson != null || it.unreadableJson != null }
}
