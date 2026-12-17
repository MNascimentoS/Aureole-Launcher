package dev.mnascimentos.aureole.feature.home.components.quickbutton.model

import androidx.compose.ui.graphics.Color
import dev.chrisbanes.haze.HazeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class QuickButtonGlassTest {

    @Test
    fun `when the glass is on and there is something to blur, should give the glass at the user's opacity`() {
        val hazeState = HazeState()

        val glass = quickButtonGlassOf(hazeState, isHazeEnabled = true, hazeOpacity = 0.3f)

        assertSame(hazeState, glass?.hazeState)
        assertEquals(0.3f, glass?.opacity)
    }

    @Test
    fun `when the glass is off, should keep the flat background`() {
        assertNull(quickButtonGlassOf(HazeState(), isHazeEnabled = false, hazeOpacity = 0.3f))
    }

    @Test
    fun `when there is nothing to blur, should keep the flat background`() {
        assertNull(quickButtonGlassOf(hazeState = null, isHazeEnabled = true, hazeOpacity = 0.3f))
    }

    @Test
    fun `when tinting the glass, should use the chosen color at the opacity of the glass`() {
        val tint = quickButtonGlassTint(Color.Red, opacity = 0.5f)

        assertEquals(Color.Red.copy(alpha = 0.5f), tint)
    }
}
