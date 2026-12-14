package dev.mnascimentos.aureole.composable.sheets

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.mnascimentos.aureole.composable.sheets.model.SheetRevealSpec
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SheetRevealTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var isVisible by mutableStateOf(true)
    private val shownAt = mutableListOf<Long>()
    private val revealing = mutableListOf<Boolean>()

    private fun show(startsHidden: Boolean) {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            AureoleLauncherTheme {
                SheetReveal(
                    isVisible = isVisible,
                    startsHidden = startsHidden,
                    onShown = { shownAt += composeTestRule.mainClock.currentTime }
                ) {
                    revealing += LocalSheetRevealing.current
                    AureoleText(text = "Screen")
                }
            }
        }
    }

    private fun advance(millis: Long) {
        composeTestRule.mainClock.advanceTimeBy(millis)
        composeTestRule.waitForIdle()
    }

    @Test
    fun `a screen of its own grows in, and tells when it covers everything`() {
        show(startsHidden = true)
        val start = composeTestRule.mainClock.currentTime
        advance(SheetRevealSpec.DURATION_MS / 2L)
        assertEquals(emptyList<Long>(), shownAt)
        assertEquals(true, revealing.last())

        advance(SheetRevealSpec.DURATION_MS.toLong())

        assertEquals(1, shownAt.size)
        assertEquals(true, shownAt.single() - start >= SheetRevealSpec.DURATION_MS)
        assertEquals(false, revealing.last())
    }

    @Test
    fun `one that is already there does not grow, and goes away after shrinking`() {
        show(startsHidden = false)
        advance(FRAMES_MS)
        assertEquals(1, shownAt.size)
        assertEquals(listOf(false), revealing.distinct())

        isVisible = false
        advance(SheetRevealSpec.DURATION_MS / 2L)
        composeTestRule.onNodeWithText("Screen").assertExists()
        advance(SheetRevealSpec.DURATION_MS.toLong())
        // The end of the animation is seen on the next frame.
        advance(FRAMES_MS)
        composeTestRule.onNodeWithText("Screen").assertDoesNotExist()
    }

    private companion object {
        const val FRAMES_MS = 64L
    }
}
