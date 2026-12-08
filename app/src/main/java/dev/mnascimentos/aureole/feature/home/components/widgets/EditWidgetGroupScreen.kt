package dev.mnascimentos.aureole.feature.home.components.widgets

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.menu.AureoleMenuRow
import dev.mnascimentos.aureole.composable.menu.AureoleSwitchRow
import dev.mnascimentos.aureole.composable.menu.model.MenuRowParams
import dev.mnascimentos.aureole.composable.menu.model.SwitchRowParams
import dev.mnascimentos.aureole.composable.preview.AureolePreviewFrame
import dev.mnascimentos.aureole.composable.showsHomeSheetLogo
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.designsystem.components.AureoleEditOverlay
import dev.mnascimentos.aureole.core.designsystem.icons.Dots
import dev.mnascimentos.aureole.core.designsystem.icons.Layout
import dev.mnascimentos.aureole.core.designsystem.icons.Settings
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.reportsSheetScroll
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetCarouselParams
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetGroupActions
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetGroupParams
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetSheetParams
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetFit
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetStackDraft
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetStepTarget
import kotlinx.coroutines.delay

private const val ANIMATION_DURATION_MS = 300

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditWidgetGroupScreen(
    params: EditWidgetGroupParams,
    actions: EditWidgetGroupActions,
    modifier: Modifier = Modifier
) {
    var isVisible by remember { mutableStateOf(true) }
    var resizesOnHome by remember { mutableStateOf(false) }
    val draft = remember { WidgetStackDraft(params.widgets) }
    var syncedWidgets by remember { mutableStateOf(params.widgets) }
    if (syncedWidgets != params.widgets) {
        syncedWidgets = params.widgets
        draft.sync(params.widgets)
    }
    val scrollState = rememberScrollState()
    val isLeftHanded = LocalHomeUiState.current.isLeftHandedMode
    val haptics = LocalHapticFeedback.current
    // One step of a widget, from the ‹ › of the card, the "Move" row or TalkBack: saved and undoable (RF-05).
    val step: (Int, Boolean) -> Unit = { id, towardsStart ->
        widgetStepTarget(draft.widgets, id, towardsStart)?.let { target ->
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            draft.moveTo(id, target)
            actions.onReorderWidgets(draft.widgets)
        }
    }

    if (!isVisible) {
        LaunchedEffect(isVisible) {
            delay(ANIMATION_DURATION_MS.toLong())
            if (resizesOnHome) actions.onResizeOnHome() else actions.onDismissRequest()
        }
    }

    AureoleEditOverlay(
        onDismissRequest = { isVisible = false },
        modifier = modifier,
        params = AureoleEditOverlayParams(
            config = AureoleEditOverlayConfig(
                title = stringResource(R.string.home_widget_stack_title),
                hazeState = params.hazeState,
                onSettingsClick = actions.onSettingsClick,
                showHeaderAction = showsHomeSheetLogo(),
                isLeftHanded = isLeftHanded
            ),
            previewContent = {
                AureolePreviewFrame { StackPreview(params, actions, draft, scrollState, step) }
            },
            bottomBarContent = null,
            sheetContent = {
                EditWidgetGroupSheetContent(
                    params = EditWidgetSheetParams(
                        widgets = draft.widgets,
                        selected = draft.selected,
                        isIndicatorEnabled = params.isIndicatorEnabled,
                        selectedFit = draft.selected?.let { params.fits[it] } ?: WidgetFit.DEFAULT
                    ),
                    onToggleIndicator = actions.onToggleIndicator,
                    onStep = step,
                    onFitChange = actions.onFitChange,
                    onReconfigure = actions.onReconfigure,
                    onResizeOnHome = {
                        resizesOnHome = true
                        isVisible = false
                    }
                )
            }
        )
    )
}

