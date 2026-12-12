package dev.mnascimentos.aureole.feature.home.components.common

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.model.HomeHoldHint
import dev.mnascimentos.aureole.feature.home.model.HomeHoldHintPlace
import dev.mnascimentos.aureole.feature.home.model.HomeHoldMark
import dev.mnascimentos.aureole.feature.home.model.HomeHoldMetrics
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import dev.mnascimentos.aureole.feature.home.model.holdHintTopLeft
import kotlin.math.roundToInt

/**
 * The label next to the finger during a hold (customize-screen-refactor D-33), which tells the two holds apart:
 * "Release for options" while only the component is marked, "Keep holding to customize" once the circle and the
 * waves are on. Above the finger and outside the circle, below when there is no room. It takes no touch and says
 * nothing to TalkBack, which has both actions of its own.
 */
@Composable
internal fun HomeHoldHintLayer(ring: HomeHoldRing, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        HoldHintLabel(R.string.home_hold_hint_menu, HomeHoldHint.MENU, ring)
        HoldHintLabel(R.string.home_hold_hint_customize, HomeHoldHint.CUSTOMIZE, ring)
    }
}

@Composable
private fun HoldHintLabel(@StringRes textRes: Int, hint: HomeHoldHint, ring: HomeHoldRing) {
    val isShown = ring.hint == hint
    val alpha by animateFloatAsState(
        targetValue = if (isShown) 1f else 0f,
        animationSpec = tween(HomeHoldMetrics.HINT_FADE_MS),
        label = "holdHint"
    )
    if (!isShown && alpha == 0f) return
    val topInset = WindowInsets.statusBars.getTop(LocalDensity.current)
    AureoleText(
        text = stringResource(textRes),
        color = AureoleDS.colors.background,
        modifier = Modifier
            .holdHintPlacement(ring, topInset, AureoleDS.dimens.small)
            .graphicsLayer { this.alpha = alpha }
            .background(AureoleDS.colors.onSurfaceHigh, RoundedCornerShape(AureoleDS.dimens.radiusFull))
            .padding(horizontal = AureoleDS.dimens.medium, vertical = AureoleDS.dimens.xSmall)
            .clearAndSetSemantics {},
        format = AureoleTextFormatParams(
            style = AureoleDS.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    )
}

/** Puts the label by the finger of [ring], inside the layer; read at placement, so a moving finger only re-places. */
private fun Modifier.holdHintPlacement(ring: HomeHoldRing, topInset: Int, margin: Dp): Modifier =
    layout { measurable, constraints ->
        val label = measurable.measure(Constraints(maxWidth = constraints.maxWidth, maxHeight = constraints.maxHeight))
        layout(constraints.maxWidth, constraints.maxHeight) {
            ring.hintAnchor?.let { ring.lastHintFinger = it - ring.bounds.topLeft }
            val at = holdHintTopLeft(
                finger = ring.lastHintFinger,
                label = Size(label.width.toFloat(), label.height.toFloat()),
                area = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat()),
                place = HomeHoldHintPlace(
                    gapPx = HomeHoldMetrics.HINT_GAP.toPx(),
                    marginPx = margin.toPx(),
                    topPx = topInset + margin.toPx()
                )
            )
            label.place(at.x.roundToInt(), at.y.roundToInt())
        }
    }

@AureolePreview
@Composable
private fun HomeHoldHintPreview() {
    AureoleLauncherTheme {
        val ring = remember {
            HomeHoldRing().apply {
                mark = HomeHoldMark(bounds = Rect.Zero, finger = Offset(PREVIEW_X, PREVIEW_Y))
            }
        }
        HomeHoldHintLayer(ring = ring)
    }
}

private const val PREVIEW_X = 400f
private const val PREVIEW_Y = 600f
