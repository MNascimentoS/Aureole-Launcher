package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.sheets.model.SheetRevealSpec
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.components.overlayBackdropScrim
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.model.TITLE_BAND_TRANSITION_MS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.areAnimationsEnabled
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddSheetActions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddSheetLook
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddWidgetsActions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddWidgetsGridCallbacks
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddWidgetsOptions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMetrics
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMotionSpec
import dev.mnascimentos.aureole.feature.home.components.overlays.model.hubRiseSpring
import dev.mnascimentos.aureole.feature.home.components.overlays.model.hubTitleBarAt
import dev.mnascimentos.aureole.feature.home.components.overlays.model.initialHubProgress
import dev.mnascimentos.aureole.util.headerOffsetHeight

/**
 * The widget hub: full screen over the home on the theme `background`. It springs up from
 * the bottom edge every time it opens and slides back down as [isVisible] changes; the system back calls
 * [AddWidgetsActions.onBack]. Its content starts at the "Header offset" below the status bar; that space scrolls away
 * with the grid of [CustomizeAddGrid], then the title pins to the top of the screen on a `surface` band. Behind both
 * sits [CustomizeHubBackdrop], glow and stars. Only the "+"
 * of a card adds its item at once: [AddWidgetsActions.onTakeOff] gets where its icon is, in the window, then
 * [AddWidgetsActions.onAdd] runs. Tapping the card anywhere else opens the preview sheet over the darkened screen,
 * rising from below while the card stays marked; its button adds the same way, from
 * the preview; closing it adds nothing.
 */
@Composable
fun CustomizeAddWidgetsScreen(
    isVisible: Boolean,
    actions: AddWidgetsActions,
    modifier: Modifier = Modifier,
    options: AddWidgetsOptions = AddWidgetsOptions()
) {
    val isLeftHanded = LocalLeftHanded.current
    var selected by remember { mutableStateOf(options.initialSelected) }
    BackHandler(enabled = isVisible && selected == null, onBack = actions.onBack)
    HubRise(isVisible = isVisible, frozenProgress = options.frozenProgress, modifier = modifier) {
        AddWidgetsContent(
            isLeftHanded = isLeftHanded,
            selected = selected,
            grid = AddWidgetsGridCallbacks(
                onAdd = { item, icon ->
                    icon?.takeIf { item.takesOff }?.let(actions.onTakeOff)
                    actions.onAdd(item)
                },
                onDetails = { item -> selected = item }
            ),
            options = options
        )
        // Only a scrim, no blur: the hub stays sharp under it. It leaves in the time the sheet takes to slide out.
        AnimatedVisibility(
            visible = selected != null,
            enter = fadeIn(),
            exit = fadeOut(tween(CustomizeMotionSpec.PREVIEW_EXIT_MS, easing = CustomizeMotionSpec.PREVIEW_EXIT_EASING))
        ) {
            Box(modifier = Modifier.fillMaxSize().background(overlayBackdropScrim(hasBlur = true)))
        }
        CustomizeAddSheet(
            item = selected,
            actions = AddSheetActions(
                onAdd = actions.onAdd,
                onDismiss = { selected = null },
                // Only the item that opens no editor of its own flies to the home.
                onTakeOff = { bounds -> if (selected?.takesOff == true) actions.onTakeOff(bounds) }
            ),
            look = AddSheetLook(glass = options.glass, previewSeed = options.previewSeed)
        )
    }
}

/**
 * The hub coming up from below the screen, and back down. It always starts below the screen, so it comes in even
 * when it is born visible: on a spring that goes a little past its place and settles, with the background reaching
 * below it meanwhile so the home never shows under it. It leaves on a plain slide. With the animations off it shows
 * and leaves at once. With [frozenProgress] it stays at that share of the way.
 */
@Composable
private fun HubRise(
    isVisible: Boolean,
    frozenProgress: Float?,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isAnimated = areAnimationsEnabled()
    val progress = remember { Animatable(frozenProgress ?: initialHubProgress(isVisible, isAnimated)) }
    var heightPx by remember { mutableIntStateOf(0) }
    val overshootPx = with(LocalDensity.current) { CustomizeMetrics.HUB_RISE_OVERSHOOT.toPx() }
    LaunchedEffect(isVisible, isAnimated) {
        val target = if (isVisible) 1f else 0f
        when {
            frozenProgress != null || progress.value == target -> Unit
            !isAnimated -> progress.snapTo(target)
            else -> {
                // The first frame lays the screen out below the edge; the way up starts on the next one.
                withFrameNanos { }
                progress.animateTo(target, hubRiseSpec(isVisible, heightPx.toFloat(), overshootPx))
            }
        }
    }
    if (!isVisible && progress.value == 0f) return
    val background = AureoleDS.colors.background
    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { heightPx = it.height }
            .graphicsLayer { translationY = (1f - progress.value) * size.height }
            // Past its place the hub leaves a strip at the bottom edge: the background goes on below it.
            .drawBehind { drawRect(background, Offset(0f, size.height), Size(size.width, overshootPx * 2)) },
        content = content
    )
}

