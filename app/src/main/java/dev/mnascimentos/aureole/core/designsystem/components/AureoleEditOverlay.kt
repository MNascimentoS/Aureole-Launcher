package dev.mnascimentos.aureole.core.designsystem.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.model.OverlayDismissState
import dev.mnascimentos.aureole.core.designsystem.model.OverlaySheetStateData
import dev.mnascimentos.aureole.core.designsystem.model.backHandler
import dev.mnascimentos.aureole.core.designsystem.model.dismissHandler
import dev.mnascimentos.aureole.core.designsystem.model.rememberAureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.model.userDismiss
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.LocalAnimatedVisibilityScope

/**
 * Fullscreen modal overlay sheet for edit mode features (such as container/clock/widget group editing).
 *
 * Supports background blur via Haze, a sheet that slides up from below the screen, rests hugging its content (up
 * to 60% of the screen) and expands up to its content (at most 90%) or, when the content already fits, stretches
 * with resistance and springs back, swipe-down dismiss, an invisible gesture zone at the top (double tap to resize,
 * hold for settings), a preview anchored above the sheet, bottom bar actions and custom sheet layout. In landscape,
 * an overlay with a preview puts it on the left and the sheet on the right (`overlayLayoutFor`).
 *
 * @param modifier The [Modifier] applied to the root overlay layout.
 * @param state The [AureoleEditOverlayState] holding the internal visibility and whether the sheet is expanded.
 * @param params Configuration and content slots provided via [AureoleEditOverlayParams].
 * @param onDismissRequest Last-resort callback when the overlay is dismissed and the config sets neither
 * `onDismiss` nor `onBackPress`.
 */
@Composable
fun AureoleEditOverlay(
    modifier: Modifier = Modifier,
    state: AureoleEditOverlayState = rememberAureoleEditOverlayState(),
    params: AureoleEditOverlayParams = AureoleEditOverlayParams(),
    onDismissRequest: () -> Unit = {},
) {
    val updateInternalVisible: (Boolean) -> Unit = { value ->
        state.internalVisible = value
    }

    val config = params.config
    val isInspection = LocalInspectionMode.current
    val effectiveAnimated = config.animated && !isInspection

    val overlayState = rememberOverlayDismissState(
        config = config,
        internalVisible = state.internalVisible,
        onInternalVisibleChanged = updateInternalVisible,
        effectiveAnimated = effectiveAnimated,
        onDismissRequest = onDismissRequest
    )

    // A locked overlay (a showcase) still swallows back, drag-down and tap-outside, but they do nothing.
    val userDismiss = config.userDismiss(overlayState.triggerDismiss)
    if (!isInspection) {
        val backAction by rememberUpdatedState(config.userDismiss(config.backHandler(overlayState.triggerDismiss)))
        BackHandler(enabled = config.isVisible && state.internalVisible) { backAction() }
    }

    // The pieces animate on their own: the backdrop and the preview fade, the sheet slides up from below the
    // screen and back down from wherever it is (mid-drag included). See OverlayContentBox.
    AnimatedVisibility(
        visibleState = overlayState.visibleState,
        enter = EnterTransition.None,
        exit = ExitTransition.None,
        modifier = modifier.fillMaxSize()
    ) {
        CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
            OverlayContentBox(
                stateData = OverlaySheetStateData(
                    isExpanded = state.isExpanded,
                    onExpandedChanged = { state.isExpanded = it },
                    effectiveAnimated = effectiveAnimated,
                    triggerDismiss = userDismiss,
                    animScope = this,
                    onCollapserChanged = { state.collapser = it }
                ),
                params = params,
                hazeState = config.hazeState
            )
        }
    }
}

@Composable
private fun rememberOverlayDismissState(
    config: AureoleEditOverlayConfig,
    internalVisible: Boolean,
    onInternalVisibleChanged: (Boolean) -> Unit,
    effectiveAnimated: Boolean,
    onDismissRequest: () -> Unit
): OverlayDismissState {
    val isVisible = config.isVisible
    val dismissAction by rememberUpdatedState(config.dismissHandler(onDismissRequest))

    val visibleState = remember(effectiveAnimated) {
        MutableTransitionState(if (effectiveAnimated) false else isVisible)
    }.apply {
        targetState = if (effectiveAnimated) isVisible && internalVisible else isVisible
    }

    val triggerDismiss = remember(
        effectiveAnimated,
        internalVisible,
        onInternalVisibleChanged
    ) {
        {
            if (effectiveAnimated) {
                onInternalVisibleChanged(false)
            } else {
                dismissAction()
            }
        }
    }

    LaunchedEffect(visibleState.currentState, visibleState.isIdle, internalVisible) {
        val isHidden = !visibleState.currentState && !internalVisible
        if (effectiveAnimated && visibleState.isIdle && isHidden) {
            dismissAction()
        }
    }

    return remember(visibleState, internalVisible, triggerDismiss) {
        OverlayDismissState(visibleState, internalVisible, triggerDismiss)
    }
}

@AureolePreview
@Composable
private fun AureoleEditOverlayPreview() {
    AureoleLauncherTheme {
        AureoleEditOverlay(
            onDismissRequest = {},
            params = AureoleEditOverlayParams(
                config = AureoleEditOverlayConfig(title = "Edit Section"),
                previewContent = {
                    Text(
                        text = "Preview Slot",
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center)
                    )
                },
                sheetContent = {
                    Text(
                        text = "Sheet Content",
                        color = AureoleDS.colors.onSurfaceHigh
                    )
                }
            )
        )
    }
}
