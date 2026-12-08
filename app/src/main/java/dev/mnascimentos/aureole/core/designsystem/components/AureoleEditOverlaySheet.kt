package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.core.designsystem.model.AnchoredSheetState
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.LocalOverlayLayout
import dev.mnascimentos.aureole.core.designsystem.model.OverlayHeaderTitle
import dev.mnascimentos.aureole.core.designsystem.model.OVERLAY_PREVIEW_TAG
import dev.mnascimentos.aureole.core.designsystem.model.OverlayLayout
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetDecorations
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetMotion
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetStateData
import dev.mnascimentos.aureole.core.designsystem.model.PreviewPinSpace
import dev.mnascimentos.aureole.core.designsystem.model.SheetBounds
import dev.mnascimentos.aureole.core.designsystem.model.StackedSheetMotion
import dev.mnascimentos.aureole.core.designsystem.model.expandGrowth
import dev.mnascimentos.aureole.core.designsystem.model.hasHeaderAction
import dev.mnascimentos.aureole.core.designsystem.model.isPreviewHidden
import dev.mnascimentos.aureole.core.designsystem.model.isTallSheet
import dev.mnascimentos.aureole.core.designsystem.model.landscapeSheetFraction
import dev.mnascimentos.aureole.core.designsystem.model.overlayLayoutFor
import dev.mnascimentos.aureole.core.designsystem.model.pinnedExpandedCeiling
import dev.mnascimentos.aureole.core.designsystem.model.pinnedPreviewTop
import dev.mnascimentos.aureole.core.designsystem.model.previewFitsExpanded
import dev.mnascimentos.aureole.core.designsystem.model.previewRoomAtRest
import dev.mnascimentos.aureole.core.designsystem.model.stackedMaxSheetWidth
import dev.mnascimentos.aureole.core.designsystem.model.stackedSheetSpan
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import dev.mnascimentos.aureole.core.designsystem.utils.previewAlphaOf
import dev.mnascimentos.aureole.core.designsystem.utils.scrimTapToDismiss
import kotlin.math.roundToInt

private const val ANIMATION_DURATION_MS = 300

/** The sheet slides out faster than it comes in. */
private const val SHEET_EXIT_MS = 250

