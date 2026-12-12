package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleOverlayBackdrop
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.ChevronLeft
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddSheetMotion
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddWidgetsActions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddWidgetsGridCallbacks
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMetrics
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMotionSpec
import dev.mnascimentos.aureole.feature.home.components.overlays.model.SheetRevealShape

/**
 * The "Add widgets" screen (RF-03, print 32): full screen over the home on the theme `background`, a fixed top bar
 * with the round back button and the centered title, and the grid of [CustomizeAddGrid] scrolling below it. It
 * grows out of the Customize sheet and shrinks back into it while [isVisible] changes (D-32); back (button or system)
 * calls [AddWidgetsActions.onBack]. Tapping a card opens its action sheet over the blurred screen, growing from the
 * card, which stays marked (RF-18); its button tells
 * [AddWidgetsActions.onTakeOff] where the preview is, in the window, then calls [AddWidgetsActions.onAdd]; closing it
 * adds nothing. [initialSelected] opens on a sheet (screenshot tests).
 */
@Composable
fun CustomizeAddWidgetsScreen(
    isVisible: Boolean,
    actions: AddWidgetsActions,
    modifier: Modifier = Modifier,
    initialSelected: CustomizeAddItem? = null
) {
    val isLeftHanded = LocalLeftHanded.current
    var selected by remember { mutableStateOf(initialSelected) }
    var origin by remember { mutableStateOf<Rect?>(null) }
    val reveal = remember { Animatable(if (isVisible) 1f else 0f) }
    val radiusPx = with(LocalDensity.current) { CustomizeMetrics.SHEET_RADIUS.toPx() }
    LaunchedEffect(isVisible) {
        reveal.animateTo(
            targetValue = if (isVisible) 1f else 0f,
            animationSpec = tween(CustomizeMotionSpec.REVEAL_MS, easing = CustomizeMotionSpec.EMPHASIZED)
        )
    }
    val haze = remember { HazeState() }
    BackHandler(enabled = isVisible && selected == null, onBack = actions.onBack)
    if (!isVisible && reveal.value == 0f) return
    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = (reveal.value / CustomizeMotionSpec.REVEAL_OPAQUE_AT).coerceAtMost(1f)
                shape = SheetRevealShape(reveal.value, radiusPx)
                clip = true
            }
    ) {
        AddWidgetsContent(
            haze = haze,
            isLeftHanded = isLeftHanded,
            selected = selected,
            onBack = actions.onBack,
            grid = AddWidgetsGridCallbacks(onItem = { selected = it }, onItemBounds = { origin = it })
        )
        AnimatedVisibility(visible = selected != null, enter = fadeIn(), exit = fadeOut()) {
            AureoleOverlayBackdrop(hazeState = haze, modifier = Modifier.fillMaxSize())
        }
        CustomizeAddSheet(
            item = selected,
            onAdd = actions.onAdd,
            onDismiss = { selected = null },
            motion = AddSheetMotion(origin = origin, onTakeOff = actions.onTakeOff)
        )
    }
}

@Composable
private fun AddWidgetsContent(
    haze: HazeState,
    isLeftHanded: Boolean,
    selected: CustomizeAddItem?,
    onBack: () -> Unit,
    grid: AddWidgetsGridCallbacks
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AureoleDS.colors.background)
            .hazeSource(haze)
            // Nothing reaches the home under the screen.
            .pointerInput(Unit) { detectTapGestures { } }
            .statusBarsPadding()
    ) {
        AddWidgetsTopBar(onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AureoleDS.dimens.medium)
                .navigationBarsPadding()
        ) {
            CustomizeAddGrid(
                onItem = grid.onItem,
                isLeftHanded = isLeftHanded,
                selected = selected,
                onItemBounds = grid.onItemBounds
            )
            Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
        }
    }
}

@Composable
private fun AddWidgetsTopBar(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AureoleDS.dimens.xSmall),
        contentAlignment = Alignment.Center
    ) {
        // The back button stays where the system puts an app's back, in both hands (RF-08): the bar is not mirrored.
        val backDescription = stringResource(R.string.overlay_sheet_page_back)
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = AureoleDS.dimens.medium)
                .size(AureoleDS.dimens.controlHeight)
                .clip(CircleShape)
                .background(AureoleDS.colors.surfaceVariant)
                .clickable(role = Role.Button, onClick = onBack)
                .semantics { contentDescription = backDescription },
            contentAlignment = Alignment.Center
        ) {
            AureoleDS.icons.ChevronLeft(
                modifier = Modifier.size(AureoleDS.dimens.iconLarge),
                tint = AureoleDS.colors.onSurfaceHigh
            )
        }
        AureoleText(
            text = stringResource(R.string.home_customize_add_widgets_title),
            color = AureoleDS.colors.onSurfaceHigh,
            modifier = Modifier
                .padding(horizontal = AureoleDS.dimens.minTouchTarget + AureoleDS.dimens.medium)
                .semantics { heading() },
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.titleLarge,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        )
    }
}

@AureolePreview
@Composable
private fun CustomizeAddWidgetsScreenPreview() {
    AureoleLauncherTheme {
        CustomizeAddWidgetsScreen(isVisible = true, actions = AddWidgetsActions(onBack = {}, onAdd = {}))
    }
}
