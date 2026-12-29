package dev.mnascimentos.aureole.feature.home

import android.appwidget.AppWidgetHost
import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.homeAppearanceState
import dev.mnascimentos.aureole.composable.homeGroupsState
import dev.mnascimentos.aureole.composable.homeWidgetsState
import dev.mnascimentos.aureole.composable.rememberFromHomeAreas
import dev.mnascimentos.aureole.composable.undo.AureoleUndoSnackbar
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.designsystem.model.asString
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AppMotion
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.HOME_CONTENT_HAZE_LAYER
import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import dev.mnascimentos.aureole.core.designsystem.utils.LocalSharedTransitionScope
import dev.mnascimentos.aureole.core.designsystem.utils.previewBlurSource
import dev.mnascimentos.aureole.feature.home.components.common.HomeHoldRingLayer
import dev.mnascimentos.aureole.feature.home.components.common.HomeScreenFolderOverlays
import dev.mnascimentos.aureole.feature.home.components.common.WallpaperBackground
import dev.mnascimentos.aureole.feature.home.components.common.customizeRecede
import dev.mnascimentos.aureole.feature.home.components.common.rememberHomeHoldController
import dev.mnascimentos.aureole.feature.home.components.containers.EditContainerScreen
import dev.mnascimentos.aureole.feature.home.components.containers.model.EditContainerScreenParams
import dev.mnascimentos.aureole.feature.home.components.overlays.CustomizeBottomSheet
import dev.mnascimentos.aureole.feature.home.components.overlays.HomeOverlaysContent
import dev.mnascimentos.aureole.feature.home.components.overlays.drawerPullDim
import dev.mnascimentos.aureole.feature.home.components.overlays.drawerPullScale
import dev.mnascimentos.aureole.feature.home.components.overlays.homeDragGestures
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeSheetOptions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.isCustomizeShowcase
import dev.mnascimentos.aureole.feature.home.components.overlays.rememberSwipeDownNested
import dev.mnascimentos.aureole.feature.home.components.overlays.rememberSwipeUpNested
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.homeScrubberBottomPadding
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.isHomeDragAttached
import dev.mnascimentos.aureole.feature.home.components.widgets.EditWidgetGroupScreen
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetGroupActions
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetGroupParams
import dev.mnascimentos.aureole.feature.home.components.widgets.model.getWidgetIdsForStack
import dev.mnascimentos.aureole.feature.home.components.widgets.model.isWidgetDotsEnabled
import dev.mnascimentos.aureole.feature.home.extensions.rememberHomeScreenExclusion
import dev.mnascimentos.aureole.feature.home.grid.AddContainerDialog
import dev.mnascimentos.aureole.feature.home.grid.EditGridItemDialog
import dev.mnascimentos.aureole.feature.home.model.DrawerDragState
import dev.mnascimentos.aureole.feature.home.model.HomeCustomizeMotion
import dev.mnascimentos.aureole.feature.home.model.HomeDragParams
import dev.mnascimentos.aureole.feature.home.model.HomeOverlaysConfig
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.HomeScreenBodyConfig
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.isHoldDemo
import dev.mnascimentos.aureole.feature.home.model.isHoldTutorial
import dev.mnascimentos.aureole.feature.home.model.isOverlayActive
import dev.mnascimentos.aureole.feature.home.model.toCallbacks

private const val DEFAULT_APP_WIDGET_HOST_ID = 1024

@Composable
private fun rememberDrawerDrag(): DrawerDragState {
    val isAnimated = AppMotion.areAnimationsEnabled
    return remember(isAnimated) { DrawerDragState(isAnimated = isAnimated) }
}

