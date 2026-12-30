package dev.mnascimentos.aureole.feature.home.components.favorites

import android.appwidget.AppWidgetHost
import android.content.ComponentName
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.toSize
import androidx.core.graphics.drawable.toDrawable
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.composable.appitem.AppListSkeletonComponent
import dev.mnascimentos.aureole.composable.appitem.model.AppItemRowActions
import dev.mnascimentos.aureole.composable.appitem.model.AppItemRowConfig
import dev.mnascimentos.aureole.composable.clock.model.ClockHazeConfig
import dev.mnascimentos.aureole.composable.favorites.model.appsListSections
import dev.mnascimentos.aureole.composable.homeAppearanceState
import dev.mnascimentos.aureole.composable.homeClockState
import dev.mnascimentos.aureole.composable.homeGroupsState
import dev.mnascimentos.aureole.composable.homeSystemState
import dev.mnascimentos.aureole.composable.homeWidgetsState
import dev.mnascimentos.aureole.composable.menu.AureoleMenuSectionLabel
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.core.designsystem.utils.fadingEdges
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.appitem.HomeAppItemRow
import dev.mnascimentos.aureole.feature.home.components.clock.HomeClockHeader
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.isClockBackgroundEnabled
import dev.mnascimentos.aureole.feature.home.components.common.homeHoldPress
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.favoritesOf
import dev.mnascimentos.aureole.feature.home.components.favorites.extensions.shouldShowLabels
import dev.mnascimentos.aureole.feature.home.components.favorites.model.AppsListParams
import dev.mnascimentos.aureole.feature.home.components.favorites.model.FavoritesListConfig
import dev.mnascimentos.aureole.feature.home.components.favorites.model.FavoritesListOptions
import dev.mnascimentos.aureole.feature.home.components.favorites.model.FavoritesPreviewMetrics
import dev.mnascimentos.aureole.feature.home.components.favorites.model.ScrollableAppsListParams
import dev.mnascimentos.aureole.feature.home.components.favorites.model.shouldScrollToFavorites
import dev.mnascimentos.aureole.feature.home.components.widgets.StackedWidgetSection
import dev.mnascimentos.aureole.feature.home.components.widgets.model.StackedWidgetConfig
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.isAppsLoading
import dev.mnascimentos.aureole.feature.home.model.launchAppShortcut

private const val PREVIEW_LIST_ID = "preview_list"

/**
 * The apps list of the home: the list's favorites on top and, when it shows all apps, every other app below
 * them, under the "Favorites" and "All apps" labels. Showing only favorites, it has no labels, and with none it
 * shows the hint that opens the favorites picker. Every row favorites or unfavorites the app in this list.
 */
@Composable
fun AppsList(
    config: FavoritesListConfig,
    modifier: Modifier = Modifier,
    appWidgetHost: AppWidgetHost? = null,
    options: FavoritesListOptions = FavoritesListOptions()
) {
    val groups = homeGroupsState()
    val uiState = LocalHomeUiState.current
    val actions = LocalHomeActions.current
    val containerId = options.containerId
    val favorites = remember(containerId, groups.containerFavorites, groups.favoriteAppPackages) {
        groups.favoritesOf(containerId)
    }
    // The whole list, also inside a group: the group scrolls, not the list.
    val sections = remember(favorites, uiState.apps, options.showAllApps) {
        appsListSections(uiState.apps, favorites, options.showAllApps)
    }
    val list = AppsListParams(
        sections = sections,
        actions = actions,
        containerId = containerId,
        isLeftHandedMode = homeSystemState().isLeftHandedMode,
        hasLabels = shouldShowLabels(options.showAllApps, options.showLabels)
    )
    when {
        options.showAllApps && uiState.isAppsLoading ->
            AppListSkeletonComponent(modifier = modifier.padding(AureoleDS.dimens.small))
        options.isInsideScrollView -> NonScrollableAppsList(list = list, modifier = modifier)
        else -> ScrollableAppsList(
            ScrollableAppsListParams(
                config = config,
                uiState = uiState,
                list = list,
                appWidgetHost = appWidgetHost,
                showHeadersAndWidgets = options.showHeadersAndWidgets,
                modifier = modifier
            )
        )
    }
}

@Composable
private fun ScrollableAppsList(params: ScrollableAppsListParams) {
    val appearance = homeAppearanceState()
    val config = params.config
    val uiState = params.uiState
    val actions = params.list.actions
    ScrollToTopOnNewFavorites(config.state, params.list.sections.favorites.size, uiState.onboarding.stage)
    val widgetsState = homeWidgetsState()

    LazyColumn(
        state = config.state,
        modifier = params.modifier
            .fillMaxHeight()
            .fadingEdges(config.state),
        contentPadding = PaddingValues(vertical = AureoleDS.dimens.small)
    ) {
        if (params.showHeadersAndWidgets) {
            item(key = "clock_header") {
                val density = LocalDensity.current
                HomeClockHeader(
                    // The editor preview draws the header clock at the size it has here.
                    modifier = Modifier.onSizeChanged { size ->
                        actions.onClockMeasured(null, with(density) { size.toSize().toDpSize() })
                    },
                    hazeConfig = ClockHazeConfig(
                        hazeState = config.hazeState,
                        isHazeEnabled = appearance.isHazeEnabled,
                        hazeOpacity = appearance.hazeOpacity,
                        isBackgroundEnabled = homeClockState().isClockBackgroundEnabled
                    ),
                    onLongClick = { actions.onOpenEditClockBottomSheet(null) }
                )
            }

            if (widgetsState.isWidgetRowEnabled) {
                item(key = "stacked_widget_section") {
                    StackedWidgetSection(
                        config = StackedWidgetConfig(
                            topWidgetIds = widgetsState.topWidgetIds,
                            currentHeightDp = config.currentHeightDp,
                            currentHeightPx = config.currentHeightPx,
                            hazeState = config.hazeState,
                        ),
                        appWidgetHost = params.appWidgetHost
                    )
                }
            }
        }

        appsListItems(params.list)
    }
}

