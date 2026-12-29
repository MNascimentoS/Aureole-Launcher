package dev.mnascimentos.aureole.feature.home.components.minihome

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.DpSize
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.LocalHomeAreaStates
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.ProvideHomeAreaStates
import dev.mnascimentos.aureole.composable.minihome.model.MiniHomeBackdrop
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.utils.LocalAnimatedVisibilityScope
import dev.mnascimentos.aureole.core.designsystem.utils.LocalSharedTransitionScope
import dev.mnascimentos.aureole.feature.home.MainHomeLayout
import dev.mnascimentos.aureole.feature.home.components.minihome.model.HomeMiniatureFrame
import dev.mnascimentos.aureole.feature.home.components.minihome.model.homeMiniatureFrame
import dev.mnascimentos.aureole.feature.home.components.minihome.model.miniatureGroups
import dev.mnascimentos.aureole.feature.home.components.minihome.model.miniatureState
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions

/** Test tag of the miniature of the home. */
const val HOME_MINIATURE_TAG = "home_miniature"

private const val BORDER_ALPHA = 0.3f

/**
 * The miniature a sheet previews a look on: the home the user built when the sheet is over it (the home state has a
 * grid), else [sample] (the settings screen, where there is no home behind).
 */
@Composable
fun HomePreviewMiniature(
    backdrop: MiniHomeBackdrop,
    modifier: Modifier = Modifier,
    sample: @Composable (Modifier) -> Unit
) {
    if (LocalHomeUiState.current.gridItems.isNotEmpty()) {
        HomeMiniature(backdrop = backdrop, modifier = modifier)
    } else {
        sample(modifier)
    }
}

/**
 * The home the user built, reduced and inert, on [backdrop]: what the sheets that change a look preview it on.
 * It is the home of the other orientation ([homeMiniatureFrame]), drawn by the home's own
 * layout in the theme around it, so a pending palette or font shows on it; widgets are a still picture.
 */
@Composable
fun HomeMiniature(backdrop: MiniHomeBackdrop, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val window = LocalWindowInfo.current.containerSize
    val windowSize = with(density) { DpSize(window.width.toDp(), window.height.toDp()) }
    BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val frame = homeMiniatureFrame(window = windowSize, maxWidth = maxWidth)
        val shape = RoundedCornerShape(AureoleDS.dimens.radiusLarge)
        Box(
            modifier = Modifier
                .size(frame.size)
                .clip(shape)
                .background(backdrop.backgroundColor ?: AureoleDS.colors.background)
                .border(AureoleDS.dimens.borderMinimal, AureoleDS.colors.outline.copy(alpha = BORDER_ALPHA), shape)
                .testTag(HOME_MINIATURE_TAG)
                .clearAndSetSemantics {}
        ) {
            backdrop.content?.invoke()
            ReducedHome(frame)
            // Nothing in the miniature takes a touch.
            Box(modifier = Modifier.matchParentSize().pointerInput(Unit) {})
        }
    }
}

/**
 * The home's layout at the full size of [frame]'s screen, drawn reduced: laid out exactly as on the real screen
 * (the clock is a native view and sizes itself by the screen), then scaled down as a picture.
 */
@Composable
private fun ReducedHome(frame: HomeMiniatureFrame) {
    val configuration = LocalConfiguration.current
    val turned = remember(configuration, frame) {
        Configuration(configuration).apply {
            orientation = orientationOf(frame.isLandscape)
            screenWidthDp = frame.screen.width.value.toInt()
            screenHeightDp = frame.screen.height.value.toInt()
        }
    }
    val uiState = LocalHomeUiState.current
    val areaStates = LocalHomeAreaStates.current
    val groups = remember(areaStates) { derivedStateOf { areaStates.groups.value.miniatureGroups() } }
    ProvideHomeAreaStates(
        clock = areaStates.clock,
        widgets = areaStates.widgets,
        groups = groups,
        appearance = areaStates.appearance
    ) {
        ReducedHomeContent(frame, turned, uiState)
    }
}

@Composable
private fun ReducedHomeContent(frame: HomeMiniatureFrame, turned: Configuration, uiState: MainUiState) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalConfiguration provides turned,
        LocalHomeUiState provides remember(uiState, frame.isLandscape) { uiState.miniatureState(frame.isLandscape) },
        LocalHomeActions provides remember { createDefaultHomeScreenActions() },
        // The home behind owns the shared elements: the copy takes no part in its transitions.
        LocalSharedTransitionScope provides null,
        LocalAnimatedVisibilityScope provides null
    ) {
        Box(
            modifier = Modifier
                .offset(x = frame.homeOffset.width, y = frame.homeOffset.height)
                .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                .requiredSize(frame.screen)
                .graphicsLayer {
                    scaleX = frame.homeScale
                    scaleY = frame.homeScale
                    transformOrigin = TransformOrigin(0f, 0f)
                }
                // The real bars are not over the miniature, which keeps no room for them.
                .consumeWindowInsets(WindowInsets.systemBars)
        ) {
            MainHomeLayout(
                appWidgetHost = null,
                currentHeightPx = with(density) { frame.screen.height.toPx() },
                favListState = rememberLazyListState(),
                hazeState = remember { HazeState() }
            )
        }
    }
}

private fun orientationOf(isLandscape: Boolean): Int =
    if (isLandscape) Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT
