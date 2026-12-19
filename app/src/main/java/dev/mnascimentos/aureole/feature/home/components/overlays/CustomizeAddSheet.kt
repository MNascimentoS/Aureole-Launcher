package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleSheetHandle
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.Plus
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddSheetActions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddSheetLook
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddSheetPlace
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMetrics
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMotionSpec
import dev.mnascimentos.aureole.feature.home.components.overlays.model.HubSurface
import dev.mnascimentos.aureole.feature.home.components.overlays.model.previewEnterOffset
import dev.mnascimentos.aureole.feature.home.components.overlays.model.previewExitOffset

/**
 * The preview sheet of an item of the widget hub (hub-widgets RF-06 to RF-09, RF-18; print 09): the preview of the
 * component ([CustomizeAddPreview]) in a block of its own, `medium` above a card that goes from edge to edge, sits on
 * the bottom edge and is rounded only on top, with the handle, the name, the sentence and the outlined "+" button,
 * which runs [AddSheetActions.onAdd]. Dragging it down, tapping outside it or back call [AddSheetActions.onDismiss]
 * and add nothing. The blur behind is the screen's. Preview and card rise together from below the screen, on the
 * spring of the other action sheets. Closing slides them back down, from where a drag left them, and touches nothing
 * of the screen behind (RF-09). The button tells [AddSheetActions.onTakeOff] where the preview is, in
 * the window, before it adds.
 */
@Composable
fun CustomizeAddSheet(
    item: CustomizeAddItem?,
    actions: AddSheetActions,
    modifier: Modifier = Modifier,
    look: AddSheetLook = AddSheetLook()
) {
    val onDismiss = actions.onDismiss
    val progress = remember { Animatable(if (item != null) 1f else 0f) }
    val exit = remember { Animatable(0f) }
    val dragY = remember { mutableFloatStateOf(0f) }
    // The last item stays drawn while the sheet goes away.
    val shown = remember { mutableStateOf(item) }
    if (item != null) shown.value = item
    LaunchedEffect(item != null) {
        if (item != null) {
            exit.snapTo(0f)
            dragY.floatValue = 0f
            progress.animateTo(targetValue = 1f, animationSpec = CustomizeMotionSpec.PREVIEW_ENTER)
        } else if (shown.value != null) {
            val leave = tween<Float>(
                CustomizeMotionSpec.PREVIEW_EXIT_MS,
                easing = CustomizeMotionSpec.PREVIEW_EXIT_EASING
            )
            exit.animateTo(targetValue = 1f, animationSpec = leave)
            shown.value = null
            progress.snapTo(0f)
            exit.snapTo(0f)
            dragY.floatValue = 0f
        }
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
        val card = shown.value ?: return@Box
        AddSheetGroup(
            item = card,
            look = look,
            place = AddSheetPlace(dragY) { height ->
                previewEnterOffset(progress.value, height) + previewExitOffset(exit.value, dragY.floatValue, height)
            },
            actions = actions,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .statusBarsPadding()
        )
    }
}

/** The preview block and, `medium` below it, the card: one piece that rises, is dragged and leaves together. */
@Composable
private fun AddSheetGroup(
    item: CustomizeAddItem,
    look: AddSheetLook,
    place: AddSheetPlace,
    actions: AddSheetActions,
    modifier: Modifier = Modifier
) {
    val dragY = place.dragY
    val dismissPx = with(LocalDensity.current) { CustomizeMetrics.SHEET_DISMISS_DRAG.toPx() }
    var preview by remember { mutableStateOf<Rect?>(null) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { translationY = place.offsetY(size.height) + dragY.floatValue }
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta ->
                    dragY.floatValue = (dragY.floatValue + delta).coerceAtLeast(0f)
                },
                onDragStopped = { if (dragY.floatValue > dismissPx) actions.onDismiss() else dragY.floatValue = 0f }
            )
    ) {
        Box(
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(horizontal = AureoleDS.dimens.large)
        ) {
            CustomizeAddPreview(
                item = item,
                modifier = Modifier
                    .onGloballyPositioned { preview = it.boundsInWindow() }
                    .previewOutline(look),
                seed = look.previewSeed
            )
        }
        Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
        AddSheetCard(
            item = item,
            onAdd = {
                preview?.let(actions.onTakeOff)
                actions.onAdd(item)
            }
        )
    }
}

/**
 * The card: edge to edge, on the bottom edge with the navigation inset inside, rounded on top by the user's "Border".
 * Handle and margins are the action sheets' (RF-18, D-16 A): `xxSmall` around, the title centered in a 48 dp line,
 * the sentence `xxSmall` below, aligned to the start (customize-hub-changes RF-06, D-05 A), both and the "+" 16 dp
 * from the sides, the "+" `medium` below the sentence and 20 dp above the inset.
 */
