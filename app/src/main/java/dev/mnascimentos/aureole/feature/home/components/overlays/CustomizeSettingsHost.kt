package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeSettingsRequest
import dev.mnascimentos.aureole.feature.settings.SettingsViewModel
import dev.mnascimentos.aureole.feature.settings.components.SettingsAreaOverlay
import dev.mnascimentos.aureole.feature.settings.model.homeSettingsKey
import dev.mnascimentos.aureole.feature.settings.screens.rememberSettingsPhotoPicker
import dev.mnascimentos.aureole.feature.settings.screens.settingsScreenActions
import org.koin.androidx.compose.koinViewModel

/**
 * The Appearance and the Behavior of the Customize (RF-02, RF-13, D-25, D-43): that area of the settings
 * ([CustomizeSettingsRequest.area]) over the blurred home, on the same [SettingsViewModel] as the settings, so the
 * rows, the pickers, "Set background", the photo editor and their saving and Undo are the settings' own. The home
 * reads the settings again whenever one it shows changes ([onSettingsChanged]).
 * While an Undo is offered it asks to stay ([CustomizeSettingsRequest.onKeepAlive]); if the Customize goes away
 * first, the offer ends there.
 */
@Composable
fun CustomizeSettingsHost(
    request: CustomizeSettingsRequest,
    onSettingsChanged: () -> Unit
) {
    val viewModel: SettingsViewModel = koinViewModel()
    // The view model outlives the sheet: what the home changed meanwhile (onboarding, menus) is read again.
    LaunchedEffect(viewModel) { viewModel.loadSettings() }
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val photoPicker = rememberSettingsPhotoPicker { viewModel.setCustomWallpaper(it) }
    val actions = remember(viewModel, context, photoPicker, request.onClosed) {
        settingsScreenActions(viewModel, photoPicker, request.onClosed, context)
    }
    val currentOnSettingsChanged by rememberUpdatedState(onSettingsChanged)
    LaunchedEffect(uiState.homeSettingsKey()) { currentOnSettingsChanged() }
    val isUndoOffered = uiState.undoSnackbar != null
    LaunchedEffect(isUndoOffered) { request.onKeepAlive(isUndoOffered) }
    DisposableEffect(viewModel) {
        onDispose { viewModel.uiState.value.undoSnackbar?.let { actions.onUndoExpired(it.id) } }
    }
    SettingsAreaOverlay(
        area = request.area.takeIf { request.isOpen },
        uiState = uiState,
        actions = actions,
        onClosed = request.onClosed
    )
}
