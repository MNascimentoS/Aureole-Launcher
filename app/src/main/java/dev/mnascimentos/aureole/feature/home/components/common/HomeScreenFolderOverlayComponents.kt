package dev.mnascimentos.aureole.feature.home.components.common

import android.appwidget.AppWidgetHost
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.composable.dialogs.CreateFolderDialog
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.FolderDetails
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.backdropBlur
import dev.mnascimentos.aureole.core.designsystem.utils.glassBlurRadius
import dev.mnascimentos.aureole.feature.home.components.containers.folder.ContainerFolderBottomSheet
import dev.mnascimentos.aureole.feature.home.components.containers.folder.EditFolderDialog
import dev.mnascimentos.aureole.feature.home.components.containers.folder.FolderAppPickerDialog
import dev.mnascimentos.aureole.feature.home.components.containers.folder.OpenedFolderOverlayUtils
import dev.mnascimentos.aureole.feature.home.components.containers.folder.OpenedFolderPlacementLayout
import dev.mnascimentos.aureole.feature.home.components.containers.folder.OpenedFolderPopup
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.loadFolderWidgetThumbs
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerFolderBottomSheetParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderPopupActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderWidgetRowParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.canHoldWidgets
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.OpenedFolderOverlayParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.OpenedFolderPopupConfig
import dev.mnascimentos.aureole.feature.home.components.quickbutton.HomeScreenQuickButtonOverlays
import dev.mnascimentos.aureole.feature.home.components.widgets.EditWidgetGroupScreen
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetGroupActions
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetGroupParams
import dev.mnascimentos.aureole.feature.home.components.widgets.model.isWidgetDotsEnabled
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.getWidgetIdsForStack

private const val FADE_ANIM_DURATION_MS = 180

@Composable
internal fun HomeScreenFolderBottomSheetOverlays(
    uiState: MainUiState,
    actions: HomeScreenActions,
    appWidgetHost: AppWidgetHost? = null,
    hazeState: HazeState? = null
) {
    ContainerAppAndFolderOverlays(uiState = uiState, actions = actions)
    WidgetStackOverlay(uiState = uiState, actions = actions, appWidgetHost = appWidgetHost, hazeState = hazeState)
    HomeScreenQuickButtonOverlays(uiState = uiState, actions = actions, hazeState = hazeState)
}

@Composable
private fun ContainerAppAndFolderOverlays(
    uiState: MainUiState,
    actions: HomeScreenActions
) {
    ContainerAppSheetOverlay(uiState = uiState, actions = actions)
    uiState.activeContainerFolderBottomSheet?.let { state ->
        ContainerFolderBottomSheet(
            params = ContainerFolderBottomSheetParams(
                onEditShortcuts = {
                    actions.onCloseContainerFolderBottomSheet()
                    actions.onFolderIntent(FolderViewIntent.AddAppToFolder(state.folder.id))
                },
                onRename = {
                    actions.onCloseContainerFolderBottomSheet()
                    actions.onOpenEditFolderForFolder(state.folder)
                },
                onIcon = {
                    actions.onCloseContainerFolderBottomSheet()
                    actions.onOpenEditFolderForFolder(state.folder)
                },
                onRemoveFolder = {
                    actions.onCloseContainerFolderBottomSheet()
                    actions.onFolderIntent(FolderViewIntent.DeleteFolder(state.folder.id))
                },
                onOpenContainerSettings = {
                    actions.onCloseContainerFolderBottomSheet()
                    actions.onOpenEditContainerDialog(state.panelId)
                },
                onOpenSettings = {
                    actions.onCloseContainerFolderBottomSheet()
                    actions.onSettingsClick()
                },
                folder = state.folder
            ),
            onDismiss = actions.onCloseContainerFolderBottomSheet
        )
    }
    FolderAppSheetOverlay(uiState = uiState, actions = actions)
}

