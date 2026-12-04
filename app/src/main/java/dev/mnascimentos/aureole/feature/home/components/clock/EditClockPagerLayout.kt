package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTab
import dev.mnascimentos.aureole.feature.home.components.clock.model.activePageHeight
import dev.mnascimentos.aureole.feature.home.components.clock.model.pagerMinHeight
import dev.mnascimentos.aureole.feature.home.components.clock.model.sessionTallestPage

/**
 * Sizes the pager from the measured page heights (at rest, at least the tallest page of the session, see
 * [pagerMinHeight] and [sessionTallestPage]); read at measure time, so a swipe does not recompose.
 *
 * Its intrinsic height is the full height of the tab the sheet follows (`frontPage`, see `clockFrontPage`): the
 * pager is a lazy layout with no intrinsic height of its own, and the sheet asks it to know whether the tab fits at
 * rest (bounce) or how far to expand (clock-round-10 RF-21). Never measured yet, it asks the pager, which keeps
 * the old rule.
 */
internal fun Modifier.followActivePage(
    pagerState: PagerState,
    pageHeights: List<Int>,
    isExpanded: Boolean,
    sessionTallest: IntArray,
    frontPage: Int = pagerState.settledPage
): Modifier = then(FollowActivePageModifier(pagerState, pageHeights, isExpanded, sessionTallest, frontPage))

private class FollowActivePageModifier(
    private val pagerState: PagerState,
    private val pageHeights: List<Int>,
    private val isExpanded: Boolean,
    private val sessionTallest: IntArray,
    private val frontPage: Int
) : LayoutModifier {
    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val followed = ClockTab.pagerHeight(pageHeights, pagerState.currentPage, pagerState.currentPageOffsetFraction)
        sessionTallest[0] = sessionTallestPage(sessionTallest[0], pageHeights)
        val wanted = maxOf(followed, pagerMinHeight(isExpanded, sessionTallest[0]))
        val height = constraints.constrainHeight(wanted)
        val fixed = if (wanted > 0) constraints.copy(minHeight = height, maxHeight = height) else constraints
        val placeable = measurable.measure(fixed)
        return layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
    }

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int): Int =
        activePageHeight(pageHeights, frontPage) ?: measurable.maxIntrinsicHeight(width)

    override fun IntrinsicMeasureScope.minIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int): Int =
        activePageHeight(pageHeights, frontPage) ?: measurable.minIntrinsicHeight(width)
}
