package dev.mnascimentos.aureole.feature.home.components.overlays.model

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
    fun `when the preview sheet comes in, should rise from below the screen to its place`() {
        assertEquals(600f, previewEnterOffset(progress = 0f, height = 600f), 0.001f)
        assertEquals(300f, previewEnterOffset(progress = 0.5f, height = 600f), 0.001f)
        assertEquals(0f, previewEnterOffset(progress = 1f, height = 600f), 0.001f)
        // Past the ends it stays at them.
        assertEquals(600f, previewEnterOffset(progress = -1f, height = 600f), 0.001f)
        assertEquals(0f, previewEnterOffset(progress = 1.4f, height = 600f), 0.001f)
    }

    @Test
    fun `when items cascade, should start each one a step after the one before`() {
        assertEquals(0, cascadeDelayMs(0))
        assertEquals(CASCADE_STEP_MS * 3, cascadeDelayMs(3))
        assertEquals(140 + CASCADE_STEP_MS, cascadeDelayMs(1, startDelayMs = 140))
        assertEquals(0, cascadeDelayMs(-2))
    }
}
