package dev.mnascimentos.aureole.feature.secretgame.components

import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.feature.secretgame.model.ArenaDp
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameCallbacks
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameColors
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameEngine
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameEvent
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameLayout
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGamePhase
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameSound
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameStep
import dev.mnascimentos.aureole.feature.secretgame.model.SecretKeyAction
import dev.mnascimentos.aureole.feature.secretgame.model.SecretLogoPlacement
import dev.mnascimentos.aureole.feature.secretgame.model.onKey
import dev.mnascimentos.aureole.feature.secretgame.model.rescaledTo
import dev.mnascimentos.aureole.feature.secretgame.model.secretArenaOf
import dev.mnascimentos.aureole.feature.secretgame.model.secretButtonTopLeft
import dev.mnascimentos.aureole.feature.secretgame.model.secretKeyAction
import dev.mnascimentos.aureole.feature.secretgame.model.secretLayoutOf
import dev.mnascimentos.aureole.feature.secretgame.model.secretMusicFor
import dev.mnascimentos.aureole.feature.secretgame.model.secretSoundsFor
import dev.mnascimentos.aureole.feature.secretgame.model.toFrame
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameDrawing as D
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameTuning as T

private const val NANOS_PER_MS = 1_000_000L

/**
 * The whole hidden game on top of Settings: runs the engine on every frame, handles input, Back, vibration and the
 * app going to the background. [logo] places the Settings logo.
 */
@Composable
fun SecretGameOverlay(
    logo: SecretLogoPlacement,
    bestScore: Int,
    sound: SecretGameSound,
    callbacks: SecretGameCallbacks,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val arena = secretArenaOf(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
        val density = LocalDensity.current.density
        val layout = remember(arena, logo, density) { secretLayoutOf(arena, logo, density) }
        val engine = remember { SecretGameEngine() }
        var state by remember { mutableStateOf(engine.start(layout, bestScore)) }
        LaunchedEffect(layout) {
            // Dobrou, girou ou a janela mudou de tamanho: pausa e leva a partida para a arena nova (D-03).
            if (state.layout != layout) state = engine.onLifecyclePause(state).rescaledTo(layout)
        }
        val haptic = LocalHapticFeedback.current
        val currentOnFrame by rememberUpdatedState(callbacks.onFrame)
        val currentOnGameOver by rememberUpdatedState(callbacks.onGameOver)
        val currentOnFinished by rememberUpdatedState(callbacks.onFinished)
        val currentSound by rememberUpdatedState(sound)
        val apply = { step: SecretGameStep ->
            state = step.state
            step.events.forEach { handleEvent(it, haptic, currentOnGameOver) }
            secretSoundsFor(step.events, currentSound.isOn).forEach(currentSound.player::play)
        }

        LaunchedEffect(engine) {
            var last = withFrameNanos { it }
            while (state.phase != SecretGamePhase.DONE) {
                val now = withFrameNanos { it }
                apply(engine.step(state, (now - last) / NANOS_PER_MS))
                last = now
                currentOnFrame(state.toFrame())
            }
            currentOnFinished()
        }
        SecretMusicEffect(secretMusicFor(state, sound.isOn))
        BackHandler { apply(engine.onBack(state)) }
        KeepAwakeInPortrait()
        PauseOnBackground { state = engine.onLifecyclePause(state) }

        val colors = SecretGameColors(
            ship = AureoleDS.colors.onSurfaceHigh,
            face = lerp(AureoleDS.colors.onSurfaceHigh, AureoleDS.colors.surface, D.FACE_LIGHTEN)
        )
        val focus = remember { FocusRequester() }
        LaunchedEffect(focus) { focus.requestFocus() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .secretKeys(focus) { apply(engine.onKey(state, it)) }
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    state = engine.onTap(state)
                }
        ) {
            SecretGameStage(frame = state.toFrame(), colors = colors, layout = layout, arena = arena)
        }
        val arenaWidth = with(LocalDensity.current) { arena.width.toDp() }
        val arenaLeft = with(LocalDensity.current) { arena.left.toDp() }
        if (state.phase == SecretGamePhase.PAUSED) PausedSoundButton(sound, layout, arenaWidth)
        MoveTargets(layout, ArenaDp(arenaLeft, arenaWidth), maxHeight, enabled = state.acceptsInput) {
            apply(engine.move(state, it))
        }
    }
}

