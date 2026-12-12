package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.Plus
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddSheetActions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddSheetMotion
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMetrics
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMotionSpec
import dev.mnascimentos.aureole.feature.home.components.overlays.model.SheetMorphFrame
import dev.mnascimentos.aureole.feature.home.components.overlays.model.sheetMorphAt
import kotlin.math.roundToInt

/**
 * The action sheet of an item of the "Add widgets" screen (RF-18, prints 22 to 24 and 30): it floats 12 dp off the
 * sides and above the navigation bar, rounded on all four corners, with the handle, the preview of the component
 * ([CustomizeAddPreview]), its name, its sentence and the "Add to home" button, which runs [onAdd]. Dragging it down,
 * tapping outside it or back call [onDismiss] and add nothing. The blur behind is the screen's. It grows from the
 * tapped card at [AddSheetMotion.origin] (in the root) and shrinks back into it; with no card, it slides from below
 * (D-32). The button tells [AddSheetMotion.onTakeOff] where the preview is, in the window, before [onAdd].
 */
@Composable
fun CustomizeAddSheet(
    item: CustomizeAddItem?,
    onAdd: (CustomizeAddItem) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    motion: AddSheetMotion = AddSheetMotion()
) {
    val progress = remember { Animatable(if (item != null) 1f else 0f) }
    LaunchedEffect(item != null) {
        progress.animateTo(
            targetValue = if (item != null) 1f else 0f,
            animationSpec = tween(CustomizeMotionSpec.MORPH_MS, easing = CustomizeMotionSpec.EMPHASIZED)
        )
    }
    BackHandler(enabled = item != null, onBack = onDismiss)
    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(visible = item != null, enter = fadeIn(), exit = fadeOut()) {
            // Tapping outside the sheet closes it.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(interactionSource = null, indication = null, onClick = onDismiss)
            )
        }
        // The last item stays drawn while the sheet goes away.
        val shown = remember { mutableStateOf(item) }
        if (item != null) shown.value = item
        val card = shown.value
        if (card != null && (item != null || progress.value > 0f)) {
            var rest by remember { mutableStateOf<Rect?>(null) }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(
                        start = AureoleDS.dimens.small,
                        end = AureoleDS.dimens.small,
                        bottom = AureoleDS.dimens.small
                    )
                    .onGloballyPositioned { rest = it.boundsInRoot() }
            ) {
                CustomizeAddSheetCard(
                    item = card,
                    morph = { height -> sheetMorphAt(progress.value, motion.origin, rest, height) },
                    actions = AddSheetActions(onAdd = onAdd, onDismiss = onDismiss, onTakeOff = motion.onTakeOff)
                )
            }
        }
    }
}

@Composable
private fun CustomizeAddSheetCard(item: CustomizeAddItem, morph: (Float) -> SheetMorphFrame, actions: AddSheetActions) {
    val name = stringResource(item.labelRes)
    val shape = RoundedCornerShape(CustomizeMetrics.SHEET_RADIUS)
    val dismissPx = with(LocalDensity.current) { CustomizeMetrics.SHEET_DISMISS_DRAG.toPx() }
    var dragY by remember(item) { mutableFloatStateOf(0f) }
    var preview by remember { mutableStateOf<Rect?>(null) }
    Column(
        modifier = Modifier
            .offset { IntOffset(0, dragY.roundToInt()) }
            .graphicsLayer {
                val frame = morph(size.height)
                transformOrigin = TransformOrigin(0f, 0f)
                scaleX = frame.scaleX
                scaleY = frame.scaleY
                translationX = frame.translationX
                translationY = frame.translationY
                alpha = frame.alpha
            }
            .shadow(AureoleDS.dimens.floatingElevation, shape)
            .clip(shape)
            .background(AureoleDS.colors.surface)
            .clickable(interactionSource = null, indication = null, onClick = {})
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta -> dragY = (dragY + delta).coerceAtLeast(0f) },
                onDragStopped = { if (dragY > dismissPx) actions.onDismiss() else dragY = 0f }
            )
            .semantics { paneTitle = name }
            .padding(start = AureoleDS.dimens.large, end = AureoleDS.dimens.large, bottom = AureoleDS.dimens.large)
            // The content comes in after the surface, so it is never seen stretched.
            .graphicsLayer { alpha = morph(size.height).contentAlpha }
    ) {
        SheetHandle()
        CustomizeAddPreview(item = item, modifier = Modifier.onGloballyPositioned { preview = it.boundsInWindow() })
        Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
        AureoleText(
            text = name,
            color = AureoleDS.colors.onSurfaceHigh,
            format = AureoleTextFormatParams(style = AureoleDS.typography.titleLarge)
        )
        AureoleText(
            text = stringResource(item.sheetTextRes),
            color = AureoleDS.colors.onSurfaceMedium,
            modifier = Modifier.padding(top = AureoleDS.dimens.xxSmall),
            format = AureoleTextFormatParams(style = AureoleDS.typography.bodyMedium)
        )
        Spacer(modifier = Modifier.height(AureoleDS.dimens.large))
        AddToHomeButton(
            name = name,
            onClick = {
                preview?.let(actions.onTakeOff)
                actions.onAdd(item)
            }
        )
    }
}

@Composable
private fun SheetHandle() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(AureoleDS.dimens.large),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(AureoleDS.dimens.xxLarge)
                .height(AureoleDS.dimens.sheetHandleBarHeight)
                .clip(RoundedCornerShape(AureoleDS.dimens.radiusFull))
                .background(AureoleDS.colors.onSurfaceLow)
        )
    }
}

/** Full width, 56 dp, a pill in the primary color (D-24) with "+" and "Add to home". */
@Composable
private fun AddToHomeButton(name: String, onClick: () -> Unit) {
    val description = stringResource(R.string.home_customize_add_button_description, name)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = AureoleDS.dimens.menuRowHeight)
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusFull))
            .background(AureoleDS.colors.onSurfaceHigh)
            .clickable(onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
            },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AureoleDS.icons.Plus(
            modifier = Modifier.size(AureoleDS.dimens.iconMedium),
            tint = AureoleDS.colors.background
        )
        Spacer(modifier = Modifier.width(AureoleDS.dimens.xSmall))
        AureoleText(
            text = stringResource(R.string.home_customize_add_button),
            color = AureoleDS.colors.background,
            format = AureoleTextFormatParams(style = AureoleDS.typography.titleMedium, maxLines = 1)
        )
    }
}

@AureolePreview
@Composable
private fun CustomizeAddSheetPreview() {
    AureoleLauncherTheme {
        CustomizeAddSheet(item = CustomizeAddItem.CLOCK, onAdd = {}, onDismiss = {})
    }
}
