package dev.mnascimentos.aureole.feature.home.components.common

import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.feature.home.model.HomeHoldController
import dev.mnascimentos.aureole.feature.home.model.HomeHoldHandle
import dev.mnascimentos.aureole.feature.home.model.HomeHoldMetrics
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import dev.mnascimentos.aureole.feature.home.model.HomeHoldStage
import dev.mnascimentos.aureole.feature.home.model.LocalHomeHold
import dev.mnascimentos.aureole.feature.home.model.emptyHoldStage
import dev.mnascimentos.aureole.feature.home.model.homeHoldStage
import dev.mnascimentos.aureole.feature.home.model.tutorialHoldStage

/**
 * The home's hold controller (RF-15, RF-16): one ring for the whole home, [onCustomize] when it closes, the
 * tutorial's "Touch and hold" while [isTutorial], and the vibration of the mark.
 */
@Composable
fun rememberHomeHoldController(onCustomize: () -> Unit, isTutorial: Boolean): HomeHoldController {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val currentOnCustomize by rememberUpdatedState(onCustomize)
    val tutorial = rememberUpdatedState(isTutorial)
    return remember(haptic, context) {
        val scale = Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        HomeHoldController(
            ring = HomeHoldRing(),
            onCustomize = { currentOnCustomize() },
            isTutorial = tutorial,
            isRingFull = scale == 0f,
            onMarked = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
        )
    }
}

/**
 * One component's hold (RF-15): [onClick] on a tap, [onMenu] when let go after the mark, the Customize when the ring
 * closes. Outside the home (no [LocalHomeHold]) it keeps a controller of its own, with no Customize.
 */
@Composable
fun rememberHomeHold(onMenu: () -> Unit, onClick: (() -> Unit)? = null): HomeHoldHandle {
    val controller = LocalHomeHold.current ?: rememberHomeHoldController(onCustomize = {}, isTutorial = false)
    val currentOnMenu = rememberUpdatedState(onMenu)
    val currentOnClick = rememberUpdatedState(onClick)
    val indication = LocalIndication.current
    return remember(controller, indication) {
        HomeHoldHandle(controller, currentOnClick, currentOnMenu, MutableInteractionSource(), indication)
    }
}

/**
 * The hold of a component (RF-15, D-09 D): marked and vibrating at the system long press, its menu when let go, and
 * the ring under the finger 250 ms later, which opens the Customize when it closes. Moving past the touch slop
 * cancels. TalkBack gets the tap, the menu ([menuLabel]) and "Customize home" ([customizeLabel]). Widgets listen on
 * the [PointerEventPass.Initial] pass, since their view takes the touches. [showsPress] draws the press ripple.
 */
fun Modifier.homeHold(
    handle: HomeHoldHandle,
    customizeLabel: String,
    menuLabel: String? = null,
    pass: PointerEventPass = PointerEventPass.Main,
    showsPress: Boolean = true
): Modifier = this
    .onGloballyPositioned { handle.coordinates = it }
    .graphicsLayer {
        val scale = if (handle.isMarked) HomeHoldMetrics.MARKED_SCALE else 1f
        scaleX = scale
        scaleY = scale
    }
    .then(if (showsPress) Modifier.indication(handle.interactionSource, handle.indication) else Modifier)
    .semantics {
        handle.onClick.value?.let { click ->
            role = Role.Button
            onClick { click(); true }
        }
        onLongClick(label = menuLabel) { handle.onMenu.value(); true }
        customActions = listOf(CustomAccessibilityAction(customizeLabel) { handle.controller.onCustomize(); true })
    }
    .pointerInput(handle, pass) { detectComponentHold(handle, pass) }

/**
 * The hold of an empty spot of the home (RF-15, D-11 B): nothing until 650 ms, then the ring, which opens the
 * Customize when it closes; letting go before does nothing. During the tutorial it opens at the system time.
 */
fun Modifier.homeEmptyHold(controller: HomeHoldController): Modifier {
    var coordinates: LayoutCoordinates? = null
    return this
        .onGloballyPositioned { coordinates = it }
        .pointerInput(controller) {
            val longPressMs = viewConfiguration.longPressTimeoutMillis
            awaitHold(
                controller = controller,
                pass = PointerEventPass.Main,
                stageOf = { elapsed ->
                    if (controller.isTutorial.value) tutorialHoldStage(elapsed, longPressMs) else emptyHoldStage(elapsed)
                },
                onStage = { stage, at -> controller.showStage(stage, coordinates.toWindow(at)) },
                onRelease = {},
                onEnd = { controller.ring.hide() }
            )
        }
}

/** Draws the ring of [ring] under the finger: 28 dp, 4 dp stroke, `onSurfaceHigh` (RF-15). */
@Composable
fun HomeHoldRingLayer(ring: HomeHoldRing, modifier: Modifier = Modifier) {
    val color = AureoleDS.colors.onSurfaceHigh
    var origin by remember { mutableStateOf(Offset.Zero) }
    Canvas(modifier = modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInWindow() }) {
        val center = ring.center ?: return@Canvas
        drawHoldRing(
            center = center - origin,
            progress = ring.progress,
            color = color,
            radiusPx = HomeHoldMetrics.RING_RADIUS.toPx(),
            strokePx = HomeHoldMetrics.RING_STROKE.toPx()
        )
    }
}

private suspend fun PointerInputScope.detectComponentHold(handle: HomeHoldHandle, pass: PointerEventPass) {
    val controller = handle.controller
    val longPressMs = viewConfiguration.longPressTimeoutMillis
    var press: PressInteraction.Press? = null
    awaitHold(
        controller = controller,
        pass = pass,
        stageOf = { elapsed ->
            if (controller.isTutorial.value) tutorialHoldStage(elapsed, longPressMs) else homeHoldStage(elapsed, longPressMs)
        },
        onDown = { at ->
            press = PressInteraction.Press(at).also { handle.interactionSource.tryEmit(it) }
        },
        onStage = { stage, at ->
            if (stage == HomeHoldStage.Marked) {
                handle.isMarked = true
                controller.onMarked()
            }
            if (stage == HomeHoldStage.Customize) handle.isMarked = false
            controller.showStage(stage, handle.coordinates.toWindow(at))
        },
        onRelease = { stage ->
            when (stage) {
                HomeHoldStage.Idle -> handle.onClick.value?.invoke()
                HomeHoldStage.Marked, is HomeHoldStage.Ring -> handle.onMenu.value()
                HomeHoldStage.Customize -> Unit
            }
        },
        onEnd = {
            press?.let { handle.interactionSource.tryEmit(PressInteraction.Release(it)) }
            press = null
            handle.isMarked = false
            controller.ring.hide()
        }
    )
}

/** The ring follows the stage; the Customize opens once, when it closes. */
private fun HomeHoldController.showStage(stage: HomeHoldStage, at: Offset) {
    when (stage) {
        is HomeHoldStage.Ring -> ring.show(at, if (isRingFull) 1f else stage.progress)
        HomeHoldStage.Customize -> {
            ring.hide()
            onCustomize()
        }
        else -> Unit
    }
}

private fun LayoutCoordinates?.toWindow(local: Offset): Offset =
    this?.takeIf { it.isAttached }?.localToWindow(local) ?: local
