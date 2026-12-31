package dev.mnascimentos.aureole.feature.home.components.widgets

import android.appwidget.AppWidgetHost
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.homeAppearanceState
import dev.mnascimentos.aureole.composable.homeWidgetsState
import dev.mnascimentos.aureole.composable.widgets.AddWidgetButton
import dev.mnascimentos.aureole.composable.widgets.WidgetPlaceholder
import dev.mnascimentos.aureole.composable.widgets.WidgetPositionIndicatorBar
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.LocalAnimatedVisibilityScope
import dev.mnascimentos.aureole.core.designsystem.utils.LocalSharedTransitionScope
import dev.mnascimentos.aureole.feature.home.components.common.homeHold
import dev.mnascimentos.aureole.feature.home.components.common.rememberHomeHold
import dev.mnascimentos.aureole.feature.home.components.widgets.model.PagerContentParams
import dev.mnascimentos.aureole.feature.home.components.widgets.model.StackedWidgetConfig
import dev.mnascimentos.aureole.feature.home.components.widgets.model.StackedWidgetPagerParams
import dev.mnascimentos.aureole.feature.home.components.widgets.model.getWidgetIdsForStack
import dev.mnascimentos.aureole.feature.home.components.widgets.model.isWidgetDotsEnabled
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState

@Composable
fun StackedWidgetSection(
    config: StackedWidgetConfig,
    modifier: Modifier = Modifier,
    appWidgetHost: AppWidgetHost? = null,
    stackId: String = "top_widgets"
) {
    val uiState = LocalHomeUiState.current
    val widgetsState = homeWidgetsState()
    val widgetIds = widgetsState.getWidgetIdsForStack(stackId)
    val pageCount = widgetIds.size
    val pagerState = rememberPagerState(pageCount = { pageCount })

    val showDotsForStack = widgetsState.isWidgetDotsEnabled(stackId, uiState.isLandscape)

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        // In landscape the group is tall and wide: the stack sits at the top instead of floating mid-height.
        verticalArrangement = if (uiState.isLandscape) Arrangement.Top else Arrangement.Center
    ) {
        StackedWidgetPagerContent(
            pagerParams = StackedWidgetPagerParams(
                config = config,
                widgetIds = widgetIds,
                appWidgetHost = appWidgetHost,
                stackId = stackId,
                params = PagerContentParams(
                    pageCount = pageCount,
                    pagerState = pagerState,
                    hasFillMaxSize = true
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        if (pageCount >= 1 && showDotsForStack) {
            WidgetPositionIndicatorBar(
                pageCount = pageCount,
                currentPage = pagerState.currentPage
            )
        }
    }
}

@Composable
private fun StackedWidgetPagerContent(
    pagerParams: StackedWidgetPagerParams,
    modifier: Modifier = Modifier
) {
    val appearance = homeAppearanceState()
    val config = pagerParams.config
    val widgetIds = pagerParams.widgetIds
    val appWidgetHost = pagerParams.appWidgetHost
    val stackId = pagerParams.stackId
    val params = pagerParams.params

    val uiState = LocalHomeUiState.current
    val actions = LocalHomeActions.current
    val pageCount = params.pageCount

    if (pageCount > 0) {
        HorizontalPager(
            state = params.pagerState,
            modifier = modifier
        ) { page ->
            if (uiState.isMiniature) {
                // The view of a widget can only be in one place: the miniature shows a box in its place.
                WidgetPlaceholder(modifier = Modifier.fillMaxSize())
            } else {
                WidgetHostItem(
                    widgetId = widgetIds[page],
                    stackId = stackId,
                    appWidgetHost = appWidgetHost,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    } else {
        AddWidgetButton(
            onClick = { actions.onAddWidgetClick(stackId) },
            modifier = modifier.heightIn(min = config.currentHeightDp),
            hazeState = config.hazeState,
            isHazeEnabled = appearance.isHazeEnabled,
            hazeOpacity = appearance.hazeOpacity
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun WidgetHostItem(
    widgetId: Int,
    stackId: String,
    modifier: Modifier = Modifier,
    appWidgetHost: AppWidgetHost? = null
) {
    val actions = LocalHomeActions.current
    val widgetHold = rememberHomeHold(
        onMenu = { actions.onOpenWidgetStackBottomSheet(widgetId, stackId) },
        cornerRadius = AureoleDS.dimens.radiusLarge
    )

    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current

    val sharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "widget_$widgetId"),
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            // The widget's view takes the touches, so the hold listens first (Initial pass); same hold as every
            // component, with no early long press.
            .homeHold(
                widgetHold,
                customizeLabel = stringResource(R.string.home_menu_customize_home),
                pass = PointerEventPass.Initial,
                showsPress = false
            )
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusLarge))
            .then(sharedModifier)
    ) {
        SizedWidgetView(
            widgetId = widgetId,
            appWidgetHost = appWidgetHost,
            viewModifier = Modifier.nestedScroll(rememberNestedScrollInteropConnection())
        )
    }
}

private const val PREVIEW_HEIGHT_PX = 400f

@AureolePreview
@Composable
private fun StackedWidgetSectionPreview() {
    val context = LocalContext.current
    val mockUiState = MainUiState()

    AureoleLauncherTheme {
        CompositionLocalProvider(
            LocalHomeUiState provides mockUiState,
            LocalLeftHanded provides SystemUiState().isLeftHandedMode
        ) {
            StackedWidgetSection(
                config = StackedWidgetConfig(
                    topWidgetIds = emptyList(),
                    currentHeightDp = 160.dp,
                    currentHeightPx = PREVIEW_HEIGHT_PX
                ),
                appWidgetHost = remember { AppWidgetHost(context, WidgetRepository.APPWIDGET_HOST_ID) }
            )
        }
    }
}
