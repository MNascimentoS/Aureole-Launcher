package dev.mnascimentos.aureole.feature.home.components.content

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.toSize
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.feature.home.components.clock.ClockContainer
import dev.mnascimentos.aureole.feature.home.components.containers.Container
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.containers.model.containerConfigFor
import dev.mnascimentos.aureole.feature.home.components.content.model.ScrollViewContainerParams
import dev.mnascimentos.aureole.feature.home.components.favorites.AppsList
import dev.mnascimentos.aureole.feature.home.components.favorites.model.FavoritesListOptions
import dev.mnascimentos.aureole.feature.home.components.quickbutton.GridQuickButtonContent
import dev.mnascimentos.aureole.feature.home.components.widgets.StackedWidgetSection
import dev.mnascimentos.aureole.feature.home.model.GridItemContentParams
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState

private const val DEFAULT_WIDGET_MAX_HEIGHT = 360

/** The clock [item] of the grid, drawn with the config saved for its id. */
@Composable
fun GridClockContent(
    item: LauncherItemState,
    hazeState: HazeState?,
    uiState: MainUiState,
    modifier: Modifier = Modifier
) {
    ClockContainer(
        modifier = modifier.fillMaxSize(),
        clockId = item.id.takeIf { it.isNotBlank() },
        hazeState = hazeState,
        uiState = uiState
    )
}

/** The apps list [GridItemContentParams.item]: its favorites and, with its toggle on, all the other apps. */
@Composable
fun GridAppsListContent(
    params: GridItemContentParams,
    modifier: Modifier = Modifier
) {
    // In a group the list has no scroll of its own (the group scrolls); sideways it is one page with its own.
    val isInScrollView = params.isInScrollView && !params.isInHorizontalGroup
    val listModifier = if (isInScrollView) Modifier.fillMaxWidth() else Modifier.fillMaxSize()
    val groupConfig = params.favConfig.copy(state = rememberLazyListState(), hazeState = null)
    Box(modifier = modifier.then(listModifier)) {
        AppsList(
            config = if (params.isInScrollView) groupConfig else params.favConfig,
            appWidgetHost = params.appWidgetHost,
            options = FavoritesListOptions(
                containerId = params.item.id,
                showHeadersAndWidgets = false,
                isInsideScrollView = isInScrollView,
                showAllApps = params.item.isShowingAllApps,
                showLabels = params.item.isShowingLabels
            ),
            modifier = listModifier
        )
    }
}

@Composable
fun GridContainerContent(
    item: LauncherItemState,
    hazeState: HazeState?,
    uiState: MainUiState,
    modifier: Modifier = Modifier,
    isInScrollView: Boolean = false
) {
    val actions = LocalHomeActions.current
    val containerConfig = uiState.containerConfigFor(item, if (isInScrollView) null else hazeState)
    val density = LocalDensity.current
    // The editor preview draws this group at the size it has here (grupo-apps-pastas RF-B3).
    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { size -> actions.onContainerMeasured(item.id, with(density) { size.toSize().toDpSize() }) },
        contentAlignment = Alignment.Center
    ) {
        Container(
            config = containerConfig,
            onFolderClick = { folder, topYPx ->
                if (uiState.openedFolderId == folder.id) {
                    actions.onFolderIntent(FolderViewIntent.CloseFolder)
                } else {
                    actions.onFolderIntent(FolderViewIntent.OpenFolder(folder.id, topYPx))
                }
            }
        )
    }
}

@Composable
fun GridWidgetListContent(
    params: GridItemContentParams,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        StackedWidgetSection(
            config = if (params.isInScrollView) {
                params.stackedWidgetConfig.copy(
                    hazeState = null
                )
            } else {
                params.stackedWidgetConfig
            },
            appWidgetHost = params.appWidgetHost,
            stackId = params.item.id
        )
    }
}

@Composable
fun GridItemContent(params: GridItemContentParams) {
    val item = params.item
    val uiState = LocalHomeUiState.current
    val actions = LocalHomeActions.current
    when (item.safeType) {
        LauncherItemType.CLOCK -> GridClockContent(item, params.hazeState, uiState)
        // A saved all apps list is migrated on load; the branch only keeps the when exhaustive.
        LauncherItemType.APPS_LIST, LauncherItemType.ALL_APPS_LIST -> GridAppsListContent(params)
        LauncherItemType.SHORTCUTS_CONTAINER -> GridContainerContent(
            item,
            params.hazeState,
            uiState,
            isInScrollView = params.isInScrollView
        )
        // A saved single widget is migrated on load; the branch only keeps the when exhaustive (widgets-refactor RF-03).
        LauncherItemType.WIDGET_LIST, LauncherItemType.SINGLE_APP_WIDGET -> GridWidgetListContent(params)
        LauncherItemType.QUICK_BUTTON -> GridQuickButtonContent(item, actions)
        LauncherItemType.SCROLL_VIEW -> ScrollViewContainerContent(
            ScrollViewContainerParams(
                item = item,
                favConfig = params.favConfig,
                appWidgetHost = params.appWidgetHost,
                stackedWidgetConfig = params.stackedWidgetConfig,
                hazeState = params.hazeState
            )
        )
    }
}