/** Onboarding: new favorites show from the top of the list instead of the list staying on "All apps". */
@Composable
private fun ScrollToTopOnNewFavorites(listState: LazyListState, favoriteCount: Int, stage: OnboardingStage) {
    var previousCount by remember { mutableIntStateOf(favoriteCount) }
    LaunchedEffect(favoriteCount) {
        if (shouldScrollToFavorites(previousCount, favoriteCount, stage)) listState.scrollToItem(0)
        previousCount = favoriteCount
    }
}

private fun LazyListScope.appsListItems(list: AppsListParams) {
    val sections = list.sections
    if (!sections.showsAll && sections.isEmpty) {
        item(key = "favorites_empty_hint", contentType = "empty_hint") {
            FavoritesEmptyHint(onClick = { list.actions.onOpenFavoritePicker(list.containerId) })
        }
        return
    }
    if (list.hasLabels && sections.showsAll && sections.favorites.isNotEmpty()) {
        item(key = "section_favorites", contentType = "section_label") {
            AppsListSectionLabel(stringResource(R.string.home_apps_list_section_favorites))
        }
    }
    items(items = sections.favorites, key = { "fav_${it.packageName}" }, contentType = { "app_row" }) { app ->
        AppsListRow(app = app, isFavorite = true, list = list)
    }
    if (list.hasLabels && sections.showsAll) {
        item(key = "section_all", contentType = "section_label") {
            AppsListSectionLabel(stringResource(R.string.home_apps_list_section_all))
        }
    } else if (sections.showsAll && sections.favorites.isNotEmpty() && sections.others.isNotEmpty()) {
        item(key = "section_gap", contentType = "section_gap") { AppsListSectionGap() }
    }
    items(items = sections.others, key = { "all_${it.packageName}" }, contentType = { "app_row" }) { app ->
        AppsListRow(app = app, isFavorite = false, list = list)
    }
}

@Composable
private fun NonScrollableAppsList(list: AppsListParams, modifier: Modifier = Modifier) {
    val sections = list.sections
    Column(modifier = modifier.fillMaxWidth()) {
        if (!sections.showsAll && sections.isEmpty) {
            FavoritesEmptyHint(onClick = { list.actions.onOpenFavoritePicker(list.containerId) })
            return@Column
        }
        if (list.hasLabels && sections.showsAll && sections.favorites.isNotEmpty()) {
            AppsListSectionLabel(stringResource(R.string.home_apps_list_section_favorites))
        }
        sections.favorites.forEach { app -> AppsListRow(app = app, isFavorite = true, list = list) }
        if (list.hasLabels && sections.showsAll) {
            AppsListSectionLabel(stringResource(R.string.home_apps_list_section_all))
        } else if (sections.showsAll && sections.favorites.isNotEmpty() && sections.others.isNotEmpty()) {
            AppsListSectionGap()
        }
        sections.others.forEach { app -> AppsListRow(app = app, isFavorite = false, list = list) }
    }
}

/** A row of the list, the same as the favorites rows were: icon and name, no star. */
@Composable
private fun AppsListRow(app: AppInfo, isFavorite: Boolean, list: AppsListParams) {
    val actions = list.actions
    HomeAppItemRow(
        app = app,
        onClick = { actions.onAppClick(app) },
        config = AppItemRowConfig(
            isFavorite = isFavorite,
            useActionSheet = true,
            isLeftHandedMode = list.isLeftHandedMode
        ),
        actions = AppItemRowActions(
            onToggleFavorite = { actions.onToggleFavoriteWithContainer(it, list.containerId) },
            onEditFavoritesClick = { actions.onOpenFavoritePicker(list.containerId) },
            onAppInfoClick = { actions.onAppInfoClick(it) },
            onUninstallClick = { actions.onUninstallAppClick(it) },
            onShortcutClick = { actions.launchAppShortcut(it) },
            // A row of a list on the home holds like every component; the drawer keeps its long press.
            press = homeHoldPress()
        )
    )
}

/** The space that replaces the labels, so favorites and the other apps stay apart. */
@Composable
private fun AppsListSectionGap() {
    Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
}

@Composable
private fun AppsListSectionLabel(text: String) {
    AureoleMenuSectionLabel(text = text, modifier = Modifier.padding(horizontal = AureoleDS.dimens.medium))
}

@AureolePreview
@Composable
private fun AppsListPreview() {
    val apps = listOf("Camera", "Phone", "Settings").map { label ->
        val packageName = "com.example.${label.lowercase()}"
        AppInfo(
            label = label,
            packageName = packageName,
            componentName = ComponentName(packageName, "MainActivity"),
            icon = 0xFF1B65C0.toInt().toDrawable()
        )
    }
    val uiState = MainUiState(isLoading = false, apps = apps)
    val groups = GroupsUiState(containerFavorites = mapOf(PREVIEW_LIST_ID to listOf(apps[1].packageName)))
    AureoleLauncherTheme {
        ProvideHomeUiState(HomeAreas(uiState, groups = groups)) {
            AppsList(
                config = FavoritesListConfig(
                    currentHeightDp = FavoritesPreviewMetrics.DefaultHeight,
                    currentHeightPx = 400f,
                    state = rememberLazyListState()
                ),
                options = FavoritesListOptions(
                    containerId = PREVIEW_LIST_ID,
                    showHeadersAndWidgets = false,
                    showAllApps = true
                )
            )
        }
    }
}