/** Lets the entry spring settle to the pixel instead of stopping 1% short. */
private const val SHEET_SLIDE_THRESHOLD = 0.001f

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
                    .fadeWith(stateData)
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
        val hiddenFraction = rememberSheetHiddenFraction(stateData)
        // Above the sheet the preview only fades as it expands (D-04); next to it (clock-round-13 RF-11) or pinned
        // (clock-round-14 RF-01), never.
        val pins = params.config.pinsPreview && params.previewContent != null
        val alpha: () -> Float = { previewAlphaOf(overlayLayout, motion, stateData.isExpanded, bounds, pins) }
        val preview: @Composable () -> Unit = {
            PreviewSlot(params.previewContent, alpha, overlayLayout, Modifier.fadeWith(stateData))
        }
        val sheet: @Composable () -> Unit = { SheetSurface(stateData, params, bounds, motion) }
        when (overlayLayout) {
            OverlayLayout.STACKED -> AnchoredPreviewLayout(
                state = state,
                maxSheetWidth = stackedMaxSheetWidthPx(maxSheetWidth, isLandscape = maxWidth > maxHeight),
                motion = StackedSheetMotion(hiddenFraction, alpha, pins),
                preview = preview,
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

/** Fades with the overlay as it opens and closes; nothing when animations are off. */
private fun Modifier.fadeWith(stateData: OverlaySheetStateData): Modifier {
    if (!stateData.effectiveAnimated) return this
    return then(
        with(stateData.animScope) {
            Modifier.animateEnterExit(
                enter = fadeIn(tween(ANIMATION_DURATION_MS)),
                exit = fadeOut(tween(ANIMATION_DURATION_MS))
            )
        }
    )
}

/**
 * How much of the sheet is still below the screen while the overlay opens (1 → 0) or closes (0 → 1). Read in the
 * layout, so the slide only moves the sheet and the preview. Always 0 when animations are off.
 */
@Composable
private fun rememberSheetHiddenFraction(stateData: OverlaySheetStateData): () -> Float {
    if (!stateData.effectiveAnimated) return { 0f }
    val shown = stateData.animScope.transition.animateFloat(
        transitionSpec = {
            if (targetState == EnterExitState.Visible) {
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                    visibilityThreshold = SHEET_SLIDE_THRESHOLD
                )
            } else {
                tween(durationMillis = SHEET_EXIT_MS, easing = FastOutLinearInEasing)
            }
        },
        label = "sheetSlide"
    ) { state -> if (state == EnterExitState.Visible) 1f else 0f }
    return remember(shown) { { 1f - shown.value } }
}

/**
 * Places the sheet at the bottom and the preview right above the sheet's real top, measured in the same
 * layout pass. The preview follows the sheet while it is dragged, settles, expands or slides in and out with the
 * overlay (the hidden fraction of the sheet height below its place), so the room it takes shrinks
 * with the rising sheet. It keeps the size it gets above the sheet at rest: no scale, so it is never cut at the
 * sides (a scaled layer also threw off the clock's Haze glass, RF-G1). Fully faded (preview alpha 0) it is not
 * placed, so it takes no touch. The sheet is centered in the safe area, at most [maxSheetWidth] wide (null: the whole
 * safe area), and never taller than the screen below the status bar (general-changes RF-03, RF-04).
 *
 * A pinned preview ([StackedSheetMotion.pinsPreview], clock-round-14) rises with the sheet only up to the top of the
 * safe area and stays there, and sets how tall the sheet may get ([OverlaySheetMotion.previewCeilingPx]): the sheet
 * stops 16 dp below it and its content scrolls in the room left, so the preview is never covered.
 */
@Composable
private fun AnchoredPreviewLayout(
    state: AnchoredSheetState,
    maxSheetWidth: Int?,
    motion: StackedSheetMotion,
    preview: @Composable () -> Unit,
    sheet: @Composable () -> Unit
) {
    val (bounds, sheetMotion, isExpanded) = state
    val (hiddenFraction, currentPreviewAlpha, pinsPreview) = motion
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val safe = WindowInsets.safeDrawing
    val previewGapPx = with(density) { AureoleDS.dimens.medium.roundToPx() }
    val previewTopPaddingPx = with(density) { AureoleDS.dimens.large.roundToPx() }
    Layout(
        contents = listOf(preview, sheet),
        modifier = Modifier.fillMaxSize()
    ) { (previewMeasurables, sheetMeasurables), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val isBounded = constraints.hasBoundedHeight
        val topLimit = safe.getTop(density)
        // The preview is measured first, from the rest height the sheet had: a pinned preview sets how tall the sheet
        // may get, so the sheet never shows a frame above it (clock-round-14 RF-03). An unbounded parent (e.g. inside
        // a scroll) has no height to subtract from: keep it unbounded, since Infinity minus anything is not a height
        // Constraints can represent.
        val restBefore = sheetMotion.restOuterHeight.takeIf { it > 0 } ?: bounds.restMaxPx.roundToInt()
        val previewMaxHeight = if (isBounded) {
            previewRoomAtRest(constraints.maxHeight, restBefore, previewGapPx, previewTopPaddingPx)
        } else {
            Constraints.Infinity
        }
        val previewPlaceables = previewMeasurables.map { it.measure(loose.copy(maxHeight = previewMaxHeight)) }
        val previewHeight = previewPlaceables.maxOfOrNull { it.height } ?: 0
        val isPinned = pinsPreview && isBounded
        val ceiling = if (isPinned) {
            val space = PreviewPinSpace(topLimit, previewHeight, previewGapPx, safe.getBottom(density))
            pinnedExpandedCeiling(bounds.expandedPx, constraints.maxHeight, space)
        } else {
            null
        }
        if (sheetMotion.previewCeilingPx != ceiling) sheetMotion.previewCeilingPx = ceiling

        val span = stackedSheetSpan(
            width = constraints.maxWidth,
            insets = safe.getLeft(density, layoutDirection) to safe.getRight(density, layoutDirection),
            maxSheetWidth = maxSheetWidth
        )
        val sheetMaxHeight = if (isBounded) {
            (constraints.maxHeight - topLimit).coerceAtLeast(0)
        } else {
            Constraints.Infinity
        }
        val sheetPlaceables = sheetMeasurables.map {
            it.measure(loose.copy(maxWidth = span.width, maxHeight = sheetMaxHeight))
        }
        val sheetHeight = sheetPlaceables.maxOfOrNull { it.height } ?: 0
        if (sheetMotion.fixedHeight(isExpanded, bounds) == null && sheetMotion.restOuterHeight != sheetHeight) {
            sheetMotion.restOuterHeight = sheetHeight
        }
        val restSheetHeight = sheetMotion.restOuterHeight.takeIf { it > 0 } ?: bounds.restMaxPx.roundToInt()
        val layoutHeight = if (isBounded) {
            constraints.maxHeight
        } else {
            previewTopPaddingPx + previewHeight + previewGapPx + sheetHeight
        }
        // A sheet that grows little leaves room for the preview: it then stays in sight (clock-round-13 D-19).
        sheetMotion.previewFitsExpanded = isBounded && previewFitsExpanded(
            previewTopAtRest = layoutHeight - restSheetHeight - previewGapPx - previewHeight,
            growth = sheetMotion.expandGrowth(bounds),
            topLimit = topLimit
        )

        layout(constraints.maxWidth, layoutHeight) {
            val slide = (hiddenFraction() * sheetHeight).roundToInt()
            val sheetTop = layoutHeight - sheetHeight + sheetMotion.translation(bounds).roundToInt() + slide
            if (!isPreviewHidden(currentPreviewAlpha())) {
                previewPlaceables.forEach {
                    val top = if (isPinned) {
                        pinnedPreviewTop(sheetTop, previewGapPx, it.height, topLimit)
                    } else {
                        sheetTop - previewGapPx - it.height
                    }
                    it.placeRelative(0, top)
                }
            }
            // Centered in the safe area: absolute place, since the side insets are left and right, not start/end.
            sheetPlaceables.forEach { it.place(span.start + (span.width - it.width) / 2, sheetTop) }
        }
    }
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
