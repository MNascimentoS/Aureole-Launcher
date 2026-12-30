package dev.mnascimentos.aureole.feature.home

import androidx.compose.runtime.Composable
import dev.mnascimentos.aureole.composable.homeClockState
import dev.mnascimentos.aureole.feature.home.components.clock.EditClockBottomSheet
import dev.mnascimentos.aureole.feature.home.model.HomeOverlaysConfig

/** The clock editor; it alone reads the clock area, so a change of the clock redraws only it. */
@Composable
internal fun HomeEditClockOverlay(config: HomeOverlaysConfig) {
    val clockState = homeClockState()
    if (clockState.showEditClockBottomSheet) {
        EditClockBottomSheet(
            uiState = config.uiState,
            clockState = clockState,
            actions = config.actions,
            hazeState = config.hazeState,
            onDismissRequest = config.actions.onCloseEditClockBottomSheet
        )
    }
}
