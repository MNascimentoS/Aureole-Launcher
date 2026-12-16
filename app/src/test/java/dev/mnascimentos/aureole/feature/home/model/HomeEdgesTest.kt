package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeEdgesTest {

    private val sizes = HomeEdgeSizes(grabZone = 40.dp, sideZone = 64.dp, gap = 8.dp, cameraCutout = 0.dp)

    @Test
    fun `when the cutout is on the left, should pick the left side`() {
        assertEquals(HomeSide.Left, cameraSide(cutoutLeft = 80f, cutoutRight = 0f))
    }

    @Test
    fun `when the cutout is on the right, should pick the right side`() {
        assertEquals(HomeSide.Right, cameraSide(cutoutLeft = 0f, cutoutRight = 80f))
    }

    @Test
    fun `when there is no cutout, should stay on the left`() {
        assertEquals(HomeSide.Left, cameraSide(cutoutLeft = 0f, cutoutRight = 0f))
    }

    @Test
    fun `when in portrait, should keep the top space and the small sides`() {
        val padding = homeEdgePadding(isLandscape = false, side = HomeSide.Right, sizes = sizes)

        assertEquals(HomeEdgePadding(top = 40.dp, left = 8.dp, right = 8.dp), padding)
    }

    @Test
    fun `when in landscape, should leave 64 dp on the camera side (clock-round-13 D-02 B)`() {
        assertEquals(
            HomeEdgePadding(top = 8.dp, left = 64.dp, right = 8.dp),
            homeEdgePadding(isLandscape = true, side = HomeSide.Left, sizes = sizes)
        )
        assertEquals(
            HomeEdgePadding(top = 8.dp, left = 8.dp, right = 64.dp),
            homeEdgePadding(isLandscape = true, side = HomeSide.Right, sizes = sizes)
        )
    }

    @Test
    fun `when the cutout is wider than the zone, should use the cutout instead of adding them`() {
        val wide = sizes.copy(cameraCutout = 72.dp)

        assertEquals(72.dp, homeSideZone(HomeSide.Left, wide).width)
        assertEquals(64.dp, homeSideZone(HomeSide.Left, sizes.copy(cameraCutout = 24.dp)).width)
    }

    @Test
    fun `the side strip exists only in landscape`() {
        assertEquals(null, homeEdgeLayout(isLandscape = false, side = HomeSide.Left, sizes = sizes).sideZone)
        assertEquals(
            HomeSideZone(HomeSide.Right, 64.dp),
            homeEdgeLayout(isLandscape = true, side = HomeSide.Right, sizes = sizes).sideZone
        )
    }

    @Test
    fun `for the miniature, landscape has the small gap on both sides and no side strip`() {
        val edges = homeEdgeLayout(isLandscape = true, side = HomeSide.Left, sizes = sizes).forMiniature()

        assertEquals(HomeEdgePadding(top = 8.dp, left = 8.dp, right = 8.dp), edges.padding)
        assertEquals(null, edges.sideZone)
    }

    @Test
    fun `for the miniature, portrait has no empty space on top`() {
        val edges = homeEdgeLayout(isLandscape = false, side = HomeSide.Left, sizes = sizes).forMiniature()

        assertEquals(HomeEdgePadding(top = 8.dp, left = 8.dp, right = 8.dp), edges.padding)
    }
}
