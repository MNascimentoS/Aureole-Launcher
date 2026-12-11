package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.collectAsState
import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAppearanceRequest
import dev.mnascimentos.aureole.feature.settings.SettingsViewModel
import dev.mnascimentos.aureole.feature.settings.components.SettingsAppearanceOverlay
import dev.mnascimentos.aureole.feature.settings.model.appearanceKey
import dev.mnascimentos.aureole.feature.settings.screens.rememberSettingsScreenActions
import org.koin.androidx.compose.koinViewModel

/**
 * The Appearance of the Customize (RF-02, RF-13, D-25): Settings › Appearance over the blurred home, on the same
 * [SettingsViewModel] as the settings, so the rows, the pickers, "Set background", the photo editor and their saving
 * and Undo are the settings' own. The home reads the settings again whenever the look changes ([onSettingsChanged]).
 * While an Undo is offered it asks to stay ([CustomizeAppearanceRequest.onKeepAlive]); if the Customize goes away
 * first, the offer ends there.
 */
@Composable
fun CustomizeAppearanceHost(
    request: CustomizeAppearanceRequest,
    onSettingsChanged: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel()
) {
    // The view model outlives the sheet: what the home changed meanwhile (onboarding, menus) is read again.
    LaunchedEffect(viewModel) { viewModel.loadSettings() }
    val uiState by viewModel.uiState.collectAsState()
    val actions = rememberSettingsScreenActions(viewModel = viewModel, onFinish = request.onClosed)
    val currentOnSettingsChanged by rememberUpdatedState(onSettingsChanged)
    LaunchedEffect(uiState.appearanceKey()) { currentOnSettingsChanged() }
    val isUndoOffered = uiState.undoSnackbar != null
    LaunchedEffect(isUndoOffered) { request.onKeepAlive(isUndoOffered) }
    DisposableEffect(viewModel) {
        onDispose { viewModel.uiState.value.undoSnackbar?.let { actions.onUndoExpired(it.id) } }
    }
    SettingsAppearanceOverlay(
        isOpen = request.isOpen,
        uiState = uiState,
        actions = actions,
        onClosed = request.onClosed,
        hazeState = LocalHazeState.current
    )
}
