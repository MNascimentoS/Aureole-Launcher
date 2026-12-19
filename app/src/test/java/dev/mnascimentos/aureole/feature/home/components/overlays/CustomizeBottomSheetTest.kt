package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeSheetOptions
import dev.mnascimentos.aureole.feature.home.model.HomeCustomizeMotion
import dev.mnascimentos.aureole.feature.home.model.HomeHoldEnd
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.estimatedSheet
import dev.mnascimentos.aureole.testing.closeOverlayWithBack
import dev.mnascimentos.aureole.testing.pressSystemBack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class CustomizeBottomSheetTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun show(
        actions: HomeScreenActions = createDefaultHomeScreenActions(),
        uiState: MainUiState = MainUiState(),
        onDismiss: () -> Unit = {},
        isShowcase: Boolean = false
    ) {
        // The showcase runs on the frame clock: an auto-advancing clock would play all 3 s before the test starts.
        if (isShowcase) composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            AureoleLauncherTheme {
                CustomizeBottomSheet(
                    uiState = uiState,
                    actions = actions,
                    onDismissRequest = onDismiss,
                    // The real settings need their view model (D-25); their pages are in CustomizeSettingsPageTest.
                    options = CustomizeSheetOptions(isShowcase = isShowcase, settings = {})
                )
            }
        }
    }

    @Test
    fun `when rendered, should show the four rows in order, with nothing after Settings`() {
        show()

        composeTestRule.onNodeWithText("Customize").assertIsDisplayed()
        composeTestRule.onNodeWithText("ADD TO HOME").assertDoesNotExist()
        composeTestRule.onNodeWithText("ADJUST").assertDoesNotExist()
        val positions = ROWS_IN_ORDER.map { composeTestRule.onNodeWithText(it).getUnclippedBoundsInRoot().top }
        assertEquals(positions.sorted(), positions)
        composeTestRule.onNodeWithText("Aureole settings").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w411dp-h740dp")
    fun `at rest every row shows, and the sheet is no taller than them (D-47)`() {
        show()

        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
        composeTestRule.onNodeWithText("Everything else in Aureole").assertIsDisplayed()
        assertTrue(composeTestRule.onNodeWithText("Customize").getUnclippedBoundsInRoot().top > 100.dp)
    }

    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun `in landscape the sheet opens as tall as it gets (D-47)`() {
        show()

        assertTrue(composeTestRule.onNodeWithText("Customize").getUnclippedBoundsInRoot().top < 70.dp)
    }

    @Test
    fun `when layout is clicked, should enter grid edit mode and dismiss`() {
        var editModeEntered = false
        var dismissed = false
        show(
            createDefaultHomeScreenActions().copy(onEnterGridEditMode = { editModeEntered = true }),
            onDismiss = { dismissed = true }
        )

        composeTestRule.onNodeWithText("Layout").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(DISMISS_WAIT_MS)

        assertTrue(editModeEntered)
        assertTrue(dismissed)
    }

    @Test
    fun `back frees the home as the sheet starts to slide out, before it is gone`() {
        var isLeaving: Boolean? = null
        var dismissed = false
        show(
            createDefaultHomeScreenActions().copy(onCustomizeLeaving = { isLeaving = it }),
            onDismiss = { dismissed = true }
        )
        composeTestRule.waitForIdle()
        assertEquals(false, isLeaving)

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.pressSystemBack()
        composeTestRule.mainClock.advanceTimeBy(FEW_FRAMES_MS)

        assertEquals(true, isLeaving)
        assertEquals(false, dismissed)
    }

    @Test
    fun `the header should not show the logo, Settings is the last row`() {
        show(createDefaultHomeScreenActions())

        composeTestRule.onNodeWithContentDescription("Aureole settings").assertDoesNotExist()
    }

    @Test
    fun `when Widget hub is clicked, should open the screen with both groups in place of the sheet`() {
        show()

        composeTestRule.onNodeWithText("Widget hub").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Widget hub").assertIsDisplayed()
        composeTestRule.onNodeWithText("CLOCKS & SYSTEM").assertExists()
        composeTestRule.onNodeWithText("APPS & FOLDERS").assertExists()
        composeTestRule.onNodeWithText("Layout").assertDoesNotExist()
        val clocks = composeTestRule.onNodeWithText("CLOCKS & SYSTEM").getUnclippedBoundsInRoot().top
        val apps = composeTestRule.onNodeWithText("APPS & FOLDERS").getUnclippedBoundsInRoot().top
        val quick = plus("Quick button").getUnclippedBoundsInRoot().top
        val group = plus("App group").getUnclippedBoundsInRoot().top
        assertTrue(clocks < quick && quick < apps && apps < group)
    }

    @Test
    fun `going back from the Widget hub, which has no back button, should come back to the sheet without adding`() {
        var dismissed = 0
        show(onDismiss = { dismissed++ })
        composeTestRule.onNodeWithText("Widget hub").performScrollTo().performClick()

        composeTestRule.onNodeWithContentDescription("Back").assertDoesNotExist()
        composeTestRule.closeOverlayWithBack()
        composeTestRule.mainClock.advanceTimeBy(DISMISS_WAIT_MS)

        composeTestRule.onNodeWithText("CLOCKS & SYSTEM").assertDoesNotExist()
        composeTestRule.onNodeWithText("Layout").assertIsDisplayed()
        assertEquals(0, dismissed)
    }

    @Test
    fun `when apps list is clicked on the screen, should ask for a new apps list and dismiss`() {
        var asked = false
        var dismissed = false
        show(
            createDefaultHomeScreenActions().copy(onAddAppsList = { asked = true }),
            onDismiss = { dismissed = true }
        )

        addFromScreen("Apps list")
        composeTestRule.mainClock.advanceTimeBy(DISMISS_WAIT_MS)

        assertTrue(asked)
        assertTrue(dismissed)
    }

    private fun assertAddsType(label: String, expected: LauncherItemType, opensEditor: Boolean) {
        val added = mutableListOf<LauncherItemType>()
        val edited = mutableListOf<LauncherItemType>()
        var dismissed = 0
        show(
            createDefaultHomeScreenActions().copy(
                onAddGridItem = { type, _, _ -> added += type },
                onAddGridItemAndEdit = { type, _ -> edited += type }
            ),
            onDismiss = { dismissed++ }
        )

        addFromScreen(label)
        composeTestRule.mainClock.advanceTimeBy(DISMISS_WAIT_MS)

        assertEquals(listOf(expected), if (opensEditor) edited else added)
        assertTrue((if (opensEditor) added else edited).isEmpty())
        assertEquals(1, dismissed)
    }

    @Test
    fun `when the plus of the app group card is tapped, should add a shortcuts container, which opens its own editor`() =
        assertAddsType("App group", LauncherItemType.SHORTCUTS_CONTAINER, opensEditor = false)

    @Test
    fun `when the plus of the scrolling group card is tapped, should add a scroll view with its editor open and dismiss`() =
        assertAddsType("Scrolling group", LauncherItemType.SCROLL_VIEW, opensEditor = true)

    @Test
    fun `when the plus of the quick button card is tapped, should add a quick button with its editor open and dismiss`() =
        assertAddsType("Quick button", LauncherItemType.QUICK_BUTTON, opensEditor = true)

    @Test
    fun `when App widgets is clicked, should start a widget group from the picker`() {
        var started = false
        show(createDefaultHomeScreenActions().copy(onAddWidgetGroup = { started = true }))

        addFromScreen("App widgets")

        assertTrue(started)
    }

    @Test
    fun `when See details is tapped, should open the preview of the item and add nothing yet`() {
        var added = 0
        show(createDefaultHomeScreenActions().copy(onAddClock = { added++ }))

        openSheet("Clock")

        composeTestRule.onNodeWithText(CLOCK_SENTENCE, substring = true).assertIsDisplayed()
        sheetPlus("Clock").assertIsDisplayed()
        assertEquals(0, added)
    }

    @Test
    fun `when the body of a card is tapped, should open its preview and add nothing (customize-hub-changes RF-02)`() {
        var added = 0
        show(createDefaultHomeScreenActions().copy(onAddClock = { added++ }))
        openHub()

        composeTestRule.onNodeWithContentDescription("Clock. Time, date, message. Takes 4 by 2").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText(CLOCK_SENTENCE, substring = true).assertIsDisplayed()
        assertEquals(0, added)
    }

    @Test
    fun `the plus of the preview adds the item and dismisses`() {
        var added = 0
        var dismissed = 0
        show(createDefaultHomeScreenActions().copy(onAddClock = { added++ }), onDismiss = { dismissed++ })
        openSheet("Clock")

        sheetPlus("Clock").performClick()
        composeTestRule.mainClock.advanceTimeBy(DISMISS_WAIT_MS)

        assertEquals(1, added)
        assertEquals(1, dismissed)
    }

    @Test
    fun `when the action sheet is closed with back, should add nothing and stay on the screen`() {
        var added = 0
        var dismissed = 0
        show(createDefaultHomeScreenActions().copy(onAddClock = { added++ }), onDismiss = { dismissed++ })
        openSheet("Clock")

        composeTestRule.closeOverlayWithBack()

        composeTestRule.onNodeWithText(CLOCK_SENTENCE, substring = true).assertDoesNotExist()
        composeTestRule.onNodeWithText("Widget hub").assertIsDisplayed()
        assertEquals(0, added)
        assertEquals(0, dismissed)
    }

    @Test
    fun `when the clock is already on the home, should keep it tappable to add another clock`() {
        var added = 0
        val uiState = MainUiState(gridItems = listOf(LauncherItemState(id = "c", type = LauncherItemType.CLOCK)))
        show(createDefaultHomeScreenActions().copy(onAddClock = { added++ }), uiState)

        addFromScreen("Clock")

        assertEquals(1, added)
    }

    @Test
    fun `when shown as a showcase, no row should respond and the logo should not open the settings`() {
        val added = mutableListOf<LauncherItemType>()
        var settings = 0
        var editMode = false
        var dismissed = 0
        show(
            createDefaultHomeScreenActions().copy(
                onAddGridItem = { type, _, _ -> added += type },
                onSettingsClick = { settings++ },
                onEnterGridEditMode = { editMode = true }
            ),
            onDismiss = { dismissed++ },
            isShowcase = true
        )
        composeTestRule.mainClock.advanceTimeBy(OPEN_MS)

        composeTestRule.onNodeWithText("Layout").performClick()
        composeTestRule.onNodeWithText("Appearance").performClick()
        composeTestRule.onNodeWithText("Behavior").performClick()
        composeTestRule.onNodeWithText("Widget hub").performClick()
        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.mainClock.advanceTimeBy(SHOWCASE_HALF_MS)

        composeTestRule.onNodeWithContentDescription("Aureole settings").assertDoesNotExist()
        composeTestRule.onNodeWithText("CLOCKS & SYSTEM").assertDoesNotExist()
        assertTrue(added.isEmpty())
        assertEquals(0, settings)
        assertEquals(false, editMode)
        assertEquals(0, dismissed)
    }

    @Test
    fun `when the showcase time runs out, should close on its own once`() {
        var dismissed = 0
        show(onDismiss = { dismissed++ }, isShowcase = true)

        composeTestRule.mainClock.advanceTimeBy(SHOWCASE_HALF_MS)
        assertEquals(0, dismissed)

        composeTestRule.mainClock.advanceTimeBy(SHOWCASE_HALF_MS + DISMISS_WAIT_MS)
        assertEquals(1, dismissed)
    }

    @Test
    fun `when not a showcase, should stay open`() {
        var dismissed = 0
        show(onDismiss = { dismissed++ })
        composeTestRule.mainClock.autoAdvance = false

        composeTestRule.mainClock.advanceTimeBy(SHOWCASE_HALF_MS * 3)

        assertEquals(0, dismissed)
    }

    private companion object {
        const val SHOWCASE_HALF_MS = 1_500L
        const val OPEN_MS = 400L
        const val DISMISS_WAIT_MS = 500L
        const val CLOCK_SENTENCE = "Shows the time, the date and a greeting"
        const val FEW_FRAMES_MS = 64L
        val ROWS_IN_ORDER = listOf("Layout", "Appearance", "Behavior", "Widget hub", "Settings")
    }

    /** The "+" of the card of [label]: the only part of it that adds the item (customize-hub-changes RF-02). */
    private fun plus(label: String) = composeTestRule.onNodeWithContentDescription("Add $label to home")

    /** The "+" of the open preview sheet of [label], drawn over the card's. */
    private fun sheetPlus(label: String) =
        composeTestRule.onAllNodesWithContentDescription("Add $label to home").onLast()

    private fun openHub() {
        composeTestRule.onNodeWithText("Widget hub").performScrollTo().performClick()
        composeTestRule.waitForIdle()
    }

    private fun openSheet(label: String) {
        openHub()
        composeTestRule.onNodeWithContentDescription("See details, $label").performScrollTo().performClick()
        composeTestRule.waitForIdle()
    }

    private fun addFromScreen(label: String) {
        openHub()
        plus(label).performScrollTo().performClick()
    }

    @Test
    fun `the waves of a completed hold become the sheet, in its place, and leave (D-36)`() {
        val ring = HomeHoldRing().apply {
            bounds = Rect(0f, 0f, 320f, 470f)
            show(Offset(100f, 20f), 1f)
            finish(HomeHoldEnd.CLOSED)
            run(1f)
        }
        composeTestRule.mainClock.autoAdvance = false
        show(actions = createDefaultHomeScreenActions().copy(customizeMotion = HomeCustomizeMotion(ring)))

        composeTestRule.mainClock.advanceTimeBy(200)
        assertNotNull(ring.flood)
        val opening = composeTestRule.onNodeWithText("Layout").getUnclippedBoundsInRoot().top

        composeTestRule.mainClock.advanceTimeBy(1500)
        assertNull(ring.flood)
        assertNull(ring.center)
        val rest = composeTestRule.onNodeWithText("Layout").getUnclippedBoundsInRoot().top
        assertTrue((rest - opening).value in 0f..18f)
        assertNotEquals(estimatedSheet(ring.bounds), ring.sheet)
    }

    @Test
    fun `opened with no hold, the sheet has no waves (D-36)`() {
        val ring = HomeHoldRing()
        show(actions = createDefaultHomeScreenActions().copy(customizeMotion = HomeCustomizeMotion(ring)))

        composeTestRule.onNodeWithText("Layout").assertIsDisplayed()
        assertNull(ring.flood)
    }
}
