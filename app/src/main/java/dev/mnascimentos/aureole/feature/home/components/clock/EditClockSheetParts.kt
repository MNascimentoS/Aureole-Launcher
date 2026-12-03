package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.composable.sheets.AureoleSheetSavedHint
import dev.mnascimentos.aureole.composable.sheets.asSheetPage
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTab
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockPagerParams
import dev.mnascimentos.aureole.feature.home.components.clock.model.clockColorTitleRes
import dev.mnascimentos.aureole.feature.home.components.clock.model.showsClockSaveHint
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import kotlinx.coroutines.launch

/**
 * The header of the color page (RF-E4): "Text color" / "Card color", no subtitle and no back arrow
 * (clock-round-10 RF-14, D-13 A). The system back ([onBack]) returns to the Colors tab; dragging down or tapping
 * outside still closes the editor ([onClose]).
 */
@Composable
internal fun AureoleEditOverlayConfig.withColorPage(
    role: ComponentColorRole?,
    onBack: () -> Unit,
    onClose: () -> Unit
): AureoleEditOverlayConfig {
    if (role == null) return this
    return asSheetPage(
        title = stringResource(clockColorTitleRes(role)),
        subtitle = null,
        onBack = onBack,
        onClose = onClose,
        hasBackArrow = false
    )
}

/** What saves the color of [role]: the text or the card color action. */
internal fun clockColorUpdate(actions: HomeScreenActions, role: ComponentColorRole) = when (role) {
    ComponentColorRole.TEXT -> actions.onUpdateClockTextColor
    ComponentColorRole.CARD -> actions.onUpdateClockBackgroundColor
}

/** The bottom bar under the tabs; none on the color page, which hides the tab bar (RF-E5). */
internal fun clockBottomBar(
    colorRole: ComponentColorRole?,
    clockState: MainUiState,
    actions: HomeScreenActions,
    pagerState: PagerState
): (@Composable ColumnScope.() -> Unit)? = if (colorRole == null) {
    { EditClockBottomBar(clockState, actions, pagerState) }
} else {
    null
}

/**
 * The sheet content: the color page of [colorRole] while one is open (RF-E4), else the tabs, whose measured heights
 * go to [pageHeights] (clock-round-10 RF-21).
 */
@Composable
internal fun EditClockSheetBody(
    colorRole: ComponentColorRole?,
    pagerState: PagerState,
    params: EditClockPagerParams,
    pageHeights: SnapshotStateList<Int>,
    onColorPicked: (ComponentColorRole, ThemeColorRef?) -> Unit
) {
    // Outlives the color page, so coming back to the tabs keeps the height of the session (RF-C2).
    val sessionTallest = remember { IntArray(1) }
    if (colorRole != null) {
        EditClockColorPage(uiState = params.uiState, role = colorRole) { onColorPicked(colorRole, it) }
    } else {
        EditClockPager(
            pagerState = pagerState,
            params = params,
            sessionTallest = sessionTallest,
            pageHeights = pageHeights
        )
    }
}

/** Below the tabs' content: the onboarding notice (RF-D2) and the tab bar. */
@Composable
internal fun ColumnScope.EditClockBottomBar(
    clockState: MainUiState,
    actions: HomeScreenActions,
    pagerState: PagerState
) {
    if (showsClockSaveHint(clockState.onboarding.stage, clockState.isClockSaveHintDismissed)) {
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
