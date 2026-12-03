package dev.mnascimentos.aureole.core.designsystem.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The title band of the overlay sheets (clock-round-10 RF-10, D-09, D-20). */
class SheetTitleBandTest {

    private val front = Any()
    private val other = Any()

    @Test
    fun `the band lights up while the list in front has content behind it, and goes back at the top`() {
        val band = SheetTitleBand()

        band.report(front, isScrolled = true)
        assertTrue(band.isScrolled)

        band.report(front, isScrolled = false)
        assertFalse(band.isScrolled)
    }

    @Test
    fun `a list that leaves the front lets the band go back to normal`() {
        val band = SheetTitleBand()
        band.place(front, LIST_TOP)
        band.report(front, isScrolled = true)

        band.release(front)

        assertFalse(band.isScrolled)
        assertTrue(band.listTopInWindow.isNaN())
    }

    @Test
    fun `a list that is not in front neither moves the band nor turns it off`() {
        val band = SheetTitleBand()
        band.place(front, LIST_TOP)
        band.report(front, isScrolled = true)

        band.place(other, OTHER_TOP)
        band.release(other)

        assertEquals(LIST_TOP, band.listTopInWindow, 0f)
        assertTrue(band.isScrolled)
    }

    @Test
    fun `the band reaches from the top of the sheet to the top of the list, never negative`() {
        assertEquals(LIST_TOP - SHEET_TOP, titleBandHeight(SHEET_TOP, LIST_TOP), 0f)
        assertEquals(0f, titleBandHeight(SHEET_TOP, Float.NaN), 0f)
        assertEquals(0f, titleBandHeight(LIST_TOP, SHEET_TOP), 0f)
    }

    @Test
    fun `inside a sheet the top never fades, the bottom still does`() {
        assertEquals(
            FadeEdges(top = false, bottom = true),
            fadeEdgesFor(canScrollBackward = true, canScrollForward = true, inTitleBandSheet = true)
        )
        assertEquals(
            FadeEdges(top = true, bottom = true),
            fadeEdgesFor(canScrollBackward = true, canScrollForward = true, inTitleBandSheet = false)
        )
    }

    private companion object {
        const val SHEET_TOP = 1000f
        const val LIST_TOP = 1180f
        const val OTHER_TOP = 1500f
    }
}
