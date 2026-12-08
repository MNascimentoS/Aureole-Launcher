package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.clock.fillLayout
import dev.mnascimentos.aureole.composable.clock.model.ClockHazeConfig
import dev.mnascimentos.aureole.composable.clock.model.ClockHeaderConfig
import dev.mnascimentos.aureole.composable.clock.model.ClockTextSpan
import dev.mnascimentos.aureole.composable.clock.model.clockTextSpan
import dev.mnascimentos.aureole.composable.clock.rememberClockTextWidthDp
import dev.mnascimentos.aureole.composable.clock.scaledLayout
import dev.mnascimentos.aureole.composable.preview.model.previewFitScale
import dev.mnascimentos.aureole.composable.sheets.isTabBarDrawn
import dev.mnascimentos.aureole.composable.sheets.rememberSheetTabBarState
import dev.mnascimentos.aureole.composable.showsHomeSheetLogo
import dev.mnascimentos.aureole.core.designsystem.components.AureoleEditOverlay
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.model.LocalOverlayLayout
import dev.mnascimentos.aureole.core.designsystem.model.OverlayHostSpec
import dev.mnascimentos.aureole.core.designsystem.model.OverlayLayout
import dev.mnascimentos.aureole.core.designsystem.model.rememberAureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.defaultClockConfig
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.editingClockSize
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.forClockEditor
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.inEveryClockFont
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.isClockBackgroundEnabled
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.toHeaderConfig
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockSheetPage
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockTab
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockGreeting
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockOverlayOptions
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockPagerParams
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockPickerOpeners
import dev.mnascimentos.aureole.feature.home.components.clock.model.clockSheetContentKey
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop

private const val DISMISS_DELAY_MS = 300L

@Composable
fun EditClockBottomSheet(
    uiState: MainUiState,
    actions: HomeScreenActions,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    val overlayState = rememberAureoleEditOverlayState()
    EditClockOverlay(
        uiState = uiState,
        actions = actions,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        options = remember(hazeState, overlayState) { EditClockOverlayOptions(hazeState, overlayState) }
    )
}