@Composable
fun HomeScreen(
    appWidgetHost: AppWidgetHost?,
    modifier: Modifier = Modifier,
    // With the animations off the drawer ends a drag at its final state, with no animation.
    drawerDrag: DrawerDragState = rememberDrawerDrag()
) {
    val uiState = LocalHomeUiState.current
    val actions = LocalHomeActions.current
    val listState = rememberLazyListState()
    val favListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    val widgetRowHeight = rememberFromHomeAreas(uiState) { it.widgets.widgetRowHeight }
    val currentHeightPx = rememberWidgetRowHeightPx(widgetRowHeight, density)

    // Read by the alphabet alone: a finger moving along the edge must not compose the home or the apps list again.
    val externalTouchY = remember { mutableFloatStateOf(-1f) }
    val readExternalTouchY = remember(externalTouchY) { { externalTouchY.floatValue } }
    val resetExternalTouchY = remember(externalTouchY) { { externalTouchY.floatValue = -1f } }
    var isEdgeScrubbing by remember { mutableStateOf(false) }
    var screenHeightPx by remember { mutableFloatStateOf(0f) }
    var screenWidthPx by remember { mutableFloatStateOf(0f) }

    val dragModifier = Modifier.homeDragModifier(
        screenWidthPx = screenWidthPx,
        screenHeightPx = screenHeightPx,
        onExternalTouchYChange = { externalTouchY.floatValue = it },
        onEdgeScrubChange = { isEdgeScrubbing = it },
        drawerDrag = drawerDrag
    )

    val hazeState = LocalHazeState.current ?: rememberHazeState()
    val isGestureOn = isEdgeScrubbing || actions.gridGestureTracker.isHoldDragging
    val isOverlayActive = rememberFromHomeAreas(uiState) { it.isOverlayActive }

    @OptIn(ExperimentalSharedTransitionApi::class)
    SharedTransitionLayout {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .onGloballyPositioned {
                        screenHeightPx = it.size.height.toFloat()
                        screenWidthPx = it.size.width.toFloat()
                    }
                    .rememberHomeScreenExclusion(uiState)
                    // The edge scrub opens the drawer under the finger, and a component dragged out of a hold takes
                    // the home into edit mode under it: keep the gesture alive until the finger lifts.
                    .then(if (isHomeDragAttached(isOverlayActive, isGestureOn)) dragModifier else Modifier)
            ) {
                HomeScreenBody(
                    HomeScreenBodyConfig(
                        uiState = uiState,
                        actions = actions,
                        appWidgetHost = appWidgetHost,
                        currentHeightPx = currentHeightPx,
                        favListState = favListState,
                        listState = listState,
                        hazeState = hazeState,
                        externalTouchY = readExternalTouchY,
                        coroutineScope = coroutineScope,
                        screenHeightPx = screenHeightPx,
                        onExternalTouchYReset = resetExternalTouchY,
                        drawerDrag = drawerDrag
                    )
                )
                HomeUndoSnackbar(uiState = uiState, actions = actions)
            }
        }
    }
}

/** Home vertical swipes and the alphabet edge scrub, for the current hand and screen size. */
@Composable
private fun Modifier.homeDragModifier(
    screenWidthPx: Float,
    screenHeightPx: Float,
    onExternalTouchYChange: (Float) -> Unit,
    onEdgeScrubChange: (Boolean) -> Unit,
    drawerDrag: DrawerDragState
): Modifier {
    val uiState = LocalHomeUiState.current
    val actions = LocalHomeActions.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val down = rememberSwipeDownNested(uiState, actions)
    val up = rememberSwipeUpNested(uiState, actions)
    // A swipe that is off installs nothing: the home and what is on it keep every touch.
    val nested = this.then(down.modifier).then(up.modifier)
    return nested.homeDragGestures(
        HomeDragParams(
            isLeftHandedMode = uiState.isLeftHandedMode,
            // No alphabet in landscape, so no edge scrub there either.
            isAlphabetScrubberDisabled = uiState.isAlphabetScrubberDisabled || isLandscape,
            screenHeightPx = screenHeightPx,
            screenWidthPx = screenWidthPx,
            isAllAppsDrawerOpen = uiState.isAllAppsDrawerOpen,
            density = density,
            scrubberBottomPadding = homeScrubberBottomPadding(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            ),
            isSwipeDownEnabled = down.canOpen,
            isSwipeUpEnabled = up.canOpen,
            onAllAppsDrawerOpen = actions.onAllAppsDrawerOpen,
            onAllAppsDrawerOpenFromEdge = actions.onAllAppsDrawerOpenFromEdge,
            onExpandNotificationShade = {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                actions.onExpandNotificationShade()
            },
            onExternalTouchYChange = onExternalTouchYChange,
            onEdgeScrubChange = onEdgeScrubChange,
            drawerDrag = drawerDrag.toCallbacks(
                scope = scope,
                onOpen = actions.onAllAppsDrawerOpen,
                onConfirm = { haptics.performHapticFeedback(HapticFeedbackType.Confirm) }
            )
        )
    )
}