@Composable
private fun WidgetStackOverlay(
    uiState: MainUiState,
    actions: HomeScreenActions,
    appWidgetHost: AppWidgetHost? = null,
    hazeState: HazeState? = null
) {
    uiState.activeWidgetStackBottomSheet?.let { state ->
        val item = LauncherItemState(
            id = state.stackId,
            type = LauncherItemType.WIDGET_LIST,
            col = 0,
            row = 0,
            colSpan = 2,
            rowSpan = 2
        )
        EditWidgetGroupScreen(
            params = EditWidgetGroupParams(
                item = item,
                widgets = uiState.getWidgetIdsForStack(state.stackId),
                appWidgetHost = appWidgetHost,
                isIndicatorEnabled = uiState.isWidgetDotsEnabled(state.stackId),
                hazeState = if (uiState.isHazeEnabled) hazeState else null
            ),
            actions = EditWidgetGroupActions(
                onToggleIndicator = { actions.onToggleWidgetStackDots(state.stackId) },
                onRemoveWidget = { actions.onRemoveWidgetClick(it, state.stackId) },
                onAddWidgetClick = { actions.onAddWidgetClick(state.stackId) },
                onDismissRequest = actions.onCloseWidgetStackBottomSheet,
                onReorderWidgets = { actions.onReorderWidgets(it, state.stackId) },
                onSettingsClick = actions.onSettingsClick,
                onReconfigure = actions.onReconfigureWidget
            )
        )
    }
}

@Composable
internal fun CreateFolderOverlay(
    isVisible: Boolean,
    onCloseFolder: () -> Unit,
    onSubmit: (FolderDetails) -> Unit
) {
    if (isVisible) {
        CreateFolderDialog(onDismiss = onCloseFolder, onSubmit = onSubmit, pickApps = true)
    }
}

@Composable
internal fun OpenedFolderOverlay(
    uiState: MainUiState,
    hazeState: HazeState,
    actions: HomeScreenActions,
    appWidgetHost: AppWidgetHost? = null
) {
    var lastFolder by remember { mutableStateOf<AppFolder?>(null) }
    val activeFolder = uiState.activeFolder
    if (activeFolder != null) lastFolder = activeFolder

    val isVisible = activeFolder != null && !uiState.isCreateFolderDialogVisible &&
        !uiState.isRenameFolderDialogVisible && !uiState.isAddAppToFolderDialogVisible
    val folderToDisplay = activeFolder ?: lastFolder

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(FADE_ANIM_DURATION_MS)),
        exit = fadeOut(animationSpec = tween(FADE_ANIM_DURATION_MS))
    ) {
        if (folderToDisplay != null) {
            OpenedFolderOverlayContent(
                params = OpenedFolderOverlayParams(
                    uiState = uiState,
                    folderToDisplay = folderToDisplay,
                    hazeState = hazeState,
                    appWidgetHost = appWidgetHost
                ),
                actions = actions
            )
        }
    }
}

@Composable
private fun OpenedFolderOverlayContent(
    params: OpenedFolderOverlayParams,
    actions: HomeScreenActions
) {
    val uiState = params.uiState
    val folderToDisplay = params.folderToDisplay
    val isGridFolderEnabled = OpenedFolderOverlayUtils.isGridFolderMode(folderToDisplay)

    OpenedFolderBackgroundBox(
        params = params,
        actions = actions,
        isGridFolderEnabled = isGridFolderEnabled
    ) {
        val density = LocalDensity.current
        val anchorTopPx = OpenedFolderOverlayUtils.folderAnchorTopPx(
            topYPx = uiState.activeFolderTopYPx,
            statusInsetPx = WindowInsets.statusBars.getTop(density).toFloat(),
            fallbackPx = with(density) { AureoleDS.dimens.xxLarge.toPx() }
        )
        val popupPadding = with(OpenedFolderOverlayUtils) {
            Modifier.popupPadding(
                isGridFolderEnabled = isGridFolderEnabled,
                isLeftHandedMode = uiState.isLeftHandedMode,
                hasWidgets = folderToDisplay.widgetIds.isNotEmpty()
            )
        }

        OpenedFolderPlacementLayout(
            anchorTopPx = anchorTopPx,
            isGridFolder = isGridFolderEnabled,
            isLeftHanded = uiState.isLeftHandedMode
        ) {
            OpenedFolderPopup(
                config = OpenedFolderPopupConfig(
                    folder = folderToDisplay,
                    allApps = uiState.apps,
                    actions = FolderPopupActions(
                        onDismiss = { actions.onFolderIntent(FolderViewIntent.CloseFolder) },
                        onAppClick = { app -> actions.onFolderIntent(FolderViewIntent.LaunchApp(app.packageName)) },
                        onAddApps = { actions.onFolderIntent(FolderViewIntent.AddAppToFolder(folderToDisplay.id)) }
                    ),
                    isGridFolderEnabled = isGridFolderEnabled,
                    appWidgetHost = params.appWidgetHost
                ),
                modifier = popupPadding
            )
        }
    }
}