/** The carousel of the stack, wired to the [draft]. */
@Composable
private fun StackPreview(
    params: EditWidgetGroupParams,
    actions: EditWidgetGroupActions,
    draft: WidgetStackDraft,
    scrollState: ScrollState,
    onStep: (Int, Boolean) -> Unit
) {
    EditWidgetGroupCarousel(
        params = EditWidgetCarouselParams(
            currentWidgets = draft.widgets,
            appWidgetHost = params.appWidgetHost,
            scrollState = scrollState,
            isIndicatorEnabled = params.isIndicatorEnabled,
            onRemoveWidget = { widgetId ->
                draft.remove(widgetId)
                actions.onRemoveWidget(widgetId)
            },
            onAddWidgetClick = actions.onAddWidgetClick,
            selectedWidgetId = draft.selected,
            revealToken = draft.revealToken,
            onSelectWidget = draft::select,
            onMoveWidget = draft::drag,
            onMoveEnd = { if (draft.widgets != params.widgets) actions.onReorderWidgets(draft.widgets) },
            onStepWidget = onStep,
            fits = params.fits
        )
    )
}

/** "Resize on home", the move row of the selected widget and the position indicator switch. */
@Composable
private fun EditWidgetGroupSheetContent(
    params: EditWidgetSheetParams,
    onToggleIndicator: () -> Unit,
    onStep: (id: Int, towardsStart: Boolean) -> Unit,
    onFitChange: (Int, WidgetFit) -> Unit,
    onReconfigure: (Int) -> Unit,
    onResizeOnHome: () -> Unit
) {
    // It scrolls inside the sheet now that the selected widget has its fit too (widgets-refactor RF-07).
    val sheetScroll = rememberScrollState()
    Column(
        modifier = Modifier
            .reportsSheetScroll(sheetScroll)
            .verticalScroll(sheetScroll)
            .padding(bottom = AureoleDS.dimens.xLarge)
    ) {
        // The group is resized on the home, in the Layout mode, with its handles shown (RF-06, D-05 C).
        AureoleMenuRow(
            MenuRowParams(
                title = stringResource(R.string.home_widget_resize_on_home),
                onClick = onResizeOnHome,
                icon = { m, c -> AureoleDS.icons.Layout(modifier = m, tint = c) },
                showChevron = true
            )
        )
        params.selected?.let { id ->
            // The row follows the ‹ › of the card: both move the selected widget one step (RF-05, D-04 F).
            WidgetMoveRow(params = widgetMoveParams(params.widgets, id) { start -> onStep(id, start) })
            // How the selected widget sits in its card; each widget keeps its own (RF-07, RF-08, D-06 A).
            WidgetFitSection(selected = params.selectedFit, onSelect = { fit -> onFitChange(id, fit) })
            // Only for a widget whose provider can be configured again (RF-08, D-07 A).
            if (rememberCanReconfigure(id)) {
                AureoleMenuRow(
                    MenuRowParams(
                        title = stringResource(R.string.home_widget_reconfigure),
                        onClick = { onReconfigure(id) },
                        icon = { m, c -> AureoleDS.icons.Settings(modifier = m, tint = c) },
                        showChevron = true
                    )
                )
            }
        }
        AureoleSwitchRow(
            SwitchRowParams(
                title = stringResource(R.string.home_widget_show_indicator),
                checked = params.isIndicatorEnabled,
                onCheckedChange = { onToggleIndicator() },
                icon = { m, c -> AureoleDS.icons.Dots(modifier = m, tint = c) }
            )
        )
    }
}

@AureolePreview
@Composable
private fun EditWidgetGroupScreenPreview() {
    AureoleLauncherTheme {
        EditWidgetGroupScreen(
            params = EditWidgetGroupParams(
                item = LauncherItemState(id = "preview"),
                widgets = listOf(1, 2)
            ),
            actions = EditWidgetGroupActions(
                onToggleIndicator = {},
                onRemoveWidget = {},
                onAddWidgetClick = {},
                onDismissRequest = {}
            )
        )
    }
}
