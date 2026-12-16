package dev.mnascimentos.aureole.feature.home.model

import android.appwidget.AppWidgetHost
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.feature.home.components.favorites.model.FavoritesListConfig
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.ScrubberDimensions
import dev.mnascimentos.aureole.feature.home.components.widgets.model.StackedWidgetConfig
import kotlinx.coroutines.CoroutineScope

data class HomeDragParams(
    val isLeftHandedMode: Boolean,
    val isAlphabetScrubberDisabled: Boolean = false,
    val screenHeightPx: Float,
    val screenWidthPx: Float,
    val isAllAppsDrawerOpen: Boolean,
    val density: Density,
    /** Space under the letters of the alphabet, the same the scrubber is laid out with. */
    val scrubberBottomPadding: Dp = ScrubberDimensions.PaddingBottom,
    val onAllAppsDrawerOpen: () -> Unit,
    val onExpandNotificationShade: () -> Unit,
    /** The swipe down may open the shade now (toggle on, nothing in front, not editing): see `SwipeDownConditions`. */
    val isSwipeDownEnabled: Boolean = true,
    /** Settings › Behavior "Swipe up for all apps": off leaves an upward swipe to the home. */
    val isSwipeUpEnabled: Boolean = true,
    /** Opens the apps list from the alphabet edge (the edge scrub), so it slides in from that side. */
    val onAllAppsDrawerOpenFromEdge: () -> Unit = onAllAppsDrawerOpen,
    /** Y of the finger inside the letters column while an edge scrub runs; -1 when it ends. */
    val onExternalTouchYChange: (Float) -> Unit,
    /** An edge scrub started (true) or ended (false): the home keeps this modifier on while it runs. */
    val onEdgeScrubChange: (Boolean) -> Unit = {},
    /** The swipe up pulls the drawer with the finger; null opens it at once, as a nested scroll does. */
    val drawerDrag: DrawerDragCallbacks? = null
)

data class ScrubberOverlayConfig(
    val uiState: MainUiState,
    /**
     * Y of the finger the home hands over, -1 for none. A read, not a value: only the alphabet follows the finger,
     * the home and the apps list are not composed again on every move.
     */
    val externalTouchY: () -> Float,
    val listState: LazyListState,
    val coroutineScope: CoroutineScope,
    val actions: HomeScreenActions,
    val onExternalTouchYReset: () -> Unit,
    /** The letter under the finger changed; null when the finger leaves the alphabet. */
    val onScrubLetterChange: (Char?) -> Unit = {},
)

data class HomeOverlaysConfig(
    val uiState: MainUiState,
    val actions: HomeScreenActions,
    val listState: LazyListState,
    val hazeState: HazeState,
    val externalTouchY: () -> Float,
    val coroutineScope: CoroutineScope,
    val screenHeightPx: Float,
    val appWidgetHost: AppWidgetHost? = null,
    val onExternalTouchYReset: () -> Unit,
    val drawerDrag: DrawerDragState? = null
)

data class HomeScreenBodyConfig(
    val uiState: MainUiState,
    val actions: HomeScreenActions,
    val appWidgetHost: AppWidgetHost? = null,
    val currentHeightPx: Float,
    val favListState: LazyListState,
    val listState: LazyListState,
    val hazeState: HazeState,
    val externalTouchY: () -> Float,
    val coroutineScope: CoroutineScope,
    val screenHeightPx: Float,
    val onExternalTouchYReset: () -> Unit,
    val drawerDrag: DrawerDragState? = null
)

data class AppsDrawerOverlayConfig(
    val isAllAppsDrawerOpen: Boolean,
    val openSource: AllAppsOpenSource,
    val isLeftHandedMode: Boolean,
    val listState: LazyListState,
    val hazeState: HazeState,
    val onClose: () -> Unit,
    val drawerDrag: DrawerDragState? = null,
    /**
     * Letter under the finger on the alphabet: the list shows only its apps; null shows them all. Read while
     * drawing, so a new letter redraws the entries without composing the list again.
     */
    val scrubLetter: () -> Char? = { null }
)

data class GridItemContentParams(
    val item: LauncherItemState,
    val favConfig: FavoritesListConfig,
    val appWidgetHost: AppWidgetHost?,
    val stackedWidgetConfig: StackedWidgetConfig,
    val hazeState: HazeState?,
    val isInScrollView: Boolean = false,
    /** In a group that scrolls sideways: the apps list is one page wide and scrolls on its own (RF-C7). */
    val isInHorizontalGroup: Boolean = false
)

data class VerticalScrollViewContentParams(
    val item: LauncherItemState,
    val favConfig: FavoritesListConfig,
    val appWidgetHost: AppWidgetHost?,
    val stackedWidgetConfig: StackedWidgetConfig,
    val hazeState: HazeState?,
    val scrollState: ScrollState
)

data class ScrollViewContentParams(
    val item: LauncherItemState,
    val favConfig: FavoritesListConfig,
    val appWidgetHost: AppWidgetHost?,
    val stackedWidgetConfig: StackedWidgetConfig,
    val hazeState: HazeState?,
    val scrollState: ScrollState? = null
)

data class ScrollViewChildItemParams(
    val parentId: String,
    val childItem: LauncherItemState,
    val favConfig: FavoritesListConfig,
    val appWidgetHost: AppWidgetHost?,
    val stackedWidgetConfig: StackedWidgetConfig,
    val hazeState: HazeState?,
    val isVertical: Boolean,
    /** Width of the group: what one page of the apps list takes in a group that scrolls sideways. */
    val pageWidth: Dp = Dp.Unspecified
)