@Composable
private fun rememberWidgetRowHeightPx(height: Dp, density: Density): Float {
    val heightPx by remember(height) {
        mutableFloatStateOf(with(density) { height.toPx() })
    }
    return heightPx
}

@Composable
private fun BoxScope.HomeUndoSnackbar(uiState: MainUiState, actions: HomeScreenActions) {
    AureoleUndoSnackbar(
        // During the onboarding its layer draws the offer above itself (the preset's undo).
        state = uiState.undoSnackbar.takeIf { uiState.onboarding.stage == OnboardingStage.COMPLETED },
        isLeftHanded = uiState.isLeftHandedMode,
        onUndo = actions.onUndo,
        onTimeout = actions.onUndoExpired,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .padding(AureoleDS.dimens.small)
    )
}

@Composable
private fun BoxScope.HomeScreenBody(
    config: HomeScreenBodyConfig
) {
    val onboarding = config.uiState.onboarding
    // Haze draws nothing in a preview or screenshot render: the onboarding sheets and scrims that dim the whole
    // home get the blur by hand there. On a device `previewBlurSource` is a no-op.
    val isHomeBlurredByOnboarding = onboarding.isChoosingPreset || onboarding.activePicker != null ||
        (onboarding.stage == OnboardingStage.CHECKLIST && onboarding.isChecklistExpanded)
    // One hold for the whole home: components and empty spots open the Customize when the ring closes.
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val holdController = rememberHomeHoldController(
        onCustomize = config.actions.onOpenCustomizeBottomSheet,
        isTutorial = config.uiState.isHoldTutorial(isLandscape),
        isDemo = config.uiState.isHoldDemo
    )
    val customizeMotion = remember(holdController) { HomeCustomizeMotion(holdController.ring) }
    val homeContentHazeModifier = Modifier
        .then(if (isHomeBlurredByOnboarding) Modifier.previewBlurSource() else Modifier)
        // One layer above the wallpaper, a source too, so the glass cards in the home have it to blur.
        .hazeSource(state = config.hazeState, zIndex = HOME_CONTENT_HAZE_LAYER)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawerPullDim(config.drawerDrag)
            .then(homeContentHazeModifier)
    ) {
        WallpaperBackground(
            customWallpaperPath = config.uiState.customWallpaperPath.takeIf { config.uiState.isCustomWallpaperSet },
            wallpaperScaleType = config.uiState.wallpaperScaleType,
            adjustments = config.uiState.wallpaperAdjustments,
            hazeState = config.hazeState
        )

        // No global spinner: the grid comes from preferences at once, and app lists show their own
        // skeleton until the first app sync lands (FUE-24).
        Box(modifier = Modifier.fillMaxSize().drawerPullScale(config.drawerDrag).customizeRecede(customizeMotion)) {
            val widgetHost = config.appWidgetHost ?: AppWidgetHost(LocalContext.current, DEFAULT_APP_WIDGET_HOST_ID)
            val homeActions = config.actions.copy(holdController = holdController, customizeMotion = customizeMotion)
            CompositionLocalProvider(LocalHomeActions provides homeActions) {
                MainHomeLayout(
                    appWidgetHost = widgetHost,
                    currentHeightPx = config.currentHeightPx,
                    favListState = config.favListState,
                    hazeState = config.hazeState,
                )
            }
        }
    }
    // Over the home and outside it, so it is never in what the backdrops blur.
    HomeHoldRingLayer(ring = holdController.ring, onWavesArrive = holdController.onCustomize)

    val overlaysConfig = HomeOverlaysConfig(
        uiState = config.uiState,
        actions = config.actions.copy(customizeMotion = customizeMotion),
        listState = config.listState,
        hazeState = config.hazeState,
        externalTouchY = config.externalTouchY,
        coroutineScope = config.coroutineScope,
        screenHeightPx = config.screenHeightPx,
        appWidgetHost = config.appWidgetHost,
        onExternalTouchYReset = config.onExternalTouchYReset,
        drawerDrag = config.drawerDrag
    )

    HomeOverlaysContent(overlaysConfig)

    HomeScreenFolderOverlays(
        hazeState = config.hazeState,
        appWidgetHost = config.appWidgetHost
    )

    HomeOverlaysDialogsAndErrors(config = overlaysConfig)
}

