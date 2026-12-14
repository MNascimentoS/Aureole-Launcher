package dev.mnascimentos.aureole.feature.home.components.overlays

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeSettingsRequest
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeSheetOptions
import dev.mnascimentos.aureole.feature.home.model.HomeCustomizeMotion
import dev.mnascimentos.aureole.feature.home.model.HomeHoldEnd
import dev.mnascimentos.aureole.feature.home.model.HomeHoldRing
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.estimatedSheet
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.testing.closeOverlayWithBack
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

    /** What the area of the settings was last asked; the real one needs the settings view model (D-25). */
    private var settingsRequest: CustomizeSettingsRequest? = null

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
                    options = CustomizeSheetOptions(
                        isShowcase = isShowcase,
                        settings = { settingsRequest = it }
                    )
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
    fun `when settings is clicked, should open the Aureole settings and dismiss`() {
        var opened = 0
        var dismissed = 0
        show(
            createDefaultHomeScreenActions().copy(onSettingsClick = { opened++ }),
            onDismiss = { dismissed++ }
        )

        composeTestRule.onNodeWithText("Settings").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(DISMISS_WAIT_MS)

        assertEquals(1, opened)
        assertEquals(1, dismissed)
    }

    @Test
    fun `the header should not show the logo, Settings is the last row`() {
        show(createDefaultHomeScreenActions())

        composeTestRule.onNodeWithContentDescription("Aureole settings").assertDoesNotExist()
    }

    @Test
    fun `when Appearance is clicked, should open it in place of the sheet and come back when it closes`() {
        var dismissed = 0
        show(onDismiss = { dismissed++ })
        assertEquals(null, settingsRequest)

        composeTestRule.onNodeWithText("Appearance").performClick()
        composeTestRule.waitForIdle()

        assertEquals(true, settingsRequest?.isOpen)
        composeTestRule.onNodeWithText("Layout").assertDoesNotExist()

        composeTestRule.runOnIdle { settingsRequest?.onClosed?.invoke() }
        composeTestRule.mainClock.advanceTimeBy(DISMISS_WAIT_MS)

        composeTestRule.onNodeWithText("Layout").assertIsDisplayed()
        assertEquals(0, dismissed)
    }

    @Test
    fun `when each area of the settings is clicked, should open that one (D-43)`() {
        show()

        composeTestRule.onNodeWithText("Behavior").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(SettingsArea.BEHAVIOR, settingsRequest?.area)
        assertEquals(true, settingsRequest?.isOpen)

        composeTestRule.runOnIdle { settingsRequest?.onClosed?.invoke() }
        composeTestRule.mainClock.advanceTimeBy(DISMISS_WAIT_MS)
        composeTestRule.onNodeWithText("Appearance").performClick()
        composeTestRule.waitForIdle()
        assertEquals(SettingsArea.APPEARANCE, settingsRequest?.area)
    }

    @Test
    fun `while an undo is offered, the Appearance should stay composed after it closes`() {
        show()
        composeTestRule.onNodeWithText("Appearance").performClick()
        composeTestRule.waitForIdle()
        val opened = settingsRequest

        composeTestRule.runOnIdle {
            opened?.onKeepAlive?.invoke(true)
            opened?.onClosed?.invoke()
        }
        composeTestRule.waitForIdle()

        assertEquals(false, settingsRequest?.isOpen)
        assertTrue(settingsRequest !== opened)
    }

    @Test
    fun `when Add widgets to home is clicked, should open the screen with both groups in place of the sheet`() {
        show()

        composeTestRule.onNodeWithText("Add widgets to home").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Add widgets").assertIsDisplayed()
        composeTestRule.onNodeWithText("CLOCKS & SYSTEM").assertExists()
        composeTestRule.onNodeWithText("APPS & FOLDERS").assertExists()
        composeTestRule.onNodeWithText("Layout").assertDoesNotExist()
        val clocks = composeTestRule.onNodeWithText("CLOCKS & SYSTEM").getUnclippedBoundsInRoot().top
        val apps = composeTestRule.onNodeWithText("APPS & FOLDERS").getUnclippedBoundsInRoot().top
        val quick = composeTestRule.onNodeWithText("Quick button").getUnclippedBoundsInRoot().top
        val group = composeTestRule.onNodeWithText("App & folder group").getUnclippedBoundsInRoot().top
        assertTrue(clocks < quick && quick < apps && apps < group)
    }

    @Test
    fun `going back from Add widgets, which has no back button, should come back to the sheet without adding`() {
        var dismissed = 0
        show(onDismiss = { dismissed++ })
        composeTestRule.onNodeWithText("Add widgets to home").performScrollTo().performClick()

        composeTestRule.onNodeWithContentDescription("Back").assertDoesNotExist()
        composeTestRule.closeOverlayWithBack()
        composeTestRule.mainClock.advanceTimeBy(DISMISS_WAIT_MS)

        composeTestRule.onNodeWithText("Add widgets").assertDoesNotExist()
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

    private fun assertAddsType(label: String, expected: LauncherItemType) {
        val added = mutableListOf<LauncherItemType>()
        var dismissed = 0
        show(
            createDefaultHomeScreenActions().copy(onAddGridItem = { type, _, _ -> added += type }),
            onDismiss = { dismissed++ }
        )

        addFromScreen(label)
        composeTestRule.mainClock.advanceTimeBy(DISMISS_WAIT_MS)

        assertEquals(listOf(expected), added)
        assertEquals(1, dismissed)
    }

    @Test
    fun `when container is clicked, should add a shortcuts container and dismiss`() =
        assertAddsType("App & folder group", LauncherItemType.SHORTCUTS_CONTAINER)

    @Test
    fun `when scrolling group is clicked, should add a scroll view and dismiss`() =
        assertAddsType("Scrolling group", LauncherItemType.SCROLL_VIEW)

    @Test
    fun `when quick button is clicked, should add a quick button and dismiss`() =
        assertAddsType("Quick button", LauncherItemType.QUICK_BUTTON)

    @Test
    fun `when App widgets is clicked, should start a widget group from the picker`() {
        var started = false
        show(createDefaultHomeScreenActions().copy(onAddWidgetGroup = { started = true }))

        addFromScreen("App widgets")

        assertTrue(started)
    }

    @Test
    fun `when an item is tapped, should open its action sheet and add nothing yet`() {
        var added = 0
        show(createDefaultHomeScreenActions().copy(onAddClock = { added++ }))

        openSheet("Clock")

        composeTestRule.onNodeWithText(CLOCK_SENTENCE, substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Add to home, Clock").assertIsDisplayed()
        assertEquals(0, added)
    }

    @Test
    fun `when the action sheet is closed with back, should add nothing and stay on the screen`() {
        var added = 0
        var dismissed = 0
        show(createDefaultHomeScreenActions().copy(onAddClock = { added++ }), onDismiss = { dismissed++ })
        openSheet("Clock")

        composeTestRule.closeOverlayWithBack()

        composeTestRule.onNodeWithText(CLOCK_SENTENCE, substring = true).assertDoesNotExist()
        composeTestRule.onNodeWithText("Add widgets").assertIsDisplayed()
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
        composeTestRule.onNodeWithText("Add widgets to home").performClick()
        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.mainClock.advanceTimeBy(SHOWCASE_HALF_MS)

        composeTestRule.onNodeWithContentDescription("Aureole settings").assertDoesNotExist()
        composeTestRule.onNodeWithText("Add widgets").assertDoesNotExist()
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
        val ROWS_IN_ORDER = listOf("Layout", "Appearance", "Behavior", "Add widgets to home", "Settings")
    }

    private fun openSheet(label: String) {
        composeTestRule.onNodeWithText("Add widgets to home").performScrollTo().performClick()
        composeTestRule.onNodeWithText(label).performScrollTo().performClick()
        composeTestRule.waitForIdle()
    }

    private fun addFromScreen(label: String) {
        openSheet(label)
        composeTestRule.onNodeWithContentDescription("Add to home, $label").performClick()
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
