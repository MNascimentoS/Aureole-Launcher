package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.interaction.collectIsDraggedAsState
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.utils.fadingEdges
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTab
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockPagerParams
import dev.mnascimentos.aureole.feature.home.components.clock.model.clockFrontPage
import kotlinx.coroutines.delay

/** Pages kept composed beside the visible one, so every tab is measured and the height can follow the tabs. */
private const val OFFSCREEN_PAGES = 2

/**
 * Those pages come in only once the sheet is open: composed with it, they would hold its first frames back. Opened on
 * a later tab they come at once, since the sheet is as tall as the first ones.
 */
private const val OFFSCREEN_PAGES_DELAY_MS = 600L

/**
 * Sheet content of the clock editor: one vertically scrollable page per [ClockTab], swiped sideways.
 * The pager is as tall as the active page and eases to the height of the next one while it slides,
 * so the Style tab has no empty gap below it. [sessionTallest] keeps the tallest page of the session; it is read
 * and written at measure time only (a plain holder, so growing it never recomposes). [pageHeights] holds the full
 * height of each page; the sheet reads the one in front to expand or bounce (clock-round-10 RF-21).
 */
@Composable
internal fun EditClockPager(
    pagerState: PagerState,
    params: EditClockPagerParams,
    modifier: Modifier = Modifier,
    sessionTallest: IntArray = remember { IntArray(1) },
    pageHeights: SnapshotStateList<Int> = rememberClockPageHeights()
) {
    val frontPage = rememberClockFrontPage(pagerState)
    var offscreenPages by remember { mutableIntStateOf(if (pagerState.currentPage == 0) 0 else OFFSCREEN_PAGES) }
    LaunchedEffect(Unit) {
        delay(OFFSCREEN_PAGES_DELAY_MS)
        offscreenPages = OFFSCREEN_PAGES
    }
    HorizontalPager(
        state = pagerState,
        modifier = modifier
            .fillMaxWidth()
            // No animateContentSize: its spring lagged behind the sheet while it grew, so the content was
            // revealed from the bottom up instead of moving 1:1 with the finger (ajustes-review-aislan-2 RF-F1).
            .followActivePage(pagerState, pageHeights, params.isExpanded, sessionTallest, frontPage),
        verticalAlignment = Alignment.Top,
        beyondViewportPageCount = offscreenPages,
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
                // Only the page in front tells the sheet whether content is behind its title (RF-10).
                .fadingEdges(scrollState, AureoleDS.dimens.fadingEdge, isActive = page == pagerState.settledPage)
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
                // At the end of the scroll the last control stays 16 dp away from the tab bar, the height of the fade
                // (clock-round-10 RF-09, D-08 B); counted in the page height, so the bounce rule sees it (RF-21).
                Spacer(modifier = Modifier.height(AureoleDS.dimens.fadingEdge))
            }
        }
    }
}

/** The measured height of each clock page, one per [ClockTab]; zero until measured. */
@Composable
internal fun rememberClockPageHeights(): SnapshotStateList<Int> =
    remember { mutableStateListOf<Int>().apply { repeat(ClockTab.pageCount) { add(0) } } }

@Composable
private fun ColumnScope.EditClockStylePage(params: EditClockPagerParams) {
    // Alignment first (D-10): its effect shows on the layout tiles right below.
    EditClockAlignmentSection(uiState = params.uiState, actions = params.actions)
    Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
    EditClockStyleSection(
        uiState = params.uiState,
        actions = params.actions,
        tempCustomGreeting = params.greeting.text,
        onGreetingChange = params.greeting.onChange,
        nowMillis = params.nowMillis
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
    EditClockColorsSection(
        uiState = params.uiState,
        onOpenColorPicker = params.pickers.onColor,
        onFillChange = params.actions.onUpdateClockCardFill
    )
}

/**
 * The tab the clock sheet follows (`clockFrontPage`): the pager's target once a tab is tapped or a swipe is let go,
 * the page it left while a finger drags it.
 */
@Composable
internal fun rememberClockFrontPage(pagerState: PagerState): Int {
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    return clockFrontPage(pagerState.settledPage, pagerState.targetPage, isDragged)
}
