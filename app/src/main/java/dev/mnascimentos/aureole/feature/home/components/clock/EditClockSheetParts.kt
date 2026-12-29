package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.annotation.StringRes
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.homeAppearanceState
import dev.mnascimentos.aureole.composable.sheets.AureoleSheetSavedHint
import dev.mnascimentos.aureole.composable.sheets.SheetPageSwitch
import dev.mnascimentos.aureole.composable.sheets.SheetTabBarVisibility
import dev.mnascimentos.aureole.composable.sheets.asSheetPage
import dev.mnascimentos.aureole.composable.sheets.isTabBarDrawn
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockSheetPage
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTab
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockPagerParams
import dev.mnascimentos.aureole.feature.home.components.clock.model.clockColorTitleRes
import dev.mnascimentos.aureole.feature.home.components.clock.model.showsClockSaveHint
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import kotlinx.coroutines.launch

/**
 * The header of a page of the editor: "Text color", "Card color" or "Clock font", no
 * subtitle and no back arrow. The system back ([onBack]) returns to the tab; dragging
 * down or tapping outside still closes the editor ([onClose]).
 */
@Composable
internal fun AureoleEditOverlayConfig.withPage(
    page: ClockSheetPage?,
    onBack: () -> Unit,
    onClose: () -> Unit
): AureoleEditOverlayConfig {
    if (page == null) return this
    return asSheetPage(
        title = stringResource(clockPageTitleRes(page)),
        subtitle = null,
        onBack = onBack,
        onClose = onClose,
        hasBackArrow = false
    )
}

/** Title of [page]: the color's ("Text color", "Card color") or "Clock font". */
@StringRes
internal fun clockPageTitleRes(page: ClockSheetPage): Int = when (page) {
    is ClockSheetPage.Color -> clockColorTitleRes(page.role)
    ClockSheetPage.Font -> R.string.home_clock_font_title
}

/** What saves the color of [role]: the text or the card color action. */
internal fun clockColorUpdate(actions: HomeScreenActions, role: ComponentColorRole) = when (role) {
    ComponentColorRole.TEXT -> actions.onUpdateClockTextColor
    ComponentColorRole.CARD -> actions.onUpdateClockBackgroundColor
}

/**
 * The bottom bar under the tabs: on a page the tab bar shrinks and fades out with the tabs ([tabBar]), then the sheet
 * has none, as the color page always did.
 */
internal fun clockBottomBar(
    tabBar: MutableTransitionState<Boolean>,
    uiState: MainUiState,
    clockState: ClockUiState,
    actions: HomeScreenActions,
    pagerState: PagerState
): (@Composable ColumnScope.() -> Unit)? = if (tabBar.isTabBarDrawn) {
    { SheetTabBarVisibility(tabBar) { EditClockBottomBar(uiState, clockState, actions, pagerState) } }
} else {
    null
}

/**
 * The sheet content: the page open ([page]: a color page or "Clock font"), else the
 * tabs, whose measured heights go to [pageHeights].
 */
@Composable
internal fun EditClockSheetBody(
    page: ClockSheetPage?,
    pagerState: PagerState,
    params: EditClockPagerParams,
    pageHeights: SnapshotStateList<Int>,
    onColorPicked: (ComponentColorRole, ThemeColorRef?) -> Unit
) {
    // Outlives the pages, so coming back to the tabs keeps the height of the session.
    val sessionTallest = remember { IntArray(1) }
    // The page slides in over the tabs and back, as in Settings.
    SheetPageSwitch(page = page, isOnTabs = { it == null }) { shown ->
        when (shown) {
            is ClockSheetPage.Color -> EditClockColorPage(
                appearance = homeAppearanceState(),
                clockState = params.clockState,
                role = shown.role,
                onFillChange = params.actions.onUpdateClockCardFill,
                onPick = { onColorPicked(shown.role, it) }
            )
            ClockSheetPage.Font -> EditClockFontPage(
                clockState = params.clockState,
                actions = params.actions,
                nowMillis = params.nowMillis
            )
            null -> EditClockPager(
                pagerState = pagerState,
                params = params,
                sessionTallest = sessionTallest,
                pageHeights = pageHeights
            )
        }
    }
}

/** Below the tabs' content: the onboarding notice and the tab bar. */
@Composable
internal fun ColumnScope.EditClockBottomBar(
    uiState: MainUiState,
    clockState: ClockUiState,
    actions: HomeScreenActions,
    pagerState: PagerState
) {
    if (showsClockSaveHint(uiState.onboarding.stage, clockState.isClockSaveHintDismissed)) {
        AureoleSheetSavedHint(onClick = actions.onDismissClockSaveHint)
    }
    EditClockFooter(pagerState = pagerState)
}

/** Footer: tabs fixed below the preview; the margin around the bar comes from `hasTabBottomBar`. */
@Composable
internal fun ColumnScope.EditClockFooter(
    pagerState: PagerState
) {
    val scope = rememberCoroutineScope()
    EditClockTabBar(
        selected = ClockTab.resolve(
            currentPage = pagerState.currentPage,
            targetPage = pagerState.targetPage,
            isScrolling = pagerState.isScrollInProgress
        ),
        onTabSelected = { tab -> scope.launch { pagerState.animateScrollToPage(tab.index) } }
    )
}