@Composable
private fun OpenedFolderBackgroundBox(
    params: OpenedFolderOverlayParams,
    actions: HomeScreenActions,
    isGridFolderEnabled: Boolean,
    content: @Composable BoxScope.() -> Unit
) {
    val blurModifier = if (isGridFolderEnabled) {
        Modifier.backdropBlur(
            hazeState = params.hazeState,
            blurRadius = glassBlurRadius(AureoleDS.dimens.large),
            tint = Color.Black.copy(alpha = 0.25f)
        )
    } else {
        Modifier.Companion
    }
    val overlayBgColor = if (isGridFolderEnabled) Color.Black.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.45f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(blurModifier)
            .background(overlayBgColor)
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    actions.onFolderIntent(
                        FolderViewIntent.CloseFolder
                    )
                })
            }
    ) {
        content()
    }
}

@Composable
internal fun AddAppToFolderOverlay(
    uiState: MainUiState,
    actions: HomeScreenActions
) {
    if (uiState.isAddAppToFolderDialogVisible && uiState.activeFolder != null) {
        val folder = uiState.activeFolder
        val context = LocalContext.current
        val thumbs = remember(folder.widgetIds, context) { loadFolderWidgetThumbs(context, folder.widgetIds) }
        val widgetRow = if (folder.canHoldWidgets) {
            FolderWidgetRowParams(
                widgets = thumbs,
                onAdd = { actions.onFolderIntent(FolderViewIntent.AddWidgetToFolder(folder.id)) },
                onRemove = { id -> actions.onFolderIntent(FolderViewIntent.RemoveFolderWidget(folder.id, id)) }
            )
        } else {
            null
        }
        ProvideHomeUiState(uiState) {
            FolderAppPickerDialog(
                folder = folder,
                allApps = uiState.apps,
                widgetRow = widgetRow,
                onDismiss = { actions.onSetAddAppToFolderDialogVisible(false) },
                onSave = { selectedPackages ->
                    actions.onFolderIntent(
                        FolderViewIntent.SaveFolderApps(
                            uiState.activeFolder.id,
                            selectedPackages
                        )
                    )
                }
            )
        }
    }
}

@Composable
internal fun RenameFolderOverlay(
    uiState: MainUiState,
    actions: HomeScreenActions
) {
    if (uiState.isRenameFolderDialogVisible && uiState.activeFolder != null) {
        EditFolderDialog(
            folder = uiState.activeFolder,
            onDismiss = { actions.onSetRenameFolderDialogVisible(false) },
            onSave = { details ->
                actions.onFolderIntent(FolderViewIntent.RenameFolder(uiState.activeFolder.id, details))
            },
            onDelete = { actions.onFolderIntent(FolderViewIntent.DeleteFolder(uiState.activeFolder.id)) }
        )
    }
}

@AureolePreview
@Composable
private fun CreateFolderOverlayPreview() {
    AureoleLauncherTheme {
        CreateFolderOverlay(isVisible = true, onCloseFolder = {}, onSubmit = {})
    }
}