/** Clock editor overlay; [options] carries the blur source and the sheet state. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditClockOverlay(
    uiState: MainUiState,
    actions: HomeScreenActions,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    options: EditClockOverlayOptions = EditClockOverlayOptions()
) {
    // The editor shows and changes the clock being edited: its clock fields hold that clock's look.
    val clockState = remember(uiState) { uiState.forClockEditor() }
    var isVisible by rememberEditorVisibility(onDismissRequest)

    val savedGreeting = clockState.clockCustomGreeting
    var tempCustomGreeting by remember(savedGreeting) { mutableStateOf(savedGreeting) }
    val pagerState = rememberClockPagerState(options.initialTab)
    val pageHeights = rememberClockPageHeights()
    val effectiveHazeState = if (clockState.isHazeEnabled) options.hazeState else null
    var openPage by remember { mutableStateOf(options.initialPage) }
    val preview = clockPreview(clockState, tempCustomGreeting, effectiveHazeState)
    val greeting = EditClockGreeting(tempCustomGreeting) {
        tempCustomGreeting = it
        actions.onUpdateClockCustomGreeting(it)
    }
    val pickers = EditClockPickerOpeners(
        // The font page opens as the sheet is: expanded, the pinned clock still shows above it (clock-round-14 RF-04).
        onFont = { openPage = ClockSheetPage.Font },
        onColor = { openPage = ClockSheetPage.Color(it) }
    )

    val page = openPage
    val tabBar = rememberSheetTabBarState(isOnTabs = page == null)
    // The color pages and the "Clock font" page replace the tabs inside this sheet (RF-E4, D-02; clock-round-11 RF-05).
    Box(modifier = modifier.fillMaxSize()) {
        AureoleEditOverlay(
            onDismissRequest = { isVisible = false },
            state = options.overlayState,
            params = AureoleEditOverlayParams(
                config = clockOverlayConfig(clockState, actions, effectiveHazeState, isVisible).copy(
                    // The tab the sheet follows and its height (or the page open): it bounces when it fits at rest
                    // (RF-21); an expanded sheet starts back to rest as the tab is tapped, with the page.
                    contentKey = page ?: clockSheetContentKey(rememberClockFrontPage(pagerState), pageHeights),
                    followsContentHeight = true
                ).withPage(
                    page = page,
                    onBack = { openPage = null },
                    onClose = { isVisible = false }
                ).copy(
                    // While the tab bar shrinks away it keeps its margins, so the sheet does not jump (RF-07).
                    hasTabBottomBar = tabBar.isTabBarDrawn
                ),
                previewContent = preview,
                previewReserveContent = clockPreviewReserve(clockState, tempCustomGreeting),
                bottomBarContent = clockBottomBar(tabBar, clockState, actions, pagerState),
                sheetContent = {
                    EditClockSheetBody(
                        page = page,
                        pagerState = pagerState,
                        params = options.pagerParams(clockState, actions, greeting, pickers),
                        pageHeights = pageHeights,
                        onColorPicked = { role, picked ->
                            // Applied at once; the page stays open, the system back goes back (clock-round-10 D-13).
                            clockColorUpdate(actions, role)(picked)
                        }
                    )
                }
            )
        )
    }
}

@Composable
private fun clockOverlayConfig(
    clockState: MainUiState,
    actions: HomeScreenActions,
    hazeState: HazeState?,
    isVisible: Boolean
) = AureoleEditOverlayConfig(
    title = stringResource(R.string.home_clock_customize_title),
    onSettingsClick = { actions.onSettingsClick() },
    showHeaderAction = showsHomeSheetLogo(),
    hazeState = hazeState,
    isVisible = isVisible,
    isLeftHanded = clockState.isLeftHandedMode,
    edgeToEdgeContent = true,
    hasTabBottomBar = true,
    // No save button (D-06): the sheet closes by dragging, so the handle shows when a release would close it.
    showsDismissFeedback = true,
    // Next to the preview the sheet stays narrow, so the clock grows in its column (clock-round-13 D-11 B).
    host = OverlayHostSpec(sideBySideMaxSheetWidth = AureoleDS.dimens.sideSheetMaxWidth),
    // The pages end with this margin before the tab bar: alone it does not make the sheet expand (D-19).
    contentEndMargin = AureoleDS.dimens.fadingEdge
)

/** The clock being edited above the sheet, with the message being typed. */
private fun clockPreview(
    clockState: MainUiState,
    tempCustomGreeting: String,
    hazeState: HazeState?
): @Composable BoxScope.() -> Unit = {
    EditClockPreviewCard(uiState = clockState, tempCustomGreeting = tempCustomGreeting, hazeState = hazeState)
}

/**
 * The clock being edited in every font of the "Clock font" page, stacked: never shown, the overlay keeps the room of
 * the tallest above the expanded sheet on every page, so picking a font does not move the sheet (clock-round-15
 * RF-01, D-01 A, D-03 B). Size, weight and layout are the current ones, so changing them still moves it (RF-03).
 */
private fun clockPreviewReserve(
    clockState: MainUiState,
    tempCustomGreeting: String
): @Composable BoxScope.() -> Unit = {
    val looks = remember(clockState) { clockState.inEveryClockFont() }
    looks.forEach { look -> EditClockPreviewCard(uiState = look, tempCustomGreeting = tempCustomGreeting) }
}

/** What the pages of the editor show and change. */
private fun EditClockOverlayOptions.pagerParams(
    clockState: MainUiState,
    actions: HomeScreenActions,
    greeting: EditClockGreeting,
    pickers: EditClockPickerOpeners
) = EditClockPagerParams(
    uiState = clockState,
    actions = actions,
    isExpanded = overlayState.isExpanded,
    greeting = greeting,
    nowMillis = nowMillis,
    pickers = pickers
)

/** Whether the editor shows: setting it to false slides it out, then [onDismissRequest] runs. */
@Composable
private fun rememberEditorVisibility(onDismissRequest: () -> Unit): MutableState<Boolean> {
    val isVisible = remember { mutableStateOf(true) }
    LaunchedEffect(isVisible.value) {
        if (!isVisible.value) {
            delay(DISMISS_DELAY_MS)
            onDismissRequest()
        }
    }
    return isVisible
}

