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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.ProvideHomeMainState
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.composable.homeAppearanceState
import dev.mnascimentos.aureole.composable.homeGroupsState
import dev.mnascimentos.aureole.composable.homeSystemState
import dev.mnascimentos.aureole.composable.homeWidgetsState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.backdropBlur
import dev.mnascimentos.aureole.core.designsystem.utils.glassBlurRadius
import dev.mnascimentos.aureole.feature.home.components.containers.folder.ContainerFolderBottomSheet
import dev.mnascimentos.aureole.feature.home.components.containers.folder.FolderSheet
import dev.mnascimentos.aureole.feature.home.components.containers.folder.OpenedFolderOverlayUtils
import dev.mnascimentos.aureole.feature.home.components.containers.folder.OpenedFolderPlacementLayout
import dev.mnascimentos.aureole.feature.home.components.containers.folder.OpenedFolderPopup
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.loadFolderWidgetThumbs
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.ContainerFolderBottomSheetParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderPopupActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetTab
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderWidgetRowParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.NEW_FOLDER_DRAFT_ID
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.OpenedFolderOverlayParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.OpenedFolderPopupConfig
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.canHoldWidgets
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.folderSheetTabFor
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.quickbutton.HomeScreenQuickButtonOverlays
import dev.mnascimentos.aureole.feature.home.components.widgets.EditWidgetGroupScreen
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetGroupActions
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetGroupParams
import dev.mnascimentos.aureole.feature.home.components.widgets.model.getWidgetIdsForStack
import dev.mnascimentos.aureole.feature.home.components.widgets.model.isWidgetDotsEnabled
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState

private const val FADE_ANIM_DURATION_MS = 180

@Composable
internal fun HomeScreenFolderBottomSheetOverlays(
    uiState: MainUiState,
    actions: HomeScreenActions,
    appWidgetHost: AppWidgetHost? = null,
    hazeState: HazeState? = null
) {
    ContainerAppAndFolderOverlays(actions = actions)
    WidgetStackOverlay(uiState = uiState, actions = actions, appWidgetHost = appWidgetHost, hazeState = hazeState)
    HomeScreenQuickButtonOverlays(uiState = uiState, actions = actions, hazeState = hazeState)
}

