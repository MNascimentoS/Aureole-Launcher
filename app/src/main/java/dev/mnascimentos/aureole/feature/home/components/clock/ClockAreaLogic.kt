package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.ui.unit.DpSize
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.data.repository.ClockConfigStorage
import dev.mnascimentos.aureole.core.data.repository.ClockLookStorage
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.clockConfigOf
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.clockSizeOf
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.hasItemOnAnyLayout
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.withClockFields
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.withClockSize
import dev.mnascimentos.aureole.feature.home.components.clock.model.clockUndoTarget
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.HomeUndoOffers
import dev.mnascimentos.aureole.feature.home.extensions.offerUndo
import dev.mnascimentos.aureole.feature.home.extensions.updateClockState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The clock area of the home: the look of each clock, the clock look of the settings and the clock editor. It
 * changes the areas of [holder], saves through [configs] and [look] and runs its saves in [scope]; the first
 * migration of the clock looks runs on [ioDispatcher].
 */
class ClockAreaLogic(
    private val holder: HomeAreasHolder,
    private val configs: ClockConfigStorage,
    private val look: ClockLookStorage,
    private val undo: HomeUndoOffers,
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher,
) {
    /**
     * Gives each clock already on the grid the clock look of the settings, once, off the main thread, and keeps the
     * `clockConfigs` of the state in step with the saved clock configs.
     */
    fun start() {
        scope.launch(ioDispatcher) { configs.ensureMigrated() }
        scope.launch {
            configs.configs.collect { saved -> holder.updateClockState { it.copy(clockConfigs = saved) } }
        }
    }

    /**
     * Applies [change] to the clock the editor is open for (`editingClockId`) and saves it as that clock's own
     * config; the other clocks and the settings (the look of new clocks) stay as they were. With no clock id (the
     * clock header of the app lists) it changes the clock look of the settings, as before there were many clocks.
     */
    fun editClock(change: (ClockConfig) -> ClockConfig) {
        val state = holder.clockState.value
        val clockId = state.editingClockId
        saveClockConfig(clockId, change(state.clockConfigOf(clockId)))
    }

    /**
     * Saves [config] as the look of the clock [clockId] (null: the clock look of the settings, the look of every
     * clock without a config of its own). Also used by the undo of the editor, which runs after the editor closed.
     */
    fun saveClockConfig(clockId: String?, config: ClockConfig) {
        if (clockId == null) {
            look.saveClockLook(config)
            holder.updateClockState { it.withClockFields(config) }
            return
        }
        // The state changes at once; the repository keeps the saves in call order.
        holder.updateClockState { it.copy(clockConfigs = it.clockConfigs + (clockId to config)) }
        scope.launch { configs.save(clockId, config) }
    }

    /**
     * Saves the default look as the own config of the clock [clockId] that was just placed. A clock that already
     * has a config in the state keeps it, so the two placement paths that call it for the same clock save it once.
     */
    fun giveNewClockItsConfig(clockId: String) {
        if (holder.clockState.value.clockConfigs.containsKey(clockId)) return
        val config = configs.defaultConfig()
        holder.updateClockState { it.copy(clockConfigs = it.clockConfigs + (clockId to config)) }
        scope.launch { configs.save(clockId, config) }
    }

    /**
     * Erases the config of the clock [clockId], just removed from the home, and returns what puts it back; null
     * when the config must stay. It stays in the grid edit mode, which can still be cancelled and bring the clock
     * back, and while the other layout (portrait or landscape) still shows a clock with the same id, which shares
     * the config. The delete is immediate and the undo saves the snapshot, as for the favorites lists.
     */
    fun dropClockConfig(clockId: String): (() -> Unit)? {
        val state = holder.mainState.value
        if (state.isGridEditMode || state.hasItemOnAnyLayout(clockId)) return null
        val snapshot = holder.clockState.value.clockConfigOf(clockId)
        scope.launch { configs.remove(clockId) }
        return { scope.launch { configs.save(clockId, snapshot) } }
    }

    /** Opens the clock editor for the clock [clockId] of the grid; null edits the clock look of the settings. */
    fun openEditor(clockId: String?) {
        holder.updateClockState {
            it.copy(
                showEditClockBottomSheet = true,
                editingClockId = clockId,
                editingClockSnapshot = it.clockConfigOf(clockId)
            )
        }
    }

    /** Closes the clock editor; when the look changed, offers an "Undo" that puts back the look it opened with. */
    fun closeEditor() {
        val state = holder.clockState.value
        val clockId = state.editingClockId
        val undoTarget = clockUndoTarget(state.editingClockSnapshot, state.clockConfigOf(clockId))
        holder.updateClockState {
            it.copy(showEditClockBottomSheet = false, editingClockId = null, editingClockSnapshot = null)
        }
        undoTarget?.let { previous ->
            undo.offerUndo(TextResource.fromResId(R.string.home_clock_undo_updated)) {
                saveClockConfig(clockId, previous)
            }
        }
    }

    /** Hides the editor's onboarding notice for good: the user tapped "Got it". */
    fun dismissSaveHint() {
        look.dismissClockSaveHint()
        holder.updateClockState { it.copy(isClockSaveHintDismissed = true) }
    }

    /** Puts the factory look back on the clock being edited only; with no clock id, on the settings clock look. */
    fun resetClockSettings() {
        if (holder.clockState.value.editingClockId != null) {
            editClock { ClockConfig() }
            return
        }
        val saved = look.resetClockLook()
        holder.updateClockState {
            it.copy(
                clockStyle = saved.style,
                clockCustomGreeting = saved.customGreeting,
                clockMessage = saved.message,
                clockAlignment = saved.alignment,
                clockFontFamily = saved.fontFamily,
                clockFontBold = saved.isFontBold,
                clockTextSize = saved.textSize,
                clockTimeFormat = saved.timeFormat,
                clockDateFormat = saved.dateFormat,
                clockTextColor = saved.textColor,
                clockBackgroundColor = saved.backgroundColor,
                clockTextColorRef = saved.textColorRef,
                clockBackgroundColorRef = saved.backgroundColorRef
            )
        }
    }

    /** Keeps in memory the size the clock [clockId] has on the home (null: the list header), for the preview. */
    fun recordClockSize(clockId: String?, size: DpSize) {
        if (holder.clockState.value.clockSizeOf(clockId) == size) return
        holder.updateClockState { it.withClockSize(clockId, size) }
    }
}
