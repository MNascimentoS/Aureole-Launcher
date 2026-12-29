package dev.mnascimentos.aureole.feature.home.components.overlays

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import dev.mnascimentos.aureole.composable.homeAppearanceState
import dev.mnascimentos.aureole.core.designsystem.components.AureoleOverlayBackdrop
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.model.rememberAureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import dev.mnascimentos.aureole.feature.home.components.common.HomeHoldFloodLayer
import dev.mnascimentos.aureole.feature.home.components.common.rememberCustomizeFlood
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.addCustomizeItem
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.rememberOpenSettings
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddWidgetsActions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddWidgetsOptions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CUSTOMIZE_SHOWCASE_MS
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeOverlayParams
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizePage
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeSettingsRequest
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeSheetOptions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.customizeShowcaseProgress
import dev.mnascimentos.aureole.feature.home.components.overlays.model.hubGlassFor
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.settings.model.AreaSheetFrame
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import kotlinx.coroutines.delay

/** Lets the sheet slide out before the caller removes it. */
private const val DISMISS_DELAY_MS = 300L

/** Same fade as the backdrop of a single sheet. */
private const val BACKDROP_FADE_MS = 300

/**
 * Customize sheet: Layout, Appearance, Behavior, "Add widgets to home" and Settings. Appearance and
 * Behavior slide in from the side as pages of this same sheet, with no back arrow: the system back brings the
 * rows, dragging down or tapping outside closes the Customize. "Add widgets to home" opens the full-screen
 * "Add widgets" ([CustomizePage]), and closing it comes back to the sheet, at rest.
 *
 * With [CustomizeSheetOptions.isShowcase] (the onboarding's customize step) the same sheet is only shown: no row
 * responds, back, drag-down and tap-outside do nothing, and the ring on the header logo fills in
 * [CUSTOMIZE_SHOWCASE_MS], then the sheet closes itself. It is read once, when it opens.
 */
@Composable
fun CustomizeBottomSheet(
    uiState: MainUiState,
    actions: HomeScreenActions,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    options: CustomizeSheetOptions = CustomizeSheetOptions()
) {
    var isVisible by remember { mutableStateOf(true) }
    var page by remember { mutableStateOf(options.initialPage) }
    val customizeState = rememberAureoleEditOverlayState()
    val showcaseProgress = rememberShowcaseCountdown(options.isShowcase) { isVisible = false }
    val frame = remember(customizeState) { AreaSheetFrame(state = customizeState, onDismissed = { isVisible = false }) }
    val motion = actions.customizeMotion
    var isUndoOffered by remember { mutableStateOf(false) }
    // The Undo of what closing the sheet saved stays up, until a new hold on the home asks for the Customize again.
    DismissAfterSlide(
        isVisible = isVisible,
        isHeld = isUndoOffered && motion?.ring?.center == null,
        onDismissRequest = onDismissRequest
    )

    val isUp = isVisible && page.hasBackdrop(frame)
    ShareHome(actions = actions, isReceded = isVisible, isCovered = isUp)
    val isFlooding = rememberCustomizeFlood(ring = motion?.ring, isVisible = isVisible)

    CompositionLocalProvider(LocalLeftHanded provides uiState.isLeftHandedMode) {
        Box(modifier = modifier.fillMaxSize()) {
            CustomizeBackdrop(isUp, isFlooding, motion?.ring)
            CustomizeOverlay(
                uiState = uiState,
                actions = actions,
                params = CustomizeOverlayParams(
                    isVisible = isVisible && page != CustomizePage.ADD_WIDGETS,
                    onHide = { isVisible = false },
                    // The rows still slide away under a page: only the first tap counts.
                    onOpenPage = { if (page == CustomizePage.MAIN) page = it },
                    frame = frame,
                    onOpenSettings = rememberOpenSettings(actions.onSettingsClick, onCovered = onDismissRequest),
                    showcaseProgress = showcaseProgress,
                    ring = motion?.ring,
                    isFlooding = isFlooding
                ),
                state = customizeState
            )
            CustomizeSettingsPage(
                request = CustomizeSettingsRequest(
                    // With none open the area does not matter.
                    area = page.settingsArea ?: SettingsArea.APPEARANCE,
                    isOpen = isVisible && page.settingsArea != null,
                    frame = frame,
                    onClosed = {
                        page = CustomizePage.MAIN
                        customizeState.collapse()
                    },
                    onKeepAlive = { isUndoOffered = it }
                ),
                isUndoOffered = isUndoOffered,
                onSettingsChanged = actions.onReloadSettings,
                settings = options.settings
            )
            CustomizeAddWidgetsPage(
                isVisible = isVisible && page == CustomizePage.ADD_WIDGETS,
                actions = actions,
                onBack = { page = CustomizePage.MAIN },
                onAdded = { isVisible = false },
                options = options.addWidgets ?: homeAppearanceState().hubOptions(options.initialAddItem)
            )
        }
    }
}

/** How the widget hub opens for this home: its header offset and its "Cards and glass". */
private fun AppearanceUiState.hubOptions(initialSelected: CustomizeAddItem?) = AddWidgetsOptions(
    headerOffsetPercent = headerOffsetPercent,
    glass = hubGlassFor(isHazeEnabled, isHazeSupported, hazeOpacity),
    initialSelected = initialSelected
)

