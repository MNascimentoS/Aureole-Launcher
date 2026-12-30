package dev.mnascimentos.aureole.feature.settings.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.composable.favorites.FavoriteAppsDialog
import dev.mnascimentos.aureole.composable.favorites.model.FavoriteAppsDialogActions
import dev.mnascimentos.aureole.composable.favorites.model.FavoriteAppsDialogConfig
import dev.mnascimentos.aureole.composable.undo.AureoleUndoSnackbar
import dev.mnascimentos.aureole.core.designsystem.model.asString
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.backup.model.BackupSheetParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.FolderSheet
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetParams
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.settings.SettingsNavGraph
import dev.mnascimentos.aureole.feature.settings.model.SettingsScreenActions
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    modifier: Modifier = Modifier,
    backup: BackupSheetParams = BackupSheetParams()
) {
    val snackbarHostState = remember { SnackbarHostState() }

    val errorText = uiState.errorMessage?.asString()
    LaunchedEffect(errorText) {
        errorText?.let { message ->
            snackbarHostState.showSnackbar(message)
            actions.onClearErrorMessage()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        SettingsNavGraph(
            uiState = uiState,
            actions = actions,
            backup = backup
        )

        SettingsDialogs(uiState = uiState, actions = actions)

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

@Composable
private fun SettingsDialogs(
    uiState: SettingsUiState,
    actions: SettingsScreenActions
) {
    SettingsDialogsPrimary(uiState = uiState, actions = actions)
}

@Composable
private fun SettingsDialogsPrimary(
    uiState: SettingsUiState,
    actions: SettingsScreenActions
) {
    if (uiState.showCreateFolderDialog) {
        ProvideHomeUiState(HomeAreas(system = SystemUiState(isLeftHandedMode = uiState.isLeftHandedMode))) {
            // A folder made here is in no group, so it has no "Add widget" row.
            FolderSheet(
                params = FolderSheetParams(allApps = uiState.allApps, isLeftHanded = uiState.isLeftHandedMode),
                actions = FolderSheetActions(
                    onDismiss = actions.onDismissCreateFolderDialog,
                    onSave = actions.onSubmitCreateFolder
                )
            )
        }
    }

    if (uiState.showFavoritePickerDialog) {
        FavoriteAppsDialog(
            config = FavoriteAppsDialogConfig(
                allApps = uiState.allApps,
                favoriteAppPackages = uiState.favoriteAppPackages
            ),
            actions = FavoriteAppsDialogActions(
                onToggleFavorite = actions.onToggleFavorite,
                onDismiss = actions.onDismissFavoritePickerDialog
            )
        )
    }
}

@AureolePreview
@Composable
private fun SettingsScreenPreview() {
    AureoleLauncherTheme {
        SettingsRootScreen(
            uiState = SettingsUiState(),
            onNavigateToBehavior = {},
            onNavigateToAppearance = {},
            onNavigateToAdvanced = {}
        )
    }
}
