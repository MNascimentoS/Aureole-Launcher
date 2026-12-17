package dev.mnascimentos.aureole.composable.undo

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import dev.mnascimentos.aureole.composable.undo.model.UndoSnackbarState
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** "Clock updated" and every undo offer can be dismissed at once, keeping the change (clock-round-10 RF-12). */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class AureoleUndoSnackbarTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var undoCount = 0
    private val expired = mutableListOf<Long>()

    private fun setSnackbar(hasAction: Boolean = true) {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            AureoleLauncherTheme {
                AureoleUndoSnackbar(
                    state = UndoSnackbarState(OFFER_ID, TextResource.fromString(MESSAGE), hasAction = hasAction),
                    isLeftHanded = false,
                    onUndo = { undoCount++ },
                    onTimeout = { expired += it }
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SHOW_MS)
    }

    private fun settle() {
        composeTestRule.mainClock.advanceTimeBy(SHOW_MS)
        composeTestRule.waitForIdle()
    }

    @Test
    fun `swiping left dismisses the offer without undoing`() {
        setSnackbar()

        composeTestRule.onRoot().performTouchInput { swipeLeft() }
        settle()

        assertEquals(listOf(OFFER_ID), expired)
        assertEquals(0, undoCount)
    }

    @Test
    fun `swiping right dismisses it too`() {
        setSnackbar()

        composeTestRule.onRoot().performTouchInput { swipeRight() }
        settle()

        assertEquals(listOf(OFFER_ID), expired)
        assertEquals(0, undoCount)
    }

    @Test
    fun `a short slow drag slides back and keeps the offer`() {
        setSnackbar()

        composeTestRule.onRoot().performTouchInput {
            swipe(center, center.copy(x = center.x - width * SHORT_SHARE), durationMillis = SLOW_SWIPE_MS)
        }
        settle()

        assertEquals(emptyList<Long>(), expired)
    }

    @Test
    fun `TalkBack dismisses it with the Dismiss action`() {
        setSnackbar()

        composeTestRule.onNode(hasAnyDescendant(hasText(MESSAGE)) and hasCustomActions)
            .performCustomAccessibilityActionWithLabel(DISMISS)

        assertEquals(listOf(OFFER_ID), expired)
        assertEquals(0, undoCount)
    }

    @Test
    fun `an offer shows its Undo button`() {
        setSnackbar()

        composeTestRule.onNodeWithText(UNDO).assertExists()
    }

    @Test
    fun `a notice shows only its message, with no button`() {
        setSnackbar(hasAction = false)

        composeTestRule.onNodeWithText(MESSAGE).assertExists()
        composeTestRule.onNodeWithText(UNDO).assertDoesNotExist()
    }

    private val hasCustomActions = SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions)

    private companion object {
        const val OFFER_ID = 7L
        const val MESSAGE = "Clock updated"
        const val DISMISS = "Dismiss"
        const val UNDO = "Undo"
        const val SHOW_MS = 400L
        const val SHORT_SHARE = 0.1f
        const val SLOW_SWIPE_MS = 1_000L
    }
}
