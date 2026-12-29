package dev.mnascimentos.aureole.feature.home.components.containers.folder

import android.appwidget.AppWidgetHost
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.widgets.WidgetPlaceholder
import dev.mnascimentos.aureole.composable.widgets.WidgetPositionIndicatorBar
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.containers.folder.extensions.loadFolderWidgetHeightsDp
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.OpenedFolderWidgetsParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.folderCarouselHeightDp
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.showsFolderCarouselDots
import dev.mnascimentos.aureole.feature.home.components.widgets.SizedWidgetView

/**
 * The widgets of [folder] as the opened folder shows them, or null when it has none. Without [appWidgetHost]
 * (previews, screenshots) the providers are not asked for their height.
 */
@Composable
fun rememberOpenedFolderWidgets(folder: AppFolder, appWidgetHost: AppWidgetHost?): OpenedFolderWidgetsParams? {
    val context = LocalContext.current
    return remember(folder.widgetIds, appWidgetHost, context) {
        if (folder.widgetIds.isEmpty()) {
            null
        } else {
            OpenedFolderWidgetsParams(
                widgetIds = folder.widgetIds,
                appWidgetHost = appWidgetHost,
                heightDp = folderCarouselHeightDp(providerHeightsDp(context, folder.widgetIds, appWidgetHost))
            )
        }
    }
}

private fun providerHeightsDp(
    context: android.content.Context,
    widgetIds: List<Int>,
    host: AppWidgetHost?
): List<Float> =
    if (host != null) loadFolderWidgetHeightsDp(context, widgetIds) else emptyList()

/**
 * The folder's widgets on top of its apps, one at a time at the tallest provider's height. With 2 or more widgets
 * it swipes sideways and shows the dots [dotsGap] below; with one it stands still, without dots.
 */
@Composable
fun OpenedFolderWidgetCarousel(
    params: OpenedFolderWidgetsParams,
    modifier: Modifier = Modifier,
    dotsGap: Dp = AureoleDS.dimens.medium
) {
    val pageCount = params.widgetIds.size
    val hasDots = showsFolderCarouselDots(pageCount)
    val pagerState = rememberPagerState(pageCount = { pageCount })
    val isMiniature = LocalHomeUiState.current.isMiniature

    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = hasDots,
            pageSpacing = AureoleDS.dimens.medium,
            modifier = Modifier
                .fillMaxWidth()
                .height(params.heightDp.dp)
        ) { page ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(AureoleDS.dimens.radiusLarge))
            ) {
                if (isMiniature || params.appWidgetHost == null) {
                    // The view of a widget can only be in one place: the miniature (and a preview, with no host)
                    // shows a box in its place.
                    WidgetPlaceholder(modifier = Modifier.fillMaxSize())
                } else {
                    SizedWidgetView(
                        widgetId = params.widgetIds[page],
                        appWidgetHost = params.appWidgetHost,
                        viewModifier = Modifier.nestedScroll(rememberNestedScrollInteropConnection())
                    )
                }
            }
        }
        if (hasDots) {
            // The bar keeps 4 dp above its dots: they sit [dotsGap] below the widget.
            Spacer(modifier = Modifier.height(dotsGap - AureoleDS.dimens.xxSmall))
            WidgetPositionIndicatorBar(pageCount = pageCount, currentPage = pagerState.currentPage)
        }
    }
}

@AureolePreview
@Composable
private fun OpenedFolderWidgetCarouselPreview() {
    AureoleLauncherTheme {
        OpenedFolderWidgetCarousel(
            params = OpenedFolderWidgetsParams(widgetIds = listOf(1, 2), appWidgetHost = null, heightDp = 120f)
        )
    }
}
