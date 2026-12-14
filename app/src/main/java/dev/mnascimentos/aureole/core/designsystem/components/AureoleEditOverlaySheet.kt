package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.core.designsystem.model.AnchoredPreview
import dev.mnascimentos.aureole.core.designsystem.model.AnchoredSheetState
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.LocalOverlayLayout
import dev.mnascimentos.aureole.core.designsystem.model.OVERLAY_PREVIEW_TAG
import dev.mnascimentos.aureole.core.designsystem.model.OverlayHeaderTitle
import dev.mnascimentos.aureole.core.designsystem.model.OverlayLayout
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetDecorations
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetMotion
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetStateData
import dev.mnascimentos.aureole.core.designsystem.model.SheetBounds
import dev.mnascimentos.aureole.core.designsystem.model.StackedSheetMotion
import dev.mnascimentos.aureole.core.designsystem.model.hasHeaderAction
import dev.mnascimentos.aureole.core.designsystem.model.isTallSheet
import dev.mnascimentos.aureole.core.designsystem.model.landscapeSheetFraction
import dev.mnascimentos.aureole.core.designsystem.model.overlayLayoutFor
import dev.mnascimentos.aureole.core.designsystem.model.stackedMaxSheetWidth
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import dev.mnascimentos.aureole.core.designsystem.utils.previewAlphaOf
import dev.mnascimentos.aureole.core.designsystem.utils.scrimTapToDismiss
import kotlin.math.min

private const val ANIMATION_DURATION_MS = 300

/** The sheet slides out faster than it comes in. */
private const val SHEET_EXIT_MS = 250

/** Lets the entry spring settle to the pixel instead of stopping 1% short. */
private const val SHEET_SLIDE_THRESHOLD = 0.001f
private val OpeningSpec = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
    visibilityThreshold = SHEET_SLIDE_THRESHOLD
)

@Composable
internal fun OverlayContentBox(
    stateData: OverlaySheetStateData,
    params: AureoleEditOverlayParams,
    hazeState: HazeState?
) {
    val localHaze = LocalHazeState.current
    val effectiveHazeState = hazeState ?: localHaze

    val tapOutside = if (params.config.dismissOnTapOutside) {
        Modifier.scrimTapToDismiss(stateData.triggerDismiss)
    } else {
        Modifier
    }
    val isInPlace = params.config.entrance != null
    val opening = rememberSheetOpening(isAnimated = stateData.effectiveAnimated && !isInPlace, spec = OpeningSpec)
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .then(tapOutside)
    ) {
        if (!params.config.hasExternalBackdrop && !params.config.host.hasExternalBackdrop) {
            AureoleOverlayBackdrop(
                hazeState = effectiveHazeState,
                modifier = Modifier
                    .fillMaxSize()
                    .fadeWith(stateData, opening)
            )
        }
        val density = LocalDensity.current
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val overlayLayout = overlayLayoutFor(
            width = with(density) { maxWidth.toPx() },
            height = screenHeightPx,
            hasPreview = params.previewContent != null
        )
        val isTall = isTallSheet(overlayLayout, isLandscape = maxWidth > maxHeight, host = params.config.host)
        val bounds = safeSheetBounds(screenHeightPx, isTall, params.config)
        val motion = remember { OverlaySheetMotion() }

        val state = AnchoredSheetState(bounds, motion, stateData.isExpanded)
        val maxSheetWidth = params.config.host.maxSheetWidth
        val hiddenFraction = rememberSheetHiddenFraction(stateData, isInPlace, opening)
        // Above the sheet the preview only fades as it expands (D-04); next to it (clock-round-13 RF-11) or pinned
        // (clock-round-14 RF-01), never.
        val pins = params.config.pinsPreview && params.previewContent != null
        val alpha: () -> Float = { previewAlphaOf(overlayLayout, motion, stateData.isExpanded, bounds, pins) }
        val preview: @Composable () -> Unit = {
            PreviewSlot(params.previewContent, alpha, overlayLayout, Modifier.fadeWith(stateData, opening))
        }
        val sheet: @Composable () -> Unit = { SheetSurface(stateData, params, bounds, motion) }
        when (overlayLayout) {
            OverlayLayout.STACKED -> AnchoredPreviewLayout(
                state = state,
                maxSheetWidth = stackedMaxSheetWidthPx(maxSheetWidth, isLandscape = maxWidth > maxHeight),
                motion = StackedSheetMotion(hiddenFraction, alpha, pins),
                preview = AnchoredPreview(preview, params.previewReserveContent?.let { previewReserveSlot(it) }),
                sheet = sheet
            )
            OverlayLayout.SIDE_BY_SIDE ->
                SideBySidePreviewLayout(state, params.config.host.sideSheetMaxWidth, hiddenFraction, preview, sheet)
        }
    }
}

