package dev.mnascimentos.aureole.feature.home.components.overlays.model

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import dev.mnascimentos.aureole.composable.sheets.model.SheetRevealShape
import dev.mnascimentos.aureole.composable.sheets.model.SheetRevealSpec
import dev.mnascimentos.aureole.core.designsystem.model.CASCADE_STEP_MS
import dev.mnascimentos.aureole.core.designsystem.model.cascadeDelayMs
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CustomizeMotionTest {

    private val screen = Size(1000f, 2000f)
    private val card = Rect(40f, 300f, 240f, 420f)
    private val sheet = Rect(20f, 1200f, 420f, 1800f)

    private fun revealAt(fraction: Float): RoundRect {
        val outline = SheetRevealShape(fraction, radiusPx = 80f).createOutline(screen, LayoutDirection.Ltr, Density(1f))
        return (outline as Outline.Rounded).roundRect
    }

    @Test
    fun `when the screen starts growing, should show only the sheet's part, with its rounded top`() {
        val closed = revealAt(0f)

        assertEquals(2000f * SheetRevealSpec.START, closed.top, 0.01f)
        assertEquals(2000f, closed.bottom, 0.01f)
        assertEquals(80f, closed.topLeftCornerRadius.x, 0.01f)
        assertEquals(0f, closed.bottomLeftCornerRadius.x, 0.01f)
    }

    @Test
    fun `when the screen is open, should show all of it with square corners`() {
        val open = revealAt(1f)

        assertEquals(0f, open.top, 0.01f)
        assertEquals(0f, open.topRightCornerRadius.x, 0.01f)
        // Past the ends it stays at them.
        assertEquals(open, revealAt(1.4f))
        assertEquals(revealAt(0f), revealAt(-1f))
    }

    @Test
    fun `when the action sheet starts from a card, should sit on the card with no content`() {
        val frame = sheetMorphAt(progress = 0f, origin = card, rest = sheet, height = 600f)

        assertEquals(0.5f, frame.scaleX, 0.001f)
        assertEquals(0.2f, frame.scaleY, 0.001f)
        assertEquals(20f, frame.translationX, 0.001f)
        assertEquals(-900f, frame.translationY, 0.001f)
        assertEquals(0f, frame.alpha, 0.001f)
        assertEquals(0f, frame.contentAlpha, 0.001f)
    }

    @Test
    fun `when the action sheet arrives, should be in place and fully shown`() {
        val arrived = sheetMorphAt(progress = 1f, origin = card, rest = sheet, height = 600f)
        assertEquals(1f, arrived.scaleX, 0.001f)
        assertEquals(1f, arrived.scaleY, 0.001f)
        assertEquals(0f, arrived.translationX, 0.001f)
        assertEquals(0f, arrived.translationY, 0.001f)
        assertEquals(1f, arrived.contentAlpha, 0.001f)
        // The surface is opaque before the content starts to show.
        val early = sheetMorphAt(CustomizeMotionSpec.MORPH_CONTENT_FROM, card, sheet, 600f)
        assertEquals(1f, early.alpha, 0.001f)
        assertEquals(0f, early.contentAlpha, 0.001f)
    }

    @Test
    fun `when there is no card, should slide the sheet up from below`() {
        assertEquals(600f, sheetMorphAt(0f, origin = null, rest = sheet, height = 600f).translationY, 0.001f)
        assertEquals(0f, sheetMorphAt(1f, origin = null, rest = null, height = 600f).translationY, 0.001f)
    }

    @Test
    fun `when the sheet is not measured yet, should not draw it`() {
        val frame = sheetMorphAt(0.5f, origin = card, rest = null, height = 600f)

        assertEquals(0f, frame.alpha, 0.001f)
        assertEquals(0f, sheetMorphAt(0.5f, card, Rect.Zero, 600f).alpha, 0.001f)
    }

    @Test
    fun `when items cascade, should start each one a step after the one before`() {
        assertEquals(0, cascadeDelayMs(0))
        assertEquals(CASCADE_STEP_MS * 3, cascadeDelayMs(3))
        assertEquals(140 + CASCADE_STEP_MS, cascadeDelayMs(1, startDelayMs = 140))
        assertEquals(0, cascadeDelayMs(-2))
    }
}
