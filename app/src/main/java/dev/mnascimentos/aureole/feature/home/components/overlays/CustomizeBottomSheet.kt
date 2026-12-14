package dev.mnascimentos.aureole.feature.home.components.overlays

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleEditOverlay
import dev.mnascimentos.aureole.core.designsystem.components.AureoleLogoRing
import dev.mnascimentos.aureole.core.designsystem.components.AureoleOverlayBackdrop
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.model.LOGO_RING_LOGO_FRACTION_LARGE
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.model.OverlayHostSpec
import dev.mnascimentos.aureole.core.designsystem.model.rememberAureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import dev.mnascimentos.aureole.core.designsystem.utils.reportsSheetScroll
import dev.mnascimentos.aureole.feature.home.components.common.HomeHoldFloodLayer
import dev.mnascimentos.aureole.feature.home.components.common.floodEntrance
import dev.mnascimentos.aureole.feature.home.components.common.rememberCustomizeFlood
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.addCustomizeItem
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.blockingTouches
import dev.mnascimentos.aureole.feature.home.components.overlays.extensions.openCustomizeRow
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddWidgetsActions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CUSTOMIZE_SHOWCASE_MS
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeOverlayParams
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizePage
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeSettingsRequest
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeSheetOptions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.customizeShowcaseProgress
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import kotlinx.coroutines.delay

/** Lets the sheet slide out before the caller removes it. */
private const val DISMISS_DELAY_MS = 300L

/** Same fade as the backdrop of a single sheet. */
private const val BACKDROP_FADE_MS = 300

/** Most of the screen the sheet takes, at rest and expanded. */
private const val CUSTOMIZE_HEIGHT_FRACTION = 0.9f

/**
 * Customize sheet: Layout, Appearance, Behavior, "Add widgets to home" and Settings (RF-01, D-43). Appearance and
 * Behavior open their list of the settings in place of the sheet and "Add widgets to home" the full-screen
 * "Add widgets" ([CustomizePage]); closing any of them comes back to the sheet, at rest.
 *
 * With [CustomizeSheetOptions.isShowcase] (the onboarding's customize step) the same sheet is only shown: no row
 * responds, back, drag-down and tap-outside do nothing, and the ring on the header logo fills in
 * [CUSTOMIZE_SHOWCASE_MS], then the sheet closes itself (RF-01 to RF-03, RF-09). It is read once, when it opens.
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
    DismissAfterSlide(isVisible = isVisible, onDismissRequest = onDismissRequest)

    val motion = actions.customizeMotion
    // The home steps back while the Customize is up, and comes forward as it starts to close (D-32).
    DisposableEffect(motion, isVisible) {
        motion?.isReceded = isVisible
        onDispose { motion?.isReceded = false }
    }

    val isFlooding = rememberCustomizeFlood(ring = motion?.ring, isVisible = isVisible)

    // An area of the settings brings its own backdrop (the settings host's): this one fades while it is up. It stays
    // while the sheet grows into "Add widgets", so the home never shows sharp in between.
    val isBackdropVisible = isVisible &&
        (page == CustomizePage.ADD_WIDGETS || (page == CustomizePage.MAIN && customizeState.internalVisible))
    CompositionLocalProvider(LocalLeftHanded provides uiState.isLeftHandedMode) {
        Box(modifier = modifier.fillMaxSize()) {
            CustomizeBackdrop(isVisible = isBackdropVisible, isFlooding = isFlooding, ring = motion?.ring)
            CustomizeOverlay(
                uiState = uiState,
                actions = actions,
                params = CustomizeOverlayParams(
                    isVisible = isVisible && page == CustomizePage.MAIN,
                    onHide = { isVisible = false },
                    onOpenPage = { page = it },
                    showcaseProgress = showcaseProgress,
                    ring = motion?.ring,
                    isFlooding = isFlooding
                ),
                state = customizeState
            )
            CustomizeSettingsPage(
                area = page.settingsArea,
                isVisible = isVisible,
                onClosed = { page = CustomizePage.MAIN },
                onSettingsChanged = actions.onReloadSettings,
                settings = options.settings
            )
            CustomizeAddWidgetsScreen(
                isVisible = isVisible && page == CustomizePage.ADD_WIDGETS,
                actions = AddWidgetsActions(
                    onBack = { page = CustomizePage.MAIN },
                    onAdd = { item ->
                        actions.addCustomizeItem(item)
                        isVisible = false
                    },
                    onTakeOff = { bounds -> motion?.takeOff(bounds, SystemClock.uptimeMillis()) }
                ),
                initialSelected = options.initialAddItem
            )
        }
    }
}

/** The [area] of the settings the Customize has open (D-25, D-43); with none, only while an Undo is offered. */
@Composable
private fun CustomizeSettingsPage(
    area: SettingsArea?,
    isVisible: Boolean,
    onClosed: () -> Unit,
    onSettingsChanged: () -> Unit,
    settings: (@Composable (CustomizeSettingsRequest) -> Unit)?
) {
    var keepsSettings by remember { mutableStateOf(false) }
    if (area == null && !keepsSettings) return
    val request = CustomizeSettingsRequest(
        // With none open, no sheet is up and the area does not matter.
        area = area ?: SettingsArea.APPEARANCE,
        isOpen = isVisible && area != null,
        onClosed = onClosed,
        onKeepAlive = { keepsSettings = it }
    )
    settings?.invoke(request) ?: CustomizeSettingsHost(request = request, onSettingsChanged = onSettingsChanged)
}

