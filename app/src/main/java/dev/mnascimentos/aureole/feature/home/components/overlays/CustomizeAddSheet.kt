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
import androidx.compose.runtime.MutableFloatState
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleSheetHandle
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.icons.AddNew
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.glassBlurRadius
import dev.mnascimentos.aureole.core.designsystem.utils.glassSurface
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddSheetActions
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddSheetLook
import dev.mnascimentos.aureole.feature.home.components.overlays.model.AddSheetMotion
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMetrics
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeMotionSpec
import dev.mnascimentos.aureole.feature.home.components.overlays.model.HubSurface
import dev.mnascimentos.aureole.feature.home.components.overlays.model.SheetMorphFrame
import dev.mnascimentos.aureole.feature.home.components.overlays.model.hubGlassAlpha
import dev.mnascimentos.aureole.feature.home.components.overlays.model.previewExitOffset
import dev.mnascimentos.aureole.feature.home.components.overlays.model.sheetMorphAt

/**
 * The preview sheet of an item of the widget hub (hub-widgets RF-06 to RF-09, RF-18; print 09): the preview of the
 * component ([CustomizeAddPreview]) in a block of its own, `medium` above a card that goes from edge to edge, sits on
 * the bottom edge and is rounded only on top, with the handle, the name, the sentence and the outlined "+" button,
 * which runs [onAdd]. Dragging it down, tapping outside it or back call [onDismiss] and add nothing. The blur behind
 * is the screen's. Preview and card grow together from the tapped card at [AddSheetMotion.origin] (in the root); with
 * no card, they slide from below. Closing only slides them down, from where a drag left them, and touches nothing of
 * the screen behind (RF-09). The button tells [AddSheetMotion.onTakeOff] where the preview is, in the window, before
 * [onAdd].
 */
@Composable
fun CustomizeAddSheet(
    item: CustomizeAddItem?,
    onAdd: (CustomizeAddItem) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    motion: AddSheetMotion = AddSheetMotion(),
    look: AddSheetLook = AddSheetLook()
) {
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
            progress.animateTo(1f, tween(CustomizeMotionSpec.MORPH_MS, easing = CustomizeMotionSpec.EMPHASIZED))
        } else if (shown.value != null) {
            val leave = tween<Float>(CustomizeMotionSpec.PREVIEW_EXIT_MS, easing = CustomizeMotionSpec.PREVIEW_EXIT_EASING)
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
        var rest by remember { mutableStateOf<Rect?>(null) }
        AddSheetGroup(
            item = card,
            look = look,
            dragY = dragY,
            frame = { height ->
                val morph = sheetMorphAt(progress.value, motion.origin, rest, height)
                morph.copy(translationY = morph.translationY + previewExitOffset(exit.value, dragY.floatValue, height))
            },
            actions = AddSheetActions(onAdd = onAdd, onDismiss = onDismiss, onTakeOff = motion.onTakeOff),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .statusBarsPadding()
                .onGloballyPositioned { rest = it.boundsInRoot() }
        )
    }
}

