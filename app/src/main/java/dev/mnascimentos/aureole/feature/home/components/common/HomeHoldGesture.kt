package dev.mnascimentos.aureole.feature.home.components.common

import android.provider.Settings
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.appitem.model.AppItemRowActions
import dev.mnascimentos.aureole.core.designsystem.components.AureoleOverlayBackdrop
import dev.mnascimentos.aureole.core.designsystem.utils.LocalHazeState
import dev.mnascimentos.aureole.feature.home.model.HomeFloodMetrics
import dev.mnascimentos.aureole.feature.home.model.HomeHoldCallbacks
import dev.mnascimentos.aureole.feature.home.model.HomeHoldController
import dev.mnascimentos.aureole.feature.home.model.HomeHoldEnd
import dev.mnascimentos.aureole.feature.home.model.HomeHoldHandle
import dev.mnascimentos.aureole.feature.home.model.HomeHoldMetrics
import dev.mnascimentos.aureole.feature.home.model.HomeHoldPaths
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import dev.mnascimentos.aureole.feature.home.model.HomeHoldStage
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.demoHoldStage
import dev.mnascimentos.aureole.feature.home.model.emptyHoldStage
import dev.mnascimentos.aureole.feature.home.model.homeHoldStage
import dev.mnascimentos.aureole.feature.home.model.tutorialHoldStage
import kotlinx.coroutines.delay

/**
 * The home's hold controller (RF-15, RF-16): one ring for the whole home, [onCustomize] when it closes, the
 * tutorial's "Touch and hold" while [isTutorial], the mark alone while [isDemo] (D-33), and the vibration of the
 * mark.
 */
@Composable
fun rememberHomeHoldController(
    onCustomize: () -> Unit,
    isTutorial: Boolean,
    isDemo: Boolean = false
): HomeHoldController {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val currentOnCustomize by rememberUpdatedState(onCustomize)
    val tutorial = rememberUpdatedState(isTutorial)
    val demo = rememberUpdatedState(isDemo)
    return remember(haptic, context) {
        val scale = Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        HomeHoldController(
            ring = HomeHoldRing(isStill = scale == 0f),
            onCustomize = { currentOnCustomize() },
            isTutorial = tutorial,
            onMarked = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
            isDemo = demo
        )
    }
}

/**
 * One component's hold (RF-15): [onClick] on a tap, [onMenu] when let go after the mark, the Customize when the ring
 * closes. Outside the home (no [HomeScreenActions.holdController]) it keeps a controller of its own, with no
 * Customize.
 */
@Composable
fun rememberHomeHold(onMenu: () -> Unit, onClick: (() -> Unit)? = null): HomeHoldHandle {
    val controller = LocalHomeActions.current.holdController
        ?: rememberHomeHoldController(onCustomize = {}, isTutorial = false)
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
        val push = handle.wavePush(this)
        translationX = push.x
        translationY = push.y
    }
    .then(if (showsPress) Modifier.indication(handle.interactionSource, handle.indication) else Modifier)
    .semantics {
        handle.onClick.value?.let { click ->
            role = Role.Button
            onClick {
                click()
                true
            }
        }
        onLongClick(label = menuLabel) {
            handle.onMenu.value()
            true
        }
        customActions = listOf(
            CustomAccessibilityAction(customizeLabel) {
                handle.controller.onCustomize()
                true
            }
        )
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
                pass = PointerEventPass.Main,
                controller = controller,
                callbacks = HomeHoldCallbacks(
                    stageOf = { elapsed ->
                        controller.stageOf(elapsed, longPressMs, demo = { HomeHoldStage.Idle }) { emptyHoldStage(it) }
                    },
                    onStage = { stage, at -> controller.showStage(stage, coordinates.toWindow(at)) },
                    onRelease = {},
                    onEnd = { controller.ring.finish(HomeHoldEnd.RELEASED) }
                )
            )
        }
}

/** The tap and hold of a row of a list on the home (RF-15), for [AppItemRowActions.press]. */
@Composable
fun homeHoldPress(): @Composable (onClick: () -> Unit, onLongClick: () -> Unit) -> Modifier {
    val label = stringResource(R.string.home_menu_customize_home)
    return remember(label) {
        val press: @Composable (() -> Unit, () -> Unit) -> Modifier = { click, longClick ->
            Modifier.homeHold(rememberHomeHold(onMenu = longClick, onClick = click), label)
        }
        press
    }
}

/**
 * Draws the hold's effect (RF-15, D-29, D-34), in `onSurfaceHigh`: the outline of the marked component (D-33), then
 * the waves that flood the home, darker and blurred, with the color of the Customize sheet (D-36). It goes over the
 * home, outside what the backdrop blurs. Let go, the waves draw back and hide [ring]; completed, the Customize takes
 * them ([HomeHoldFloodLayer]).
 */