@Composable
private fun HomeOverlaysDialogsAndErrors(config: HomeOverlaysConfig) {
    val groups = homeGroupsState()
    if (config.uiState.showCustomizeBottomSheet) {
        CustomizeBottomSheet(
            uiState = config.uiState,
            actions = config.actions,
            onDismissRequest = config.actions.onCloseCustomizeBottomSheet,
            options = CustomizeSheetOptions(isShowcase = config.uiState.isCustomizeShowcase)
        )
    }

    HomeEditClockOverlay(config = config)

    HomeEditGridItemOverlay(config = config)
    HomeEditContainerOverlay(config = config)

    // Last, so it draws over the edit sheets that open it (the group's "Add component"): always visible and focused.
    if (config.uiState.showAddContainerDialog) {
        AddContainerDialog(
            onDismissRequest = config.actions.onCloseAddContainerDialog,
            onSelectType = { type ->
                // "Widgets" opens the widget picker; the group comes with the widget picked.
                if (type == LauncherItemType.WIDGET_LIST) {
                    config.actions.onAddWidgetGroup()
                    config.actions.onCloseAddContainerDialog()
                } else {
                    config.actions.onAddGridItem(type, null, null)
                }
            },
            isNested = (config.uiState.targetParentContainerId != null),
            showsGroupStartHere = !groups.isContainerTipsSeen
        )
    }

    val context = LocalContext.current
    val gridError = config.uiState.gridErrorMessage?.asString()
    gridError?.let { message ->
        LaunchedEffect(message) {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            config.actions.onDismissGridError()
        }
    }
}

@Composable
private fun HomeEditGridItemOverlay(config: HomeOverlaysConfig) {
    val appearance = homeAppearanceState()
    config.uiState.editingGridItem?.let { editingItem ->
        val widgetsState = homeWidgetsState()
        if (editingItem.type == LauncherItemType.WIDGET_LIST) {
            EditWidgetGroupScreen(
                params = EditWidgetGroupParams(
                    item = editingItem,
                    widgets = widgetsState.getWidgetIdsForStack(editingItem.id),
                    appWidgetHost = config.appWidgetHost,
                    isIndicatorEnabled = widgetsState.isWidgetDotsEnabled(editingItem.id, config.uiState.isLandscape),
                    hazeState = if (appearance.isHazeEnabled) config.hazeState else null
                ),
                actions = EditWidgetGroupActions(
                    onToggleIndicator = { config.actions.onToggleWidgetStackDots(editingItem.id) },
                    onRemoveWidget = { config.actions.onRemoveWidgetClick(it, editingItem.id) },
                    onAddWidgetClick = { config.actions.onAddWidgetClick(editingItem.id) },
                    onDismissRequest = config.actions.onCloseEditGridItemDialog,
                    onReorderWidgets = { config.actions.onReorderWidgets(it, editingItem.id) },
                    onSettingsClick = config.actions.onSettingsClick,
                    onReconfigure = config.actions.onReconfigureWidget
                )
            )
        } else {
            EditGridItemDialog(
                item = editingItem,
                onDismissRequest = config.actions.onCloseEditGridItemDialog,
                onDeleteConfirm = { id -> config.actions.onRemoveGridItem(id) }
            )
        }
    }
}

@Composable
private fun HomeEditContainerOverlay(config: HomeOverlaysConfig) {
    val groups = homeGroupsState()
    val appearance = homeAppearanceState()
    if (groups.isEditContainerDialogVisible && groups.editingContainerId != null) {
        val editingPanel = groups.containers[groups.editingContainerId]
            ?: ContainerModel(id = groups.editingContainerId)

        key(editingPanel.id, groups.editContainerOpenCount) {
            EditContainerScreen(
                params = EditContainerScreenParams(
                    panel = editingPanel,
                    allApps = config.uiState.apps,
                    hazeState = if (appearance.isHazeEnabled) config.hazeState else null,
                    onDismiss = { config.actions.onCloseEditContainerDialog(editingPanel.id) },
                    onSave = config.actions.onSaveContainerModel,
                    isNew = groups.editingContainerIsNew,
                    areTipsSeen = groups.isContainerTipsSeen,
                    onTipsSeen = config.actions.onContainerTipsSeen,
                    homeSize = groups.containerSizes[editingPanel.id]
                )
            )
        }
    }
}

@AureolePreview
@Composable
private fun HomeScreenPreview() {
    val context = LocalContext.current
    AureoleLauncherTheme {
        HomeScreen(appWidgetHost = AppWidgetHost(context, DEFAULT_APP_WIDGET_HOST_ID))
    }
}
