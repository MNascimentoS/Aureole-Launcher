package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.repository.GridReadResult
import dev.mnascimentos.aureole.core.data.repository.GridSource
import dev.mnascimentos.aureole.core.data.repository.GridStorage
import kotlinx.coroutines.Deferred

/**
 * The saved layouts in memory: [portrait] and [landscape] are read back with [source]; every save and read is
 * recorded ([hasLayout]: a layout saved before the test), and [resets] counts the resets to the default layouts
 * (which put [defaultLayout] back on both).
 */
@Suppress("LongParameterList")
class FakeGridStorage(
    var portrait: List<LauncherItemState> = emptyList(),
    var landscape: List<LauncherItemState> = emptyList(),
    var source: GridSource = GridSource.Read,
    var hasLandscape: Boolean = true,
    var isLeftHanded: Boolean = false,
    var hasLayout: Boolean = false,
    private val defaultLayout: List<LauncherItemState> = emptyList(),
) : GridStorage {
    val saves = mutableListOf<Pair<List<LauncherItemState>, Boolean>>()
    val reads = mutableListOf<Boolean>()
    var resets = 0
        private set

    /** What the first read of the layouts waits for; none by default. */
    var loading: Deferred<Unit>? = null

    override suspend fun load() {
        loading?.await()
    }

    override fun readGridItems(isLandscape: Boolean, isLeftHanded: Boolean): GridReadResult {
        reads += isLandscape
        return GridReadResult(if (isLandscape) landscape else portrait, source)
    }

    override fun saveGridItems(items: List<LauncherItemState>, isLandscape: Boolean) {
        saves += items to isLandscape
        if (isLandscape) {
            landscape = items
            hasLandscape = true
        } else {
            portrait = items
        }
    }

    override fun hasSavedLandscapeLayout(): Boolean = hasLandscape

    override fun hasSavedLayout(): Boolean = hasLayout || saves.isNotEmpty()

    override fun resetToDefault() {
        resets++
        portrait = defaultLayout
        landscape = defaultLayout
    }

    override fun isLeftHandedSaved(): Boolean = isLeftHanded

    /** The layout last saved for the orientation [isLandscape], or null when none was saved. */
    fun lastSaved(isLandscape: Boolean): List<LauncherItemState>? = saves.lastOrNull { it.second == isLandscape }?.first
}
