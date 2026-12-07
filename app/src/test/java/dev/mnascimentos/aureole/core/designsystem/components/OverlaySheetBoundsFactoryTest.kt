package dev.mnascimentos.aureole.core.designsystem.components

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/** The rest and expanded heights are shares of the height the caller gives: the screen below the status bar. */
class OverlaySheetBoundsFactoryTest {

    private val density = Density(density = 2f)

    @Test
    fun `rest and expanded heights are fractions of the safe height`() {
        // Screen 2400 px with a 100 px status bar: the safe height is 2300.
        val bounds = sheetBoundsFor(density, screenHeightPx = 2300f, restFraction = 0.6f, expandedFraction = 0.9f)

        assertEquals(1380f, bounds.restMaxPx, 0.01f)
        assertEquals(2070f, bounds.expandedPx, 0.01f)
        // Expanded, the top stays below the status bar: 2400 - 2070 = 330 > 100.
        assertEquals(true, 2400f - bounds.expandedPx > 100f)
    }

    @Test
    fun `the elastic limit, bounce and fit slack scale with the density`() {
        val bounds = sheetBoundsFor(density, screenHeightPx = 1000f, restFraction = 0.5f, expandedFraction = 0.9f)

        assertEquals(128f, bounds.elasticLimitPx, 0.01f)
        assertEquals(48f, bounds.bouncePx, 0.01f)
        assertEquals(16f, bounds.fitSlackPx, 0.01f)
    }

    @Test
    fun `the end margin of the content adds to the fit slack (clock-round-13 D-19)`() {
        val bounds = sheetBoundsFor(
            density,
            screenHeightPx = 1000f,
            restFraction = 0.5f,
            expandedFraction = 0.9f,
            contentEndMargin = 16.dp
        )

        assertEquals(48f, bounds.fitSlackPx, 0.01f)
    }
}
