package dev.mnascimentos.aureole.core.designsystem.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PreviewFadeTest {

    @Test
    fun `at rest the preview is fully visible`() {
        assertEquals(1f, previewAlpha(0f), 0f)
    }

    @Test
    fun `expanded the preview is gone`() {
        assertEquals(0f, previewAlpha(1f), 0f)
    }

    @Test
    fun `the fade follows the expansion linearly`() {
        assertEquals(0.5f, previewAlpha(0.5f), 0.0001f)
        assertEquals(0.75f, previewAlpha(0.25f), 0.0001f)
    }

    @Test
    fun `fractions out of range are clamped`() {
        assertEquals(1f, previewAlpha(-0.2f), 0f)
        assertEquals(0f, previewAlpha(1.3f), 0f)
    }

    @Test
    fun `only a fully faded preview is hidden from touch`() {
        assertTrue(isPreviewHidden(previewAlpha(1f)))
        assertFalse(isPreviewHidden(previewAlpha(0.99f)))
        assertFalse(isPreviewHidden(previewAlpha(0f)))
    }

    @Test
    fun `next to the sheet the preview never fades, above it it does (clock-round-13 RF-11)`() {
        assertEquals(1f, previewAlphaFor(OverlayLayout.SIDE_BY_SIDE, 1f), 0f)
        assertEquals(1f, previewAlphaFor(OverlayLayout.SIDE_BY_SIDE, 0.5f), 0f)
        assertEquals(0f, previewAlphaFor(OverlayLayout.STACKED, 1f), 0f)
        assertEquals(0.5f, previewAlphaFor(OverlayLayout.STACKED, 0.5f), 0f)
    }

    @Test
    fun `a preview that still fits with the sheet expanded does not fade (clock-round-13 D-19)`() {
        assertEquals(1f, previewAlphaFor(OverlayLayout.STACKED, 1f, fitsExpanded = true), 0f)
        assertEquals(0f, previewAlphaFor(OverlayLayout.STACKED, 1f, fitsExpanded = false), 0f)
    }

    @Test
    fun `the preview fits expanded while the growth of the sheet leaves it below the status bar`() {
        // Top at 300 px, status bar 80 px: 220 px of room above it.
        assertTrue(previewFitsExpanded(previewTopAtRest = 300, growth = 45f, topLimit = 80))
        assertTrue(previewFitsExpanded(previewTopAtRest = 300, growth = 220f, topLimit = 80))
        assertFalse(previewFitsExpanded(previewTopAtRest = 300, growth = 221f, topLimit = 80))
        // A sheet that does not grow has nothing to keep the preview from.
        assertFalse(previewFitsExpanded(previewTopAtRest = 300, growth = 0f, topLimit = 80))
    }

    @Test
    fun `a pinned preview stays opaque above an expanded stacked sheet (clock-round-14 RF-01)`() {
        assertEquals(1f, previewAlphaFor(OverlayLayout.STACKED, expandFraction = 1f, pinsPreview = true), 0f)
        assertEquals(1f, previewAlphaFor(OverlayLayout.STACKED, expandFraction = 0.5f, pinsPreview = true), 0f)
    }

    @Test
    fun `without the pin the preview still fades above the sheet`() {
        assertEquals(0f, previewAlphaFor(OverlayLayout.STACKED, expandFraction = 1f, pinsPreview = false), 0f)
    }
}
