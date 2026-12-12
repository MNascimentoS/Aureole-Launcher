package dev.mnascimentos.aureole.feature.home.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** The stages of a hold on the home (customize-screen-refactor RF-15, RF-16, D-09 D, D-11 B). */
class HomeHoldTimingTest {

    private val longPress = 400L

    @Test
    fun `over a component, idle until the long press, marked for 250 ms, then the ring fills in 600 ms`() {
        assertEquals(HomeHoldStage.Idle, homeHoldStage(0, longPress))
        assertEquals(HomeHoldStage.Idle, homeHoldStage(399, longPress))
        assertEquals(HomeHoldStage.Marked, homeHoldStage(400, longPress))
        assertEquals(HomeHoldStage.Marked, homeHoldStage(649, longPress))
        assertEquals(HomeHoldStage.Ring(0f), homeHoldStage(650, longPress))
        assertEquals(HomeHoldStage.Ring(0.5f), homeHoldStage(950, longPress))
        assertEquals(HomeHoldStage.Customize, homeHoldStage(1_250, longPress))
        assertEquals(HomeHoldStage.Customize, homeHoldStage(5_000, longPress))
    }

    @Test
    fun `on an empty spot, nothing until 650 ms and the ring closes at the same 1_25 s`() {
        assertEquals(HomeHoldStage.Idle, emptyHoldStage(0))
        assertEquals(HomeHoldStage.Idle, emptyHoldStage(649))
        assertEquals(HomeHoldStage.Ring(0f), emptyHoldStage(650))
        assertEquals(HomeHoldStage.Ring(0.5f), emptyHoldStage(950))
        assertEquals(HomeHoldStage.Customize, emptyHoldStage(1_250))
        assertEquals(homeHoldStage(1_250, longPress), emptyHoldStage(1_250))
    }

    @Test
    fun `during the tutorial, the Customize opens at the system long press with no mark or ring`() {
        assertEquals(HomeHoldStage.Idle, tutorialHoldStage(399, longPress))
        assertEquals(HomeHoldStage.Customize, tutorialHoldStage(400, longPress))
    }

    @Test
    fun `during the hold demo, the component is marked at the system long press and stays so`() {
        assertEquals(HomeHoldStage.Idle, demoHoldStage(399, longPress))
        assertEquals(HomeHoldStage.Marked, demoHoldStage(400, longPress))
        assertEquals(HomeHoldStage.Marked, demoHoldStage(5_000, longPress))
    }

    @Test
    fun `the times are the ones of the spec`() {
        assertEquals(250L, HOLD_RING_DELAY_MS)
        assertEquals(600L, HOLD_RING_FILL_MS)
        assertEquals(650L, EMPTY_HOLD_RING_START_MS)
    }
}