/**
 * Rest and expanded heights as shares of the screen below the status bar and the top cutout ([screenHeightPx] minus
 * the top safe inset), so an expanded sheet never goes under them (general-changes RF-04). A tall sheet in landscape
 * ([isTall]) takes all of it but 12 dp, at rest and expanded (clock-round-14 RF-10).
 */
@Composable
private fun safeSheetBounds(screenHeightPx: Float, isTall: Boolean, config: AureoleEditOverlayConfig): SheetBounds {
    val density = LocalDensity.current
    val safeHeightPx = (screenHeightPx - WindowInsets.safeDrawing.getTop(density)).coerceAtLeast(0f)
    val (rest, expanded) = if (isTall) {
        val tall = landscapeSheetFraction(safeHeightPx, with(density) { AureoleDS.dimens.small.toPx() })
        tall to tall
    } else {
        config.restHeightFraction to config.expandedHeightFraction
    }
    return sheetBoundsFor(density, safeHeightPx, rest, expanded, config.contentEndMargin)
}

/**
 * Widest a sheet with no preview gets, in pixels: [hostMaxSheetWidth] when set, `settingsContentMaxWidth` in
 * landscape (like the settings sheets, general-changes RF-07) and null (no limit) in portrait.
 */
@Composable
@ReadOnlyComposable
private fun stackedMaxSheetWidthPx(hostMaxSheetWidth: Dp, isLandscape: Boolean): Int? {
    val density = LocalDensity.current
    return stackedMaxSheetWidth(
        hostMaxSheetWidth = hostMaxSheetWidth.takeIf { it != Dp.Unspecified }?.let { with(density) { it.roundToPx() } },
        landscapeMaxSheetWidth = with(density) { AureoleDS.dimens.settingsContentMaxWidth.roundToPx() },
        isLandscape = isLandscape
    )
}

/** Fades with the overlay as it opens, no further than [opening], and closes; nothing when animations are off. */
private fun Modifier.fadeWith(stateData: OverlaySheetStateData, opening: () -> Float): Modifier {
    if (!stateData.effectiveAnimated) return this
    return then(
        with(stateData.animScope) {
            Modifier.animateEnterExit(
                enter = fadeIn(tween(ANIMATION_DURATION_MS)),
                exit = fadeOut(tween(ANIMATION_DURATION_MS))
            )
        }
    ).graphicsLayer { alpha = opening().coerceIn(0f, 1f) }
}

/**
 * How much of the sheet is still below the screen while the overlay opens (1 → 0) or closes (0 → 1). Read in the
 * layout, so the slide only moves the sheet and the preview. It never gets ahead of [opening], which skips nothing.
 * Always 0 when animations are off; opening [isInPlace] it goes to 0 at once.
 */
@Composable
private fun rememberSheetHiddenFraction(
    stateData: OverlaySheetStateData,
    isInPlace: Boolean,
    opening: () -> Float
): () -> Float {
    if (!stateData.effectiveAnimated) return { 0f }
    val shown = stateData.animScope.transition.animateFloat(
        transitionSpec = {
            if (targetState == EnterExitState.Visible && isInPlace) {
                snap()
            } else if (targetState == EnterExitState.Visible) {
                OpeningSpec
            } else {
                tween(durationMillis = SHEET_EXIT_MS, easing = FastOutLinearInEasing)
            }
        },
        label = "sheetSlide"
    ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
    return remember(shown, opening) { { 1f - min(shown.value, opening()) } }
}

/**
 * The preview above the sheet, with no label under it (clock-round-10 RF-08, D-07 A): what it shows is a sample,
 * and the room the "Preview" text took is gone too.
 */
@Composable
private fun PreviewSlot(
    previewContent: (@Composable BoxScope.() -> Unit)?,
    alpha: () -> Float,
    layout: OverlayLayout,
    modifier: Modifier = Modifier
) {
    // The preview knows how the overlay is laid out: next to the sheet it grows to its column (clock-round-13 RF-12).
    CompositionLocalProvider(LocalOverlayLayout provides layout) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .testTag(OVERLAY_PREVIEW_TAG)
                .graphicsLayer { this.alpha = alpha() },
            contentAlignment = Alignment.BottomCenter
        ) {
            previewContent?.invoke(this)
        }
    }
}

