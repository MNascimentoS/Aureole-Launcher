package dev.mnascimentos.aureole.feature.home.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.feature.home.components.common.homeEmptyHold
import dev.mnascimentos.aureole.feature.home.components.common.rememberHomeHoldController
import dev.mnascimentos.aureole.feature.home.model.HomeEdgeLayout
import dev.mnascimentos.aureole.feature.home.model.HomeEdgePadding
import dev.mnascimentos.aureole.feature.home.model.HomeEdgeSizes
import dev.mnascimentos.aureole.feature.home.model.HomeSide
import dev.mnascimentos.aureole.feature.home.model.HomeSideZone
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.cameraSide
import dev.mnascimentos.aureole.feature.home.model.homeEdgeLayout

const val HOME_TOP_GRAB_ZONE_TAG = "home_top_grab_zone"
const val HOME_SIDE_GRAB_ZONE_TAG = "home_side_grab_zone"

/**
 * Empty strips of the home with the same hold as any other empty spot (customize-screen-refactor D-35): the waves,
 * then the Customize. Without the home's shared hold it keeps one of its own, with [onCustomize]. Portrait: the strip
 * over the status bar and the empty top margin. Landscape ([sideZone] given, `clock-round-13` RF-02, D-03 A): the top
 * strip covers only the status bar and the small gap, and a vertical strip as wide as [sideZone] runs down the camera
 * side, below it. Only holds are handled, so swipes (notifications) and the edge back gesture pass through. Inactive
 * in edit mode.
 */
@Composable
fun HomeTopGrabZone(
    enabled: Boolean,
    onCustomize: () -> Unit,
    modifier: Modifier = Modifier,
    sideZone: HomeSideZone? = null
) {
    if (!enabled) return
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topHeight = statusBarHeight +
        if (sideZone == null) AureoleDS.dimens.homeTopGrabZone else AureoleDS.dimens.xSmall
    val controller = LocalHomeActions.current.holdController
        ?: rememberHomeHoldController(onCustomize = onCustomize, isTutorial = false)
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(topHeight)
                .testTag(HOME_TOP_GRAB_ZONE_TAG)
                .homeEmptyHold(controller)
        )
        if (sideZone != null) {
            val alignment = if (sideZone.side == HomeSide.Left) Alignment.TopStart else Alignment.TopEnd
            Box(
                modifier = Modifier
                    .align(alignment)
                    .padding(top = topHeight)
                    .width(sideZone.width)
                    .fillMaxHeight()
                    .testTag(HOME_SIDE_GRAB_ZONE_TAG)
                    .homeEmptyHold(controller)
            )
        }
    }
}

/** The grid padding of [edges] on each physical edge, plus [bottom] (`clock-round-13` RF-01). */
fun Modifier.homeGridPadding(edges: HomeEdgePadding, bottom: Dp): Modifier =
    absolutePadding(left = edges.left, right = edges.right).padding(top = edges.top, bottom = bottom)

/** The home edges for the current orientation and camera side (`clock-round-13` RF-01, D-04 B). */
@Composable
fun homeEdges(isLandscape: Boolean): HomeEdgeLayout {
    val (side, sizes) = homeEdgeSizes()
    return homeEdgeLayout(isLandscape, side, sizes)
}

/** Camera side and its cutout inset, from the display cutout insets (`clock-round-13` D-04 B). */
@Composable
private fun homeEdgeSizes(): Pair<HomeSide, HomeEdgeSizes> {
    val density = LocalDensity.current
    val cutout = WindowInsets.displayCutout
    val left = cutout.getLeft(density, LayoutDirection.Ltr)
    val right = cutout.getRight(density, LayoutDirection.Ltr)
    val side = cameraSide(left.toFloat(), right.toFloat())
    val cameraCutout = with(density) { (if (side == HomeSide.Left) left else right).toDp() }
    val sizes = HomeEdgeSizes(
        grabZone = AureoleDS.dimens.homeTopGrabZone,
        sideZone = AureoleDS.dimens.homeSideGrabZone,
        gap = AureoleDS.dimens.xSmall,
        cameraCutout = cameraCutout
    )
    return side to sizes
}