/**
 * The home blurred and dark behind the Customize, and the waves of [ring] that become its sheet. While [isFlooding] the
 * waves already darkened the home (D-36): the backdrop goes on from there instead of fading in.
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

/** Once hidden, waits for the sheet to slide out, then asks to be removed. */
@Composable
private fun DismissAfterSlide(isVisible: Boolean, onDismissRequest: () -> Unit) {
    if (isVisible) return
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

@Composable
private fun CustomizeOverlay(
    uiState: MainUiState,
    actions: HomeScreenActions,
    params: CustomizeOverlayParams,
    state: AureoleEditOverlayState
) {
    val onHide = params.onHide
    val showcaseProgress = params.showcaseProgress
    val isShowcase = showcaseProgress != null
    AureoleEditOverlay(
        onDismissRequest = onHide,
        state = state,
        params = AureoleEditOverlayParams(
            config = AureoleEditOverlayConfig(
                title = stringResource(R.string.home_customize_title),
                isVisible = params.isVisible,
                isLeftHanded = uiState.isLeftHandedMode,
                // No logo on the title line: Settings is the last row (RF-14). Only the showcase keeps its slot,
                // for the countdown ring.
                showHeaderAction = isShowcase,
                hasExternalBackdrop = true,
                // It opens showing every row, no taller than them: at rest up to the height of an expanded sheet, and
                // in landscape all the height there is (D-47).
                restHeightFraction = CUSTOMIZE_HEIGHT_FRACTION,
                expandedHeightFraction = CUSTOMIZE_HEIGHT_FRACTION,
                host = OverlayHostSpec(isTallInLandscape = true),
                isLocked = isShowcase,
                headerAccessory = showcaseProgress?.let { progress -> { CustomizeShowcaseRing(progress) } },
                entrance = params.ring?.takeIf { params.isFlooding }?.let { remember(it) { floodEntrance(it) } },
                onRestBounds = params.ring?.let { it::measureSheet }
            ),
            sheetContent = {
                val scrollState = rememberScrollState()
                val cascades = remember { !params.isFlooding }
                Column(
                    modifier = Modifier
                        .blockingTouches(isShowcase)
                        .reportsSheetScroll(scrollState)
                        .verticalScroll(scrollState, enabled = !isShowcase)
                ) {
                    CustomizeRowsSection(
                        onRow = { item ->
                            if (isShowcase) return@CustomizeRowsSection
                            actions.openCustomizeRow(item, onOpenPage = params.onOpenPage, onHide = onHide)
                        },
                        isLeftHanded = uiState.isLeftHandedMode,
                        cascades = cascades
                    )
                }
            }
        )
    )
}

/** The header logo inside its ring, filling as the showcase runs out; it has no click. */
@Composable
private fun CustomizeShowcaseRing(progress: FloatState) {
    // The header slot already centers it in 48 dp, on the title line.
    AureoleLogoRing(
        progress = progress.floatValue,
        modifier = Modifier.size(AureoleDS.dimens.iconXLargeMedium),
        logoFraction = LOGO_RING_LOGO_FRACTION_LARGE,
        isProgressAnimated = false
    )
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