@Composable
private fun AddSheetCard(item: CustomizeAddItem, onAdd: () -> Unit) {
    val name = stringResource(item.labelRes)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .addSheetSurface()
            // Taps on the card do not reach the scrim.
            .clickable(interactionSource = null, indication = null, onClick = {})
            .semantics { paneTitle = name }
            .navigationBarsPadding()
            .padding(AureoleDS.dimens.xxSmall)
    ) {
        AureoleSheetHandle()
        Column(
            modifier = Modifier.padding(
                start = AureoleDS.dimens.small,
                top = AureoleDS.dimens.xxSmall,
                end = AureoleDS.dimens.small,
                bottom = AureoleDS.dimens.medium
            )
        ) {
            AddSheetTexts(name = name, sentence = stringResource(item.sheetTextRes))
            Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
            AddToHomeButton(name = name, onClick = onAdd)
        }
    }
}

@Composable
private fun AddSheetTexts(name: String, sentence: String) = Column {
    Box(
        modifier = Modifier.fillMaxWidth().heightIn(min = AureoleDS.dimens.minTouchTarget),
        contentAlignment = Alignment.Center
    ) {
        AureoleText(
            text = name,
            color = AureoleDS.colors.onSurfaceHigh,
            modifier = Modifier.semantics { heading() },
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        )
    }
    AureoleText(
        text = sentence,
        color = AureoleDS.colors.onSurfaceMedium,
        modifier = Modifier.fillMaxWidth().padding(top = AureoleDS.dimens.xxSmall),
        format = AureoleTextFormatParams(style = AureoleDS.typography.bodyMedium, textAlign = TextAlign.Start)
    )
}

/**
 * The surface of the card: the solid `surface` with a light top edge and a shadow, as the other action sheets. It has
 * no glass and no blur of its own, whatever the user's "Cards and glass": only the screen behind is blurred.
 */
@Composable
@ReadOnlyComposable
private fun Modifier.addSheetSurface(): Modifier {
    val radius = AureoleDS.dimens.radiusLarge
    val shape = RoundedCornerShape(topStart = radius, topEnd = radius)
    val colors = AureoleDS.colors
    val edge = Brush.verticalGradient(
        0f to colors.onSurfaceMedium.copy(alpha = CustomizeMetrics.POPUP_EDGE_ALPHA),
        CustomizeMetrics.SHINE_END to Color.Transparent
    )
    return shadow(AureoleDS.dimens.floatingElevation, shape)
        .clip(shape)
        .background(colors.surface)
        .border(AureoleDS.dimens.borderMinimal, edge, shape)
}

/** With glass the preview gets only a light outline: no shadow, so it does not float (D-14 A). */
@Composable
@ReadOnlyComposable
private fun Modifier.previewOutline(look: AddSheetLook): Modifier =
    if (look.glass.surface == HubSurface.GLASS) {
        border(
            width = AureoleDS.dimens.borderMinimal,
            color = AureoleDS.colors.onSurfaceMedium.copy(alpha = CustomizeMetrics.PREVIEW_OUTLINE_ALPHA),
            shape = RoundedCornerShape(AureoleDS.dimens.radiusMedium)
        )
    } else {
        this
    }

/**
 * Full width, at least 48 dp, only an outline on the user's "Border" and the "+" glyph of the hub's cards, with no
 * circle (D-07 A; customize-hub-changes RF-07, D-06 A). TalkBack reads "Add [name] to home".
 */
@Composable
private fun AddToHomeButton(name: String, onClick: () -> Unit) {
    val description = stringResource(R.string.home_customize_add_button_description, name)
    val shape = RoundedCornerShape(AureoleDS.dimens.radiusLarge)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = AureoleDS.dimens.minTouchTarget)
            .clip(shape)
            .border(AureoleDS.dimens.borderMinimal, AureoleDS.colors.onSurfaceHigh, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            },
        contentAlignment = Alignment.Center
    ) {
        AureoleDS.icons.Plus(
            modifier = Modifier.size(AureoleDS.dimens.iconMedium),
            tint = AureoleDS.colors.onSurfaceMedium
        )
    }
}

@AureolePreview
@Composable
private fun CustomizeAddSheetPreview() {
    AureoleLauncherTheme {
        CustomizeAddSheet(item = CustomizeAddItem.CLOCK, actions = AddSheetActions(onAdd = {}, onDismiss = {}))
    }
}