/** Pager state for the tabs; ticks the haptics every time the page changes. */
@Composable
private fun rememberClockPagerState(initialTab: ClockTab): PagerState {
    val pagerState = rememberPagerState(initialPage = initialTab.index) { ClockTab.pageCount }
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.drop(1).collect {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        }
    }
    return pagerState
}

/**
 * The clock being edited, drawn as on the home (RF-B5): at the size it has there, shrunk if it does not fit above
 * the sheet, with the real glass opacity (RF-B6). Next to the sheet (landscape) it grows instead, to the width of its
 * column less 16 dp on each side and no taller than the column: the card, or the text of a clock without a card, which
 * is all that shows of it (clock-round-13 RF-12). Never measured yet: it fills the width, as before.
 */
@Composable
internal fun EditClockPreviewCard(
    uiState: MainUiState,
    tempCustomGreeting: String,
    hazeState: HazeState? = null
) {
    val homeSize = uiState.editingClockSize
    // The clock fields of uiState hold the edited clock (forClockEditor); all of them, the background too.
    val config = uiState.defaultClockConfig().toHeaderConfig().copy(customGreeting = tempCustomGreeting)
    val isSideBySide = LocalOverlayLayout.current == OverlayLayout.SIDE_BY_SIDE
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AureoleDS.dimens.medium),
        contentAlignment = Alignment.Center
    ) {
        // The list header clock (no id) has a free height on the home: no cap, so a bigger text size grows the preview
        // as it grows the home (clock-round-10-2 RF-07).
        val hasFreeHeight = uiState.editingClockId == null
        val clockModifier = homeSize?.let { size ->
            val fit = if (isSideBySide) {
                val focus = previewFocus(uiState, config, size, hasFreeHeight)
                Modifier.fillLayout(
                    focusStart = focus?.startDp?.dp ?: AureoleDS.dimens.zero,
                    focusWidth = focus?.widthDp?.dp ?: Dp.Unspecified
                )
            } else {
                val scale = previewFitScale(size.width.value, size.height.value, maxWidth.value, maxHeight.value)
                Modifier.scaledLayout(scale)
            }
            fit
                .width(size.width)
                .then(if (hasFreeHeight) Modifier else Modifier.heightIn(max = size.height))
        } ?: Modifier
        HomeClockHeader(
            modifier = clockModifier,
            hazeConfig = ClockHazeConfig(
                isHazeEnabled = uiState.isHazeEnabled,
                hazeState = hazeState,
                hazeOpacity = uiState.hazeOpacity,
                isBackgroundEnabled = uiState.isClockBackgroundEnabled
            ),
            config = config
        )
    }
}

/**
 * What of the clock fills its column next to the sheet (RF-12): null for the whole card, or without a card the span
 * of its text, the only part that shows.
 */
@Composable
private fun previewFocus(
    uiState: MainUiState,
    config: ClockHeaderConfig,
    size: DpSize,
    hasFreeHeight: Boolean
): ClockTextSpan? {
    val resolved = resolveClockConfig(config, uiState, AureoleDS.colors)
    val textWidth = rememberClockTextWidthDp(resolved, size, hasFreeHeight)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    if (uiState.isClockBackgroundEnabled) return null
    return clockTextSpan(
        cardWidthDp = size.width.value,
        sidePaddingDp = AureoleDS.dimens.large.value,
        textWidthDp = textWidth,
        alignment = resolved.alignment,
        isRtl = isRtl
    )
}

@AureolePreview
@Composable
private fun EditClockBottomSheetContentPreview() {
    val dummyActions = HomeScreenActions(
        onWidgetRowHeightChanged = {},
        onAppClick = {},
        onExpandNotificationShade = {},
        onFolderIntent = {},
        onSetAddAppToFolderDialogVisible = {},
        onSetRenameFolderDialogVisible = {},
        onSearchQueryChanged = {},
        onSettingsClick = {},
        onAllAppsDrawerClose = {},
        onAllAppsDrawerOpen = {}
    )
    AureoleLauncherTheme {
        EditClockBottomSheet(
            uiState = MainUiState(),
            actions = dummyActions,
            onDismissRequest = {}
        )
    }
}
