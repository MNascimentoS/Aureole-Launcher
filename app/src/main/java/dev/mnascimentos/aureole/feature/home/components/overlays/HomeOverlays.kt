package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.homeDrawerState
import dev.mnascimentos.aureole.composable.homeSystemState
import dev.mnascimentos.aureole.composable.rememberFromHomeAreas
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.AppsListDrawer
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.scrubLetterFor
import dev.mnascimentos.aureole.feature.home.components.onboarding.extensions.isScrubberHintVisible
import dev.mnascimentos.aureole.feature.home.components.scrubber.CurvedAlphabetScrubber
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.ScrubberCallbacks
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.ScrubberOptions
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.homeScrubberBottomPadding
import dev.mnascimentos.aureole.feature.home.model.AllAppsOpenSource
import dev.mnascimentos.aureole.feature.home.model.AppsDrawerOverlayConfig
import dev.mnascimentos.aureole.feature.home.model.DrawerDragState
import dev.mnascimentos.aureole.feature.home.model.DrawerMotion
import dev.mnascimentos.aureole.feature.home.model.HomeOverlaysConfig
import dev.mnascimentos.aureole.feature.home.model.ScrubberOverlayConfig
import dev.mnascimentos.aureole.feature.home.model.drawerMotionFor
import dev.mnascimentos.aureole.feature.home.model.shouldResetDrawerScroll
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BoxScope.HomeOverlaysContent(
    config: HomeOverlaysConfig,
    modifier: Modifier = Modifier
) {
    val scrubLetter = remember { mutableStateOf<Char?>(null) }
    val readScrubLetter = remember(scrubLetter) { { scrubLetter.value } }
    val drawer = homeDrawerState()
    val isLeftHanded = homeSystemState().isLeftHandedMode
    AppsDrawerOverlay(
        config = AppsDrawerOverlayConfig(
            isAllAppsDrawerOpen = drawer.isAllAppsDrawerOpen,
            openSource = drawer.allAppsOpenSource,
            isLeftHandedMode = isLeftHanded,
            listState = config.listState,
            hazeState = config.hazeState,
            onClose = config.actions.onAllAppsDrawerClose,
            drawerDrag = config.drawerDrag,
            scrubLetter = readScrubLetter
        ),
        modifier = modifier
    )

    if (!drawer.isAlphabetScrubberDisabled && !WindowInsets.isImeVisible) {
        val scrubberAlign = if (isLeftHanded) {
            Alignment.BottomStart
        } else {
            Alignment.BottomEnd
        }

        ScrubberOverlay(
            config = ScrubberOverlayConfig(
                uiState = config.uiState,
                externalTouchY = config.externalTouchY,
                listState = config.listState,
                coroutineScope = config.coroutineScope,
                actions = config.actions,
                onExternalTouchYReset = config.onExternalTouchYReset,
                onScrubLetterChange = { scrubLetter.value = it }
            ),
            modifier = Modifier.align(scrubberAlign)
        )
    }
}

@Composable
fun AppsDrawerOverlay(
    config: AppsDrawerOverlayConfig,
    modifier: Modifier = Modifier,
) {
    val drag = config.drawerDrag
    LaunchedEffect(config.isAllAppsDrawerOpen) {
        if (!config.isAllAppsDrawerOpen) drag?.onDrawerClosed()
    }
    val visibleState = remember { MutableTransitionState(config.isAllAppsDrawerOpen) }
    visibleState.targetState = config.isAllAppsDrawerOpen
    // Closed and gone from the screen: the next opening starts at the first app.
    LaunchedEffect(visibleState.targetState, visibleState.currentState) {
        if (shouldResetDrawerScroll(isOpen = visibleState.targetState, isStillVisible = visibleState.currentState)) {
            config.listState.requestScrollToItem(0)
        }
    }
    // A drawer a swipe up already brought on screen appears in place: no slide of its own on top of the pull.
    val enterTransition = if (drag?.isEnterSkipped == true) {
        EnterTransition.None
    } else {
        when (drawerMotionFor(config.openSource, config.isLeftHandedMode)) {
            DrawerMotion.FROM_BOTTOM -> fadeIn() + slideInVertically { it }
            DrawerMotion.FROM_RIGHT -> fadeIn() + slideInHorizontally { it }
            DrawerMotion.FROM_LEFT -> fadeIn() + slideInHorizontally { -it }
        }
    }

    val exitTransition = when (drawerMotionFor(config.openSource, config.isLeftHandedMode)) {
        DrawerMotion.FROM_BOTTOM -> fadeOut() + slideOutVertically { it }
        DrawerMotion.FROM_RIGHT -> fadeOut() + slideOutHorizontally { it }
        DrawerMotion.FROM_LEFT -> fadeOut() + slideOutHorizontally { -it }
    }

    AnimatedVisibility(
        visibleState = visibleState,
        enter = enterTransition,
        exit = exitTransition,
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { config.onClose() })
                },
        ) {
            val drawerAlign =
                if (config.isLeftHandedMode) Alignment.CenterStart else Alignment.CenterEnd

            AppsListDrawer(
                listState = config.listState,
                hazeState = config.hazeState,
                scrubLetter = config.scrubLetter,
                modifier = Modifier.align(drawerAlign).drawerCloseDrag(config.listState, config.onClose),
            )
        }
    }
    if (drag != null && drag.isActive && !config.isAllAppsDrawerOpen) {
        PulledDrawer(config = config, drag = drag)
    }
}