/** Up: the spring that goes [overshootPx] past the place on a screen [heightPx] tall. Down: the slide of the sheets. */
private fun hubRiseSpec(isOpening: Boolean, heightPx: Float, overshootPx: Float): AnimationSpec<Float> {
    if (!isOpening) return tween(SheetRevealSpec.DURATION_MS, easing = SheetRevealSpec.EASING)
    val rise = hubRiseSpring(heightPx, overshootPx)
    return spring(rise.dampingRatio, rise.stiffness, CustomizeMotionSpec.HUB_RISE_THRESHOLD)
}

@Composable
private fun AddWidgetsContent(
    isLeftHanded: Boolean,
    selected: CustomizeAddItem?,
    grid: AddWidgetsGridCallbacks,
    options: AddWidgetsOptions
) {
    val density = LocalDensity.current
    val scroll = rememberScrollState(initial = with(density) { options.initialScroll.roundToPx() })
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AureoleDS.colors.background)
            // Nothing reaches the home under the screen, the space above the title included.
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val offset = headerOffsetHeight(maxHeight - statusBar, options.headerOffsetPercent, AureoleDS.dimens.medium)
        val defaultBar = AureoleDS.dimens.controlHeight + AureoleDS.dimens.xSmall * 2
        var barHeightPx by remember { mutableIntStateOf(with(density) { defaultBar.roundToPx() }) }
        // Behind the grid and still while it scrolls: the glow stays where the title rests.
        CustomizeHubBackdrop(
            glowCenterY = statusBar + offset + with(density) { barHeightPx.toDp() } / 2,
            modifier = Modifier.matchParentSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = AureoleDS.dimens.medium)
                .navigationBarsPadding()
        ) {
            // The header offset scrolls away with the grid; the title bar is drawn over its own space.
            Spacer(modifier = Modifier.height(statusBar + offset + with(density) { barHeightPx.toDp() }))
            CustomizeAddGrid(
                callbacks = grid,
                isLeftHanded = isLeftHanded,
                selected = selected
            )
            Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
        }
        HubTitleBar(
            scroll = scroll,
            offsetPx = with(density) { offset.roundToPx() },
            statusBar = statusBar,
            onBarHeight = { barHeightPx = it }
        )
    }
}

/**
 * The title of the hub: it rides the grid until the header offset is gone, then pins to the top of the screen, behind
 * the status bar. Pinned over scrolled content it shows a `surface` band with the bottom corners on the user's
 * "Border", in the short transition of the sheets' title band.
 */
@Composable
private fun HubTitleBar(scroll: ScrollState, offsetPx: Int, statusBar: Dp, onBarHeight: (Int) -> Unit) {
    val hasBand by remember(offsetPx) { derivedStateOf { hubTitleBarAt(scroll.value, offsetPx).hasBand } }
    val surface = AureoleDS.colors.surface
    val band by animateColorAsState(
        targetValue = if (hasBand) surface else surface.copy(alpha = 0f),
        animationSpec = tween(TITLE_BAND_TRANSITION_MS),
        label = "hubTitleBand"
    )
    val radius = AureoleDS.dimens.radiusLarge
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                isTraversalGroup = true
                traversalIndex = -1f
            }
            .graphicsLayer { translationY = hubTitleBarAt(scroll.value, offsetPx).translationY }
            .background(band, RoundedCornerShape(bottomStart = radius, bottomEnd = radius))
    ) {
        Spacer(modifier = Modifier.height(statusBar))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { onBarHeight(it.height) }
                .padding(horizontal = AureoleDS.dimens.medium, vertical = AureoleDS.dimens.xSmall)
                .heightIn(min = AureoleDS.dimens.controlHeight)
                .hubEnter(CustomizeMotionSpec.HUB_TITLE_DELAY_MS),
            contentAlignment = Alignment.Center
        ) {
            AureoleText(
                text = stringResource(R.string.home_customize_add_widgets_title),
                color = AureoleDS.colors.onSurfaceHigh,
                modifier = Modifier.semantics { heading() },
                format = AureoleTextFormatParams(
                    style = AureoleDS.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            )
        }
    }
}

@AureolePreview
@Composable
private fun CustomizeAddWidgetsScreenPreview() {
    AureoleLauncherTheme {
        CustomizeAddWidgetsScreen(isVisible = true, actions = AddWidgetsActions(onBack = {}, onAdd = {}))
    }
}