/** The preview block and, `medium` below it, the card: one piece that grows, is dragged and leaves together. */
@Composable
private fun AddSheetGroup(
    item: CustomizeAddItem,
    look: AddSheetLook,
    dragY: MutableFloatState,
    frame: (Float) -> SheetMorphFrame,
    actions: AddSheetActions,
    modifier: Modifier = Modifier
) {
    val dismissPx = with(LocalDensity.current) { CustomizeMetrics.SHEET_DISMISS_DRAG.toPx() }
    var preview by remember { mutableStateOf<Rect?>(null) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val current = frame(size.height)
                transformOrigin = TransformOrigin(0f, 0f)
                scaleX = current.scaleX
                scaleY = current.scaleY
                translationX = current.translationX
                translationY = current.translationY + dragY.floatValue
                alpha = current.alpha
            }
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta ->
                    dragY.floatValue = (dragY.floatValue + delta).coerceAtLeast(0f)
                },
                onDragStopped = { if (dragY.floatValue > dismissPx) actions.onDismiss() else dragY.floatValue = 0f }
            )
    ) {
        // The content comes in after the surface, so it is never seen stretched.
        val content = Modifier.graphicsLayer { alpha = frame(size.height).contentAlpha }
        Box(
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(horizontal = AureoleDS.dimens.large)
                .then(content)
        ) {
            CustomizeAddPreview(
                item = item,
                modifier = Modifier
                    .onGloballyPositioned { preview = it.boundsInWindow() }
                    .then(previewOutline(look))
            )
        }
        Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
        AddSheetCard(
            item = item,
            look = look,
            content = content,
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
 * the sentence `xxSmall` below, both and the "+" 16 dp from the sides, the "+" `medium` below the sentence and 20 dp
 * above the inset.
 */
@Composable
private fun AddSheetCard(item: CustomizeAddItem, look: AddSheetLook, content: Modifier, onAdd: () -> Unit) {
    val name = stringResource(item.labelRes)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .addSheetSurface(look)
            // Taps on the card do not reach the scrim.
            .clickable(interactionSource = null, indication = null, onClick = {})
            .semantics { paneTitle = name }
            .navigationBarsPadding()
            .padding(AureoleDS.dimens.xxSmall)
            .then(content)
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
private fun AddSheetTexts(name: String, sentence: String) {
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
        format = AureoleTextFormatParams(style = AureoleDS.typography.bodyMedium, textAlign = TextAlign.Center)
    )
}

/**
 * The surface of the card (RF-17, D-14 A): real glass over the blurred hub, at the user's opacity and blur, with a
 * shadow; with the user's glass off, or nothing to blur, the solid `surface` with a light top edge and the shadow.
 */
@Composable
@ReadOnlyComposable
private fun Modifier.addSheetSurface(look: AddSheetLook): Modifier {
    val radius = AureoleDS.dimens.radiusLarge
    val shape = RoundedCornerShape(topStart = radius, topEnd = radius)
    val colors = AureoleDS.colors
    val haze = look.haze
    val lifted = shadow(AureoleDS.dimens.floatingElevation, shape)
    return if (look.glass.surface == HubSurface.GLASS && haze != null) {
        val tint = colors.surface.copy(alpha = hubGlassAlpha(CustomizeMetrics.POPUP_GLASS_ALPHA, look.glass.opacity))
        lifted.glassSurface(haze, glassBlurRadius(AureoleDS.dimens.large), tint, shape).clip(shape)
    } else {
        val edge = Brush.verticalGradient(
            0f to colors.onSurfaceMedium.copy(alpha = CustomizeMetrics.POPUP_EDGE_ALPHA),
            CustomizeMetrics.SHINE_END to Color.Transparent
        )
        lifted.clip(shape).background(colors.surface).border(AureoleDS.dimens.borderMinimal, edge, shape)
    }
}

/** With glass the preview gets only a light outline: no shadow, so it does not float (D-14 A). */
@Composable
@ReadOnlyComposable
private fun previewOutline(look: AddSheetLook): Modifier =
    if (look.glass.surface == HubSurface.GLASS) {
        Modifier.border(
            width = AureoleDS.dimens.borderMinimal,
            color = AureoleDS.colors.onSurfaceMedium.copy(alpha = CustomizeMetrics.PREVIEW_OUTLINE_ALPHA),
            shape = RoundedCornerShape(AureoleDS.dimens.radiusMedium)
        )
    } else {
        Modifier
    }

/**
 * Full width, at least 48 dp, only an outline on the user's "Border" and a "+" (D-07 A), as the "Play" of the secret
 * game's popup. TalkBack reads "Add [name] to home".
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
        AureoleDS.icons.AddNew(
            modifier = Modifier.size(AureoleDS.dimens.iconXLargeMedium),
            tint = AureoleDS.colors.onSurfaceMedium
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
