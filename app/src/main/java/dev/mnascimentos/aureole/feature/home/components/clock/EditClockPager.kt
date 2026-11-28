package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.constrainHeight
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.utils.fadingEdges
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTab
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockPagerParams
import dev.mnascimentos.aureole.feature.home.components.clock.model.pagerMinHeight
import dev.mnascimentos.aureole.feature.home.components.clock.model.sessionTallestPage

/** Pages kept composed beside the visible one, so every tab is measured and the height can follow the tabs. */
private const val OFFSCREEN_PAGES = 2

/**
 * Sheet content of the clock editor: one vertically scrollable page per [ClockTab], swiped sideways.
 * The pager is as tall as the active page and eases to the height of the next one while it slides,
 * so the Style tab has no empty gap below it. [sessionTallest] keeps the tallest page of the session; it is read
 * and written at measure time only (a plain holder, so growing it never recomposes).
 */
@Composable
internal fun EditClockPager(
    pagerState: PagerState,
    params: EditClockPagerParams,
    modifier: Modifier = Modifier,
    sessionTallest: IntArray = remember { IntArray(1) }
) {
    val pageHeights = remember { mutableStateListOf<Int>().apply { repeat(ClockTab.pageCount) { add(0) } } }

    HorizontalPager(
        state = pagerState,
        modifier = modifier
            .fillMaxWidth()
            // No animateContentSize: its spring lagged behind the sheet while it grew, so the content was
            // revealed from the bottom up instead of moving 1:1 with the finger (ajustes-review-aislan-2 RF-F1).
            .followActivePage(pagerState, pageHeights, params.isExpanded, sessionTallest),
        verticalAlignment = Alignment.Top,
        beyondViewportPageCount = OFFSCREEN_PAGES,
        key = { it }
    ) { page ->
        val tab = ClockTab.fromPage(page)
        val description = stringResource(
            R.string.home_clock_tab_page_description,
            stringResource(tab.labelRes)
        )
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = description }
                .fadingEdges(scrollState, AureoleDS.dimens.fadingEdge)
                .verticalScroll(scrollState)
                .padding(horizontal = AureoleDS.dimens.small)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { pageHeights[page] = it.height }
            ) {
                when (tab) {
                    ClockTab.STYLE -> EditClockStylePage(params)
                    ClockTab.FORMAT -> EditClockFormatPage(params)
                    ClockTab.COLORS -> EditClockColorsPage(params)
                }
                // No room under the last control: the fading edge itself meets the notice and the tab bar, almost
                // without margin (telas-ajustesfundo RF-05).
            }
        }
    }
}

/**
 * Sizes the pager from the measured page heights (at rest, at least the tallest page of the session, see
 * [pagerMinHeight] and [sessionTallestPage]); read at measure time, so a swipe does not recompose.
 */
private fun Modifier.followActivePage(
    pagerState: PagerState,
    pageHeights: List<Int>,
    isExpanded: Boolean,
    sessionTallest: IntArray
): Modifier =
    layout { measurable, constraints ->
        val followed = ClockTab.pagerHeight(pageHeights, pagerState.currentPage, pagerState.currentPageOffsetFraction)
        sessionTallest[0] = sessionTallestPage(sessionTallest[0], pageHeights)
        val wanted = maxOf(followed, pagerMinHeight(isExpanded, sessionTallest[0]))
        val height = constraints.constrainHeight(wanted)
        val fixed = if (wanted > 0) constraints.copy(minHeight = height, maxHeight = height) else constraints
        val placeable = measurable.measure(fixed)
        layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
    }

@Composable
private fun ColumnScope.EditClockStylePage(params: EditClockPagerParams) {
    // Alignment first (D-10): its effect shows on the layout tiles right below.
    EditClockAlignmentSection(uiState = params.uiState, actions = params.actions)
    Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
    EditClockStyleSection(
        uiState = params.uiState,
        actions = params.actions,
        tempCustomGreeting = params.greeting.text,
        onGreetingChange = params.greeting.onChange
    )
    Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
    EditClockFontSection(uiState = params.uiState, onOpenFontPicker = params.pickers.onFont)
}

@Composable
private fun ColumnScope.EditClockFormatPage(params: EditClockPagerParams) {
    EditClockFormatSection(uiState = params.uiState, actions = params.actions, nowMillis = params.nowMillis)
}

@Composable
private fun ColumnScope.EditClockColorsPage(params: EditClockPagerParams) {
    EditClockColorsSection(uiState = params.uiState, onOpenColorPicker = params.pickers.onColor)
}
