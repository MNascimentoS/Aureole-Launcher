package dev.mnascimentos.aureole.feature.home.components.clock.extensions

import androidx.compose.ui.unit.DpSize
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.data.repository.clockTextSize
import dev.mnascimentos.aureole.core.data.repository.isClockSaveHintDismissed
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.clock.model.clockUndoTarget
import dev.mnascimentos.aureole.feature.home.extensions.showUndo
import dev.mnascimentos.aureole.feature.home.extensions.updateClockState

/** Opens the clock editor for the clock [clockId] of the grid; null edits the clock look of the settings. */
fun HomeViewModel.openEditClockBottomSheet(clockId: String? = null) {
    updateClockState {
        it.copy(
            showEditClockBottomSheet = true,
            editingClockId = clockId,
            editingClockSnapshot = it.clockConfigOf(clockId)
        )
    }
}

/** Closes the clock editor; when the look changed, offers an "Undo" that puts back the look it opened with. */
fun HomeViewModel.closeEditClockBottomSheet() {
    val state = clockState.value
    val clockId = state.editingClockId
    val undoTarget = clockUndoTarget(state.editingClockSnapshot, state.clockConfigOf(clockId))
    updateClockState { it.copy(showEditClockBottomSheet = false, editingClockId = null, editingClockSnapshot = null) }
    undoTarget?.let { previous ->
        showUndo(TextResource.fromResId(R.string.home_clock_undo_updated)) { saveClockConfig(clockId, previous) }
    }
}

/** Hides the editor's onboarding notice for good: the user tapped "Got it". */
fun HomeViewModel.dismissClockSaveHint() {
    clockSettings.isClockSaveHintDismissed = true
    updateClockState { it.copy(isClockSaveHintDismissed = true) }
}

/** Puts the factory look back on the clock being edited only; with no clock id, on the settings clock look. */
fun HomeViewModel.resetClockSettings() {
    val clockId = clockState.value.editingClockId
    if (clockId != null) {
        editClock { ClockConfig() }
        return
    }
    clockSettings.resetClockSettings()
    updateClockState {
        it.copy(
            clockStyle = clockSettings.clockStyle,
            clockCustomGreeting = clockSettings.clockCustomGreeting,
            clockMessage = clockSettings.clockMessage,
            clockAlignment = clockSettings.clockAlignment,
            clockFontFamily = clockSettings.clockFontFamily,
            clockFontBold = clockSettings.clockFontBold,
            clockTextSize = clockSettings.clockTextSize,
            clockTimeFormat = clockSettings.clockTimeFormat,
            clockDateFormat = clockSettings.clockDateFormat,
            clockTextColor = clockSettings.clockTextColor,
            clockBackgroundColor = clockSettings.clockBackgroundColor,
            clockTextColorRef = clockSettings.clockTextColorRef,
            clockBackgroundColorRef = clockSettings.clockBackgroundColorRef
        )
    }
}

/** Keeps in memory the size the clock [clockId] has on the home (null: the list header), for the editor preview. */
fun HomeViewModel.recordClockSize(clockId: String?, size: DpSize) {
    if (clockState.value.clockSizeOf(clockId) == size) return
    updateClockState { it.withClockSize(clockId, size) }
}
