package dev.mnascimentos.aureole.feature.settings.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.undo.AureoleUndoSnackbar
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.feature.settings.model.SettingsAreaRequest
import dev.mnascimentos.aureole.feature.settings.model.SettingsScreenActions
import dev.mnascimentos.aureole.feature.settings.model.SettingsSheet
import dev.mnascimentos.aureole.feature.settings.model.SettingsSheetHostParams
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState

/**
 * An area of the settings drawn over another screen (the home's Customize, customize-screen-refactor RF-02, RF-13,
 * D-25, D-43): the same list as in the settings, Appearance with its pickers, "Set background", the photo editor and
 * "Cards and glass", over the blurred screen. It is up while [request] has an area, as a page of the sheet of that
 * screen when it gives a frame (D-50). The Undo of a change stays at the bottom while it is offered, even after the
 * sheets close.
 */
@Composable
fun SettingsAreaOverlay(
    request: SettingsAreaRequest,
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    modifier: Modifier = Modifier
) {
    // Over another screen, its blur source ([LocalHazeState]) is the one blurred.
    val blurSource = LocalHazeState.current ?: remember { HazeState() }
    Box(modifier = modifier.fillMaxSize()) {
        request.area?.let { area ->
            SettingsSheetHost(
                params = SettingsSheetHostParams(
                    uiState = uiState,
                    actions = actions,
                    onNavigateToLicenses = {},
                    initialSheet = SettingsSheet.Area(area),
                    hazeState = blurSource,
                    onAllClosed = request.onClosed,
                    frame = request.frame
                ),
                root = {}
            )
        }
        AureoleUndoSnackbar(
            state = uiState.undoSnackbar,
            isLeftHanded = uiState.isLeftHandedMode,
            onUndo = actions.onUndo,
            onTimeout = actions.onUndoExpired,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(AureoleDS.dimens.small)
        )
    }
}

@AureolePreview
@Composable
private fun SettingsAreaOverlayPreview() {
    AureoleLauncherTheme {
        SettingsAreaOverlay(
            request = SettingsAreaRequest(area = SettingsArea.APPEARANCE, onClosed = {}),
            uiState = SettingsUiState(),
            actions = SettingsScreenActions()
        )
    }
}