/**
 * The home steps back while the Customize is up, and comes forward as it starts to close. Once nothing covers
 * it ([isCovered]), back and the swipes are its own again, even if only the Undo is left of the Customize.
 */
@Composable
private fun ShareHome(actions: HomeScreenActions, isReceded: Boolean, isCovered: Boolean) {
    val motion = actions.customizeMotion
    LaunchedEffect(isCovered) { actions.onCustomizeLeaving(!isCovered) }
    DisposableEffect(motion, isReceded) {
        motion?.isReceded = isReceded
        onDispose { motion?.isReceded = false }
    }
}

/** The widget hub: the item picked goes to the home, flying from where it was, and the Customize closes. */
@Composable
private fun CustomizeAddWidgetsPage(
    isVisible: Boolean,
    actions: HomeScreenActions,
    onBack: () -> Unit,
    onAdded: () -> Unit,
    options: AddWidgetsOptions
) {
    CustomizeAddWidgetsScreen(
        isVisible = isVisible,
        actions = AddWidgetsActions(
            onBack = onBack,
            onAdd = { item ->
                actions.addCustomizeItem(item)
                onAdded()
            },
            onTakeOff = { bounds -> actions.customizeMotion?.takeOff(bounds, SystemClock.uptimeMillis()) }
        ),
        options = options
    )
}

/** The area of the settings the Customize has open; with none, only while an Undo is offered. */
@Composable
private fun CustomizeSettingsPage(
    request: CustomizeSettingsRequest,
    isUndoOffered: Boolean,
    onSettingsChanged: () -> Unit,
    settings: (@Composable (CustomizeSettingsRequest) -> Unit)?
) {
    if (!request.isOpen && !isUndoOffered) return
    settings?.invoke(request) ?: CustomizeSettingsHost(request = request, onSettingsChanged = onSettingsChanged)
}

/**
 * Whether the home stays blurred behind this page: always but for a sheet sliding out to close. It stays while the
 * sheet grows into "Add widgets" or gives its place to another sheet of the settings, so the home never shows sharp in
 * between.
 */
private fun CustomizePage.hasBackdrop(frame: AreaSheetFrame): Boolean =
    this == CustomizePage.ADD_WIDGETS || frame.state.internalVisible || frame.page?.keepsBackdrop == true

/**
 * The home blurred and dark behind the Customize, and the waves of [ring] that become its sheet. While [isFlooding] the
 * waves already darkened the home: the backdrop goes on from there instead of fading in.
 */
@Composable
private fun CustomizeBackdrop(isVisible: Boolean, isFlooding: Boolean, ring: HomeHoldRing?) {
    AnimatedVisibility(
        visible = isVisible,
        enter = if (isFlooding) EnterTransition.None else fadeIn(tween(BACKDROP_FADE_MS)),
        exit = fadeOut(tween(BACKDROP_FADE_MS))
    ) {
        AureoleOverlayBackdrop(
            hazeState = LocalHazeState.current,
            modifier = Modifier.fillMaxSize().graphicsLayer { alpha = ring?.flood?.backdropAlpha ?: 1f }
        )
    }
    ring?.let { HomeHoldFloodLayer(ring = it) }
}

/** Once hidden, waits for the sheet to slide out, and while [isHeld], then asks to be removed. */
@Composable
private fun DismissAfterSlide(isVisible: Boolean, isHeld: Boolean, onDismissRequest: () -> Unit) {
    if (isVisible || isHeld) return
    LaunchedEffect(Unit) {
        delay(DISMISS_DELAY_MS)
        onDismissRequest()
    }
}

/**
 * The showcase countdown when [isShowcase] (read once): 0 to 1 over [CUSTOMIZE_SHOWCASE_MS], then [onDone]. On a
 * frame clock, not an animation: with the system animations off it still takes the same time. Null otherwise.
 */
@Composable
private fun rememberShowcaseCountdown(isShowcase: Boolean, onDone: () -> Unit): FloatState? {
    val showcase = remember { isShowcase }
    val progress = remember { mutableFloatStateOf(0f) }
    if (!showcase) return null
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (progress.floatValue < 1f) {
            progress.floatValue = customizeShowcaseProgress(withFrameMillis { it } - start)
        }
        onDone()
    }
    return progress
}

@AureolePreview
@Composable
private fun CustomizeBottomSheetPreview() {
    val actions = HomeScreenActions(
        onWidgetRowHeightChanged = {},
        onAddWidgetClick = {},
        onRemoveWidgetClick = { _, _ -> },
        onAppClick = {},
        onExpandNotificationShade = {},
        onFolderIntent = {},
        onSetAddAppToFolderDialogVisible = {},
        onSetRenameFolderDialogVisible = {},
        onSearchQueryChanged = {},
        onSettingsClick = {},
        onAllAppsDrawerClose = {},
        onAllAppsDrawerOpen = {},
        onEnterGridEditMode = {},
        onCancelGridEditMode = {},
        onSaveGridEditMode = {}
    )
    AureoleLauncherTheme {
        CustomizeBottomSheet(
            uiState = MainUiState(),
            actions = actions,
            onDismissRequest = {}
        )
    }
}
