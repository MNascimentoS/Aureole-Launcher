package dev.mnascimentos.aureole.feature.home

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetProviderInfo
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.appitem.model.AppItemRowConfig
import dev.mnascimentos.aureole.composable.favorites.FavoriteAppsDialog
import dev.mnascimentos.aureole.composable.favorites.model.FavoriteAppsDialogActions
import dev.mnascimentos.aureole.composable.favorites.model.FavoriteAppsDialogConfig
import dev.mnascimentos.aureole.composable.favorites.model.ShowAllAppsParams
import dev.mnascimentos.aureole.composable.favorites.model.ShowLabelsParams
import dev.mnascimentos.aureole.composable.homeAppearanceState
import dev.mnascimentos.aureole.composable.homeGroupsState
import dev.mnascimentos.aureole.composable.homeSystemState
import dev.mnascimentos.aureole.composable.homeWidgetsState
import dev.mnascimentos.aureole.composable.rememberFromHomeAreas
import dev.mnascimentos.aureole.composable.sheets.ReleaseNotesBottomSheet
import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import dev.mnascimentos.aureole.feature.home.components.containers.model.favoritesOf
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.findAppsList
import dev.mnascimentos.aureole.feature.home.components.onboarding.OnboardingHostComponent
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.rememberTouchExplorationEnabled
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.toOnboardingHostParams
import dev.mnascimentos.aureole.feature.home.components.overlays.UpdateAvailableDialog
import dev.mnascimentos.aureole.feature.home.components.overlays.UpdateDownloadedDialog
import dev.mnascimentos.aureole.feature.home.components.widgets.WidgetPickerScreen
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetPickerScreenParams
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.canShowUpdatePrompt
import dev.mnascimentos.aureole.feature.home.model.isAppsLoading

@Composable
fun MainScaffold(
    appWidgetHost: AppWidgetHost?,
    onWidgetSelected: (AppWidgetProviderInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState = LocalHomeUiState.current
    val actions = LocalHomeActions.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        HomeScreen(
            appWidgetHost = appWidgetHost,
            modifier = Modifier.fillMaxSize().padding(padding)
        )

        WidgetPickerOverlay(
            onDismiss = actions.onDismissWidgetPicker,
            onWidgetSelected = onWidgetSelected
        )

        FavoritePickerOverlay(
            uiState = uiState,
            actions = actions
        )

        InAppUpdateOverlay(
            uiState = uiState,
            actions = actions
        )

        ReleaseNotesOverlay(onDismiss = actions.onDismissReleaseNotes)

        // Last layer: the onboarding sits above every home surface, but only blocks touches when it must.
        val hazeState = LocalHazeState.current
        val isTouchExplorationEnabled = rememberTouchExplorationEnabled()
        OnboardingHostComponent(
            params = rememberFromHomeAreas(uiState) { it.toOnboardingHostParams(hazeState, isTouchExplorationEnabled) },
            actions = actions.onboarding
        )
    }
}

@Composable
private fun WidgetPickerOverlay(
    onDismiss: () -> Unit,
    onWidgetSelected: (AppWidgetProviderInfo) -> Unit
) {
    if (homeWidgetsState().showWidgetPicker) {
        val appearance = homeAppearanceState()
        WidgetPickerScreen(
            params = WidgetPickerScreenParams(
                isBlurEnabled = appearance.isHazeEnabled,
                hazeState = LocalHazeState.current,
                // Select first: the onboarding judges its widget task when the picker closes, so the widget
                // (or its bind screen) must already be there, else the task fails and drops the widget list.
                onWidgetSelected = { provider ->
                    onWidgetSelected(provider)
                    onDismiss()
                },
                onDismiss = onDismiss
            )
        )
    }
}

@Composable
private fun FavoritePickerOverlay(
    uiState: MainUiState,
    actions: HomeScreenActions
) {
    val groups = homeGroupsState()
    val appearance = homeAppearanceState()
    if (groups.showFavoritePickerDialog) {
        val containerId = groups.activeFavoriteContainerId
        val favPackages = groups.favoritesOf(containerId)
        // Only a home apps list has the switch; the drawer's favorites (no id) keep the plain menu.
        val appsList = containerId?.let { uiState.gridItems.findAppsList(it) }

        FavoriteAppsDialog(
            config = FavoriteAppsDialogConfig(
                allApps = uiState.apps,
                favoriteAppPackages = favPackages,
                containerId = containerId,
                isLoading = uiState.isAppsLoading,
                rowConfig = AppItemRowConfig(
                    isThemedAppIconsEnabled = appearance.isThemedAppIconsEnabled,
                    isLeftHandedMode = homeSystemState().isLeftHandedMode
                ),
                showAllApps = appsList?.let { list ->
                    ShowAllAppsParams(
                        checked = list.isShowingAllApps,
                        onCheckedChange = { show -> actions.onSetShowAllApps(list.id, show) }
                    )
                },
                showLabels = appsList?.let { list ->
                    ShowLabelsParams(
                        checked = list.isShowingLabels,
                        onCheckedChange = { show -> actions.onSetShowLabels(list.id, show) }
                    )
                }
            ),
            actions = FavoriteAppsDialogActions(
                onToggleFavorite = { pkg -> actions.onToggleFavoriteWithContainer(pkg, containerId) },
                onUpdateFavoritePackages = { cId, pkgs -> actions.onUpdateFavoritePackages(cId, pkgs) },
                onSettingsClick = actions.onSettingsClick,
                onDismiss = actions.onDismissFavoritePicker
            )
        )
    }
}

@Composable
private fun InAppUpdateOverlay(
    uiState: MainUiState,
    actions: HomeScreenActions
) {
    val system = homeSystemState()
    val canShow = rememberFromHomeAreas(uiState) { it.canShowUpdatePrompt }
    if (system.showUpdateAvailableDialog && canShow) {
        UpdateAvailableDialog(
            onConfirmUpdate = actions.onStartInAppUpdate,
            onDismiss = actions.onDismissUpdateDialog
        )
    }

    if (system.showUpdateDownloadedDialog && canShow) {
        UpdateDownloadedDialog(
            onConfirmRestart = actions.onCompleteInAppUpdate,
            onDismiss = actions.onDismissUpdateDialog
        )
    }
}

@Composable
private fun ReleaseNotesOverlay(onDismiss: () -> Unit) {
    val system = homeSystemState()
    if (system.showReleaseNotesBottomSheet) {
        ReleaseNotesBottomSheet(
            installedVersionName = system.currentVersionName,
            onDismissRequest = onDismiss
        )
    }
}
