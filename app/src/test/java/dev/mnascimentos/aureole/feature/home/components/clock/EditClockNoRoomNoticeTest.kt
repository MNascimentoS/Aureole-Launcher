package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.clock.model.CLOCK_NO_ROOM_NOTICE_TAG
import dev.mnascimentos.aureole.feature.home.components.clock.model.EditClockMetrics
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** "No room to grow" comes in and goes out animated, never left halfway (clock-round-13 RF-09, D-07 C). */
@RunWith(RobolectricTestRunner::class)
class EditClockNoRoomNoticeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var showsNoRoom by mutableStateOf(false)

    private fun render() {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditClockTextSizeSection(selectedKey = "LARGE", onSelect = {}, showsNoRoom = showsNoRoom)
            }
        }
        composeTestRule.mainClock.advanceTimeByFrame()
    }

    /** Writes the state and lets the paused clock see it at the next frame. */
    private fun show(noRoom: Boolean) {
        showsNoRoom = noRoom
        Snapshot.sendApplyNotifications()
        composeTestRule.mainClock.advanceTimeByFrame()
    }

    @Test
    fun `the notice comes in when there is no room and goes out when there is`() {
        render()
        composeTestRule.onNodeWithTag(CLOCK_NO_ROOM_NOTICE_TAG).assertDoesNotExist()

        show(true)
        composeTestRule.mainClock.advanceTimeBy(HALFWAY_MS)
        composeTestRule.onNodeWithTag(CLOCK_NO_ROOM_NOTICE_TAG).assertExists()
        composeTestRule.mainClock.advanceTimeBy(PAST_END_MS)
        composeTestRule.onNodeWithText(NOTICE_START, substring = true).assertExists()

        show(false)
        composeTestRule.mainClock.advanceTimeBy(HALFWAY_MS)
        composeTestRule.onNodeWithTag(CLOCK_NO_ROOM_NOTICE_TAG).assertExists()
        composeTestRule.mainClock.advanceTimeBy(PAST_END_MS)
        composeTestRule.onNodeWithTag(CLOCK_NO_ROOM_NOTICE_TAG).assertDoesNotExist()
    }

    @Test
    fun `turning back midway ends with the notice shown, not halfway`() {
        render()

        show(true)
        composeTestRule.mainClock.advanceTimeBy(HALFWAY_MS)
        show(false)
        composeTestRule.mainClock.advanceTimeBy(HALFWAY_MS / 2)
        show(true)
        composeTestRule.mainClock.advanceTimeBy(PAST_END_MS)

        composeTestRule.onNodeWithText(NOTICE_START, substring = true).assertExists()
    }

    private companion object {
        const val HALFWAY_MS = EditClockMetrics.NOTICE_ANIMATION_MS / 2L
        const val PAST_END_MS = EditClockMetrics.NOTICE_ANIMATION_MS * 2L
        const val NOTICE_START = "No room to grow"
    }
}