/** The drawer while a swipe up pulls it: it rises with the finger, and the real one takes its place when it opens. */
@Composable
private fun PulledDrawer(config: AppsDrawerOverlayConfig, drag: DrawerDragState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = (1f - drag.progress.value) * size.height
                alpha = (drag.progress.value * PULL_FADE_IN).coerceAtMost(1f)
            }
    ) {
        AppsListDrawer(
            listState = config.listState,
            hazeState = config.hazeState,
            modifier = Modifier.align(if (config.isLeftHandedMode) Alignment.CenterStart else Alignment.CenterEnd)
        )
    }
}

private const val PULL_FADE_IN = 4f

@Composable
fun ScrubberOverlay(
    config: ScrubberOverlayConfig,
    modifier: Modifier = Modifier
) {
    var lastScrolledIndex by remember { mutableIntStateOf(-1) }
    var scrubLetter by remember { mutableStateOf<Char?>(null) }
    val onScrubLetterChange by rememberUpdatedState(config.onScrubLetterChange)
    // The alphabet can leave mid scrub (the keyboard opens): the list goes back to all the apps.
    DisposableEffect(Unit) { onDispose { onScrubLetterChange(null) } }
    val drawer = homeDrawerState()

    CurvedAlphabetScrubber(
        alphabet = drawer.alphabet,
        options = ScrubberOptions(
            isAlwaysVisible = drawer.isAllAppsDrawerOpen,
            isGestureEnabled = drawer.isAllAppsDrawerOpen,
            externalTouchY = config.externalTouchY(),
            isHintVisible = rememberFromHomeAreas(config.uiState) { it.isScrubberHintVisible },
            // Above the search button whatever the height of the navigation bar.
            bottomPadding = homeScrubberBottomPadding(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            ),
            isProminentSelection = true
        ),
        callbacks = ScrubberCallbacks(
            onLetterSelected = { letter ->
                config.actions.onboarding.onAlphabetScrubbed()
                if (!drawer.isAllAppsDrawerOpen) {
                    config.actions.onAllAppsDrawerOpenFromEdge()
                }
                // While the finger is on the alphabet the list shows only the apps of its letter, unless the
                // Behavior setting keeps them all.
                if (!drawer.isAllAppsShownWhileScrubbing) {
                    scrubLetter = scrubLetterFor(letter, scrubLetter, drawer.letterIndexMap)
                    onScrubLetterChange(scrubLetter)
                }
                drawer.letterIndexMap[letter]?.let { targetIndex ->
                    if (targetIndex != lastScrolledIndex) {
                        lastScrolledIndex = targetIndex
                        config.coroutineScope.launch {
                            config.listState.scrollToItem(targetIndex)
                        }
                    }
                }
            },
            onInteractionStarted = {
                if (!drawer.isAllAppsDrawerOpen) {
                    config.actions.onAllAppsDrawerOpenFromEdge()
                }
            },
            onInteractionEnded = {
                lastScrolledIndex = -1
                scrubLetter = null
                onScrubLetterChange(null)
                config.onExternalTouchYReset()
            }
        ),
        modifier = modifier
    )
}

@AureolePreview
@Composable
private fun AppsDrawerOverlayPreview() {
    AureoleLauncherTheme {
        AppsDrawerOverlay(
            config = AppsDrawerOverlayConfig(
                isAllAppsDrawerOpen = true,
                openSource = AllAppsOpenSource.EDGE,
                isLeftHandedMode = false,
                listState = rememberLazyListState(),
                hazeState = remember { HazeState() },
                onClose = {}
            )
        )
    }
}
