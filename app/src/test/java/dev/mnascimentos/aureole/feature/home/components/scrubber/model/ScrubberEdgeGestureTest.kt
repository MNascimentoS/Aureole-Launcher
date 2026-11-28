package dev.mnascimentos.aureole.feature.home.components.scrubber.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScrubberEdgeGestureTest {

    private val slop = 8f

    private fun sample(
        inwardPx: Float = 0f,
        verticalPx: Float = 0f,
        isPressed: Boolean = true,
        isConsumed: Boolean = false
    ) = EdgePressSample(
        isPressed = isPressed,
        inwardPx = inwardPx,
        verticalPx = verticalPx,
        touchSlopPx = slop,
        isConsumed = isConsumed
    )

    @Test
    fun `finger resting within the slop keeps waiting, however long`() {
        assertEquals(EdgePressOutcome.WAITING, edgePressOutcome(sample(inwardPx = 3f, verticalPx = 2f)))
        assertEquals(EdgePressOutcome.WAITING, edgePressOutcome(sample(inwardPx = slop)))
    }

    @Test
    fun `pulling in past the slop starts the scrub`() {
        assertEquals(EdgePressOutcome.SCRUB, edgePressOutcome(sample(inwardPx = slop + 1f)))
    }

    @Test
    fun `pulling in while already going down still starts the scrub`() {
        assertEquals(EdgePressOutcome.SCRUB, edgePressOutcome(sample(inwardPx = slop + 1f, verticalPx = slop * 2f)))
    }

    @Test
    fun `going down or up the edge without coming in is left to the home`() {
        val far = slop * EDGE_VERTICAL_YIELD_SLOPS + 1f
        assertEquals(EdgePressOutcome.YIELD, edgePressOutcome(sample(verticalPx = far)))
        assertEquals(EdgePressOutcome.YIELD, edgePressOutcome(sample(verticalPx = -far)))
        assertEquals(EdgePressOutcome.WAITING, edgePressOutcome(sample(verticalPx = far - 2f)))
    }

    @Test
    fun `moving towards the edge never starts the scrub`() {
        assertEquals(EdgePressOutcome.WAITING, edgePressOutcome(sample(inwardPx = -40f)))
    }

    @Test
    fun `the pull is leftwards from the right edge and rightwards when left handed`() {
        assertEquals(30f, inwardTravelPx(dxPx = -30f, isLeftHanded = false), 0f)
        assertEquals(-30f, inwardTravelPx(dxPx = 30f, isLeftHanded = false), 0f)
        assertEquals(30f, inwardTravelPx(dxPx = 30f, isLeftHanded = true), 0f)
    }

    @Test
    fun `lifting before pulling in is a plain tap`() {
        assertEquals(EdgePressOutcome.TAP, edgePressOutcome(sample(isPressed = false)))
        val liftedOverChild = sample(inwardPx = 40f, isPressed = false, isConsumed = true)
        assertEquals(EdgePressOutcome.TAP, edgePressOutcome(liftedOverChild))
    }

    @Test
    fun `movement taken by a child under the finger yields the gesture`() {
        assertEquals(EdgePressOutcome.YIELD, edgePressOutcome(sample(inwardPx = 40f, isConsumed = true)))
    }

    @Test
    fun `home drag stays attached while an edge scrub runs over the drawer`() {
        assertTrue(isHomeDragAttached(isOverlayActive = false, isEdgeScrubbing = false))
        assertTrue(isHomeDragAttached(isOverlayActive = true, isEdgeScrubbing = true))
        assertTrue(isHomeDragAttached(isOverlayActive = false, isEdgeScrubbing = true))
        assertFalse(isHomeDragAttached(isOverlayActive = true, isEdgeScrubbing = false))
    }
}