@Composable
fun HomeHoldRingLayer(ring: HomeHoldRing, modifier: Modifier = Modifier) {
    val look = holdLook()
    val paths = remember { HomeHoldPaths() }
    val isFlooding by remember(ring) { derivedStateOf { ring.flood != null } }
    LaunchedEffect(ring, ring.end, isFlooding) {
        val end = ring.end ?: return@LaunchedEffect
        // A completed hold waits, full, for the Customize to take its waves (D-36).
        if (isFlooding) return@LaunchedEffect
        if (end == HomeHoldEnd.CLOSED) delay(HomeFloodMetrics.HANDOFF_TIMEOUT_MS)
        animate(initialValue = 0f, targetValue = 1f, animationSpec = tween(end.durationMs)) { value, _ ->
            ring.fade(value)
        }
        ring.hide()
    }
    val markIn by animateFloatAsState(
        targetValue = if (ring.mark != null) 1f else 0f,
        animationSpec = tween(HomeHoldMetrics.MARK_FADE_MS),
        label = "holdMark"
    )
    val isDimmed by remember(ring) { derivedStateOf { ring.dim > 0f } }
    Box(modifier = modifier.fillMaxSize().onGloballyPositioned { ring.bounds = it.boundsInWindow() }) {
        if (isDimmed) {
            AureoleOverlayBackdrop(
                hazeState = LocalHazeState.current,
                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = ring.dim },
                scrimsPreview = true
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            ring.mark?.let { mark ->
                val ink = look.wave.copy(alpha = look.wave.alpha * markIn * ring.markAlpha)
                drawHoldMark(bounds = mark.translate(-ring.bounds.topLeft), color = ink)
            }
            val center = ring.center ?: return@Canvas
            if (ring.flood == null) drawHoldWave(ring, center - ring.bounds.topLeft, look, paths)
        }
    }
}

private suspend fun PointerInputScope.detectComponentHold(handle: HomeHoldHandle, pass: PointerEventPass) {
    val controller = handle.controller
    val longPressMs = viewConfiguration.longPressTimeoutMillis
    var press: PressInteraction.Press? = null
    val callbacks = HomeHoldCallbacks(
        stageOf = { elapsed ->
            controller.stageOf(elapsed, longPressMs, demo = { demoHoldStage(it, longPressMs) }) {
                homeHoldStage(it, longPressMs)
            }
        },
        onDown = { at -> press = PressInteraction.Press(at).also { handle.interactionSource.tryEmit(it) } },
        onStage = { stage, at ->
            handle.isMarked = stage == HomeHoldStage.Marked || stage is HomeHoldStage.Ring
            if (stage == HomeHoldStage.Marked) controller.onMarked()
            if (handle.isMarked && controller.ring.mark == null) controller.ring.mark = handle.windowBounds()
            controller.showStage(stage, handle.coordinates.toWindow(at))
        },
        onRelease = { stage ->
            when (stage) {
                // The demo teaches the hold: a tap there must not leave the home (D-33).
                HomeHoldStage.Idle -> if (!controller.isDemo.value) handle.onClick.value?.invoke()
                HomeHoldStage.Marked, is HomeHoldStage.Ring -> handle.onMenu.value()
                HomeHoldStage.Customize -> Unit
            }
        },
        onEnd = {
            press?.let { handle.interactionSource.tryEmit(PressInteraction.Release(it)) }
            press = null
            handle.isMarked = false
            controller.ring.mark = null
            controller.ring.finish(HomeHoldEnd.RELEASED)
        }
    )
    awaitHold(pass = pass, controller = controller, callbacks = callbacks)
}

/**
 * The stage by [normal], the tutorial's while it teaches "Touch and hold" (RF-16), or [demo]'s while the onboarding
 * shows how to hold a component (D-33).
 */
private fun HomeHoldController.stageOf(
    elapsedMs: Long,
    longPressMs: Long,
    demo: (Long) -> HomeHoldStage,
    normal: (Long) -> HomeHoldStage
): HomeHoldStage = when {
    isTutorial.value -> tutorialHoldStage(elapsedMs, longPressMs)
    isDemo.value -> demo(elapsedMs)
    else -> normal(elapsedMs)
}

/** The ring follows the stage; the Customize opens once, when it closes. */
private fun HomeHoldController.showStage(stage: HomeHoldStage, at: Offset) {
    when (stage) {
        is HomeHoldStage.Ring -> ring.show(at, stage.progress)
        HomeHoldStage.Customize -> {
            ring.mark = null
            ring.finish(HomeHoldEnd.CLOSED)
            onCustomize()
        }
        else -> Unit
    }
}

private fun LayoutCoordinates?.toWindow(local: Offset): Offset =
    this?.takeIf { it.isAttached }?.localToWindow(local) ?: local