@Composable
private fun ContainerAppAndFolderOverlays(actions: HomeScreenActions) {
    val groups = homeGroupsState()
    ContainerAppSheetOverlay(actions = actions)
    groups.activeContainerFolderBottomSheet?.let { state ->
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
    FolderAppSheetOverlay(actions = actions)
}

@Composable
private fun WidgetStackOverlay(
    uiState: MainUiState,
    actions: HomeScreenActions,
    appWidgetHost: AppWidgetHost? = null,
    hazeState: HazeState? = null
) {
    val appearance = homeAppearanceState()
    val widgetsState = homeWidgetsState()
    widgetsState.activeWidgetStackBottomSheet?.let { state ->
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
                widgets = widgetsState.getWidgetIdsForStack(state.stackId),
                appWidgetHost = appWidgetHost,
                isIndicatorEnabled = widgetsState.isWidgetDotsEnabled(state.stackId, uiState.isLandscape),
                hazeState = if (appearance.isHazeEnabled) hazeState else null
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

/**
 * The folder sheet creating a folder: closing it makes the folder with its name, look, apps and the widgets picked
 * meanwhile (only in a group, where a folder can have widgets) when it holds an app or a widget; an empty draft is
 * dropped.
 */
@Composable
internal fun CreateFolderOverlay(
    uiState: MainUiState,
    actions: HomeScreenActions
) {
    val groups = homeGroupsState()
    if (!groups.isCreateFolderDialogVisible) return
    val context = LocalContext.current
    val widgetIds = homeWidgetsState().newFolderWidgetIds
    val thumbs = remember(widgetIds, context) { loadFolderWidgetThumbs(context, widgetIds) }
    val widgetRow = if (groups.targetPanelIdForFolder != null) {
        FolderWidgetRowParams(
            widgets = thumbs,
            onAdd = { actions.onFolderIntent(FolderViewIntent.AddWidgetToFolder(NEW_FOLDER_DRAFT_ID)) },
            onRemove = { id -> actions.onFolderIntent(FolderViewIntent.RemoveFolderWidget(NEW_FOLDER_DRAFT_ID, id)) }
        )
    } else {
        null
    }
    ProvideHomeMainState(uiState) {
        FolderSheet(
            params = FolderSheetParams(
                allApps = uiState.apps,
                widgetRow = widgetRow,
                isLeftHanded = homeSystemState().isLeftHandedMode
            ),
            actions = FolderSheetActions(
                onDismiss = { actions.onFolderIntent(FolderViewIntent.CloseFolder) },
                onSave = { details, apps ->
                    actions.onFolderIntent(FolderViewIntent.SubmitFolderName(details, apps, widgetIds))
                }
            )
        )
    }
}

@Composable
internal fun OpenedFolderOverlay(
    uiState: MainUiState,
    hazeState: HazeState,
    actions: HomeScreenActions,
    appWidgetHost: AppWidgetHost? = null
) {
    val groups = homeGroupsState()
    var lastFolder by remember { mutableStateOf<AppFolder?>(null) }
    val activeFolder = groups.activeFolder
    if (activeFolder != null) lastFolder = activeFolder

    val isVisible = activeFolder != null && !groups.isCreateFolderDialogVisible &&
        !groups.isRenameFolderDialogVisible && !groups.isAddAppToFolderDialogVisible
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
    val groups = homeGroupsState()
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
            topYPx = groups.activeFolderTopYPx,
            statusInsetPx = WindowInsets.statusBars.getTop(density).toFloat(),
            fallbackPx = with(density) { AureoleDS.dimens.xxLarge.toPx() }
        )
        val popupPadding = with(OpenedFolderOverlayUtils) {
            Modifier.popupPadding(
                isGridFolderEnabled = isGridFolderEnabled,
                isLeftHandedMode = homeSystemState().isLeftHandedMode,
                hasWidgets = folderToDisplay.widgetIds.isNotEmpty()
            )
        }

        OpenedFolderPlacementLayout(
            anchorTopPx = anchorTopPx,
            isGridFolder = isGridFolderEnabled,
            isLeftHanded = homeSystemState().isLeftHandedMode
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

/**
 * The folder sheet editing the open folder, from its menu ("Edit folder items" opens on Apps, "Edit folder" on Look),
 * the app menu or the "+" of the open folder. Closing saves what changed; the widgets are written as they are picked
 * or taken out.
 */
@Composable
internal fun EditFolderOverlay(
    uiState: MainUiState,
    actions: HomeScreenActions
) {
    val groups = homeGroupsState()
    val folder = groups.activeFolder
    if (folder == null || !(groups.isAddAppToFolderDialogVisible || groups.isRenameFolderDialogVisible)) return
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
    val initialTab = folderSheetTabFor(
        isEditingLook = groups.isRenameFolderDialogVisible,
        isEditingItems = groups.isAddAppToFolderDialogVisible
    )
    ProvideHomeMainState(uiState) {
        key(folder.id) {
            FolderSheet(
                params = FolderSheetParams(
                    allApps = uiState.apps,
                    folder = folder,
                    initialTab = initialTab,
                    widgetRow = widgetRow,
                    isLeftHanded = homeSystemState().isLeftHandedMode,
                    // "Edit folder items" opens with the tray of the folder's apps open, to reorder or take out.
                    isTrayInitiallyOpen = initialTab == FolderSheetTab.APPS
                ),
                actions = FolderSheetActions(
                    onDismiss = {
                        actions.onSetAddAppToFolderDialogVisible(false)
                        actions.onSetRenameFolderDialogVisible(false)
                    },
                    onSave = { details, apps ->
                        actions.onFolderIntent(FolderViewIntent.SaveFolder(folder.id, details, apps))
                    },
                    onDelete = { actions.onFolderIntent(FolderViewIntent.DeleteFolder(folder.id)) }
                )
            )
        }
    }
}

@AureolePreview
@Composable
private fun CreateFolderOverlayPreview() {
    val areas = HomeAreas(MainUiState(), groups = GroupsUiState(isCreateFolderDialogVisible = true))
    AureoleLauncherTheme {
        ProvideHomeUiState(areas) {
            CreateFolderOverlay(
                uiState = areas.main,
                actions = HomeScreenActions(
                    onWidgetRowHeightChanged = {},
                    onAppClick = {},
                    onExpandNotificationShade = {},
                    onFolderIntent = {},
                    onSetAddAppToFolderDialogVisible = {},
                    onSetRenameFolderDialogVisible = {},
                    onSearchQueryChanged = {},
                    onSettingsClick = {},
                    onAllAppsDrawerClose = {},
                    onAllAppsDrawerOpen = {}
                )
            )
        }
    }
}