/**
 * The reserve of the preview above the sheet (clock-round-15 RF-01): laid out like [PreviewSlot] so it measures the
 * same, and out of TalkBack, since it is never placed.
 */
private fun previewReserveSlot(reserveContent: @Composable BoxScope.() -> Unit): @Composable () -> Unit = {
    CompositionLocalProvider(LocalOverlayLayout provides OverlayLayout.STACKED) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics {},
            contentAlignment = Alignment.BottomCenter
        ) {
            reserveContent()
        }
    }
}

/**
 * Inside of the overlay sheet: gesture zone, header (title and logo on one line) and content at the top, bottom bar
 * at the bottom.
 * At rest the sheet hugs content and bottom bar; when it is taller than its content (expanded), the free space sits
 * between content and bottom bar.
 */
@Composable
internal fun OverlaySheetBody(
    title: String?,
    onSettingsClick: (() -> Unit)?,
    bottomBarContent: (@Composable ColumnScope.() -> Unit)?,
    sheetContent: (@Composable ColumnScope.() -> Unit)?,
    decorations: OverlaySheetDecorations = OverlaySheetDecorations()
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AureoleDS.dimens.xxSmall, vertical = AureoleDS.dimens.xxSmall),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Never filled: at rest the sheet is as tall as what it shows (no empty band above the buttons of a short
        // confirmation, RF-10); expanded, SpaceBetween still puts the free space above the bottom bar. The
        // weight only bounds tall content to the room left by the bottom bar.
        Column(modifier = Modifier.weight(1f, fill = false)) {
            decorations.gestureZone?.invoke()
            if (title != null) {
                val slots = decorations.headerSlots
                val accessory = slots.accessory
                val showAction = hasHeaderAction(
                    showHeaderAction = decorations.showHeaderAction,
                    hasClick = onSettingsClick != null,
                    hasCustomIcon = slots.headerIcon != null || accessory != null
                )
                OverlaySheetHeader(
                    title = OverlayHeaderTitle(title, slots.titleIcon, slots.subtitle),
                    action = when {
                        !showAction -> null
                        accessory != null -> accessory
                        else -> {
                            { OverlaySheetHeaderLogo(onClick = onSettingsClick, headerIcon = slots.headerIcon) }
                        }
                    },
                    isLeftHanded = decorations.isLeftHanded,
                    leadingAction = slots.leadingAction
                )
            }
            if (sheetContent != null) {
                val contentPadding = if (decorations.edgeToEdgeContent) 0.dp else AureoleDS.dimens.small
                Column(
                    modifier = Modifier
                        .padding(horizontal = contentPadding)
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                ) {
                    sheetContent()
                }
            }
        }

        if (bottomBarContent != null) {
            Column(
                modifier = Modifier.padding(
                    start = AureoleDS.dimens.small,
                    end = AureoleDS.dimens.small,
                    top = if (decorations.hasTabBottomBar) 0.dp else AureoleDS.dimens.small,
                    bottom = if (decorations.hasTabBottomBar) AureoleDS.dimens.xSmall else AureoleDS.dimens.medium
                )
            ) {
                bottomBarContent()
            }
        }
    }
}

@AureolePreview
@Composable
private fun AureoleEditOverlaySheetPreview() {
    AureoleLauncherTheme {
        OverlaySheetBody(
            title = "Preview Overlay Sheet",
            onSettingsClick = {},
            bottomBarContent = null,
            sheetContent = {
                Text(
                    text = "Sheet Body Content",
                    color = AureoleDS.colors.onSurfaceHigh
                )
            }
        )
    }
}

@AureolePreview
@Composable
private fun AureoleEditOverlaySheetWithBottomBarPreview() {
    AureoleLauncherTheme {
        OverlaySheetBody(
            title = "Overlay Sheet with Bottom Bar",
            onSettingsClick = {},
            bottomBarContent = {
                Text(
                    text = "Bottom Bar Content",
                    color = AureoleDS.colors.onSurfaceMedium
                )
            },
            sheetContent = {
                Text(
                    text = "Sheet Body Content",
                    color = AureoleDS.colors.onSurfaceHigh
                )
            }
        )
    }
}