/** Keyboard (D-05): with [focus], arrows, A/D and Space reach [onAction] on key down. */
private fun Modifier.secretKeys(focus: FocusRequester, onAction: (SecretKeyAction) -> Unit): Modifier =
    onKeyEvent { event ->
        val action = secretKeyAction(event.key)?.takeIf { event.type == KeyEventType.KeyDown }
        action?.let(onAction)
        action != null
    }.focusRequester(focus)

private fun handleEvent(event: SecretGameEvent, haptic: HapticFeedback, onGameOver: (Int) -> Unit) {
    when (event) {
        SecretGameEvent.LaneTick, SecretGameEvent.FireworkBurst, is SecretGameEvent.LevelUp ->
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        SecretGameEvent.Crash -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        is SecretGameEvent.GameOver -> onGameOver(event.score)
        is SecretGameEvent.CountdownTick, is SecretGameEvent.ResultShown -> Unit // só som
    }
}

/** While the game is open the screen stays on and the Activity is locked in portrait; both are restored after. */
@Composable
private fun KeepAwakeInPortrait() {
    val view = LocalView.current
    val activity = LocalActivity.current
    DisposableEffect(view, activity) {
        val previous = activity?.requestedOrientation
        view.keepScreenOn = true
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
        onDispose {
            view.keepScreenOn = false
            if (previous != null) activity.requestedOrientation = previous
        }
    }
}

@Composable
private fun PauseOnBackground(onPause: () -> Unit) {
    val owner = LocalLifecycleOwner.current
    val current by rememberUpdatedState(onPause)
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_PAUSE) current() }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
}

/** The sound pill under the pause texts: pressing it flips the sound and does not resume the game. */
@Composable
private fun BoxWithConstraintsScope.PausedSoundButton(
    sound: SecretGameSound,
    layout: SecretGameLayout,
    arenaWidth: Dp
) {
    val gap = AureoleDS.dimens.medium
    SecretSoundButton(
        isOn = sound.isOn,
        onToggle = sound.onToggle,
        modifier = Modifier
            .align(Alignment.TopCenter)
            .offset(y = arenaWidth * (layout.aspect * T.CENTER_Y_FRACTION + D.SOUND_BUTTON_GAP) + gap)
    )
}

/**
 * Transparent touch targets: over the ← → frames (bigger than the frames themselves) or, when the frames are on
 * the sides of a wide window, the whole side, to play holding the device with both hands (D-04).
 */
@Composable
private fun MoveTargets(
    layout: SecretGameLayout,
    arena: ArenaDp,
    windowHeight: Dp,
    enabled: Boolean,
    onMove: (Int) -> Unit
) {
    if (!enabled) return
    val target = arena.width * (T.BUTTON_SIZE * D.BUTTON_TARGET_SCALE)
    listOf(true, false).forEach { left ->
        val description = stringResource(if (left) R.string.secret_game_move_left else R.string.secret_game_move_right)
        val area = if (layout.buttonsOnSides) {
            Modifier
                .offset(x = if (left) 0.dp else arena.left + arena.width)
                .size(arena.left, windowHeight)
        } else {
            val center = secretButtonTopLeft(left, layout) + Offset(T.BUTTON_SIZE * D.HALF, T.BUTTON_SIZE * D.HALF)
            Modifier
                .offset(arena.left + arena.width * center.x - target * D.HALF, arena.width * center.y - target * D.HALF)
                .size(target)
        }
        Box(
            modifier = area
                .semantics { contentDescription = description }
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    onMove(if (left) -1 else 1)
                }
        )
    }
}
