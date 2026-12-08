package dev.mnascimentos.aureole.feature.home.components.widgets

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetGroupActions
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetGroupParams
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WIDGET_CARD_ARROW_NEXT_TAG
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WIDGET_CARD_ARROW_PREVIOUS_TAG
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EditWidgetGroupScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun advanceAnimation() {
        composeTestRule.mainClock.advanceTimeBy(500L)
        composeTestRule.waitForIdle()
    }

    @Test
    fun `when rendering EditWidgetGroupScreen, should display title and indicator switch label`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditWidgetGroupScreen(
                    params = EditWidgetGroupParams(
                        item = LauncherItemState(id = "item_1"),
                        widgets = listOf(1, 2),
                    ),
                    actions = EditWidgetGroupActions(
                        onToggleIndicator = {},
                        onRemoveWidget = {},
                        onAddWidgetClick = {},
                        onDismissRequest = {},
                    )
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(1000L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Widgets").assertIsDisplayed()
        composeTestRule.onNodeWithText("Show widget indicator").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `when rendering preview carousel with widgets, should render title`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditWidgetGroupScreen(
                    params = EditWidgetGroupParams(
                        item = LauncherItemState(id = "item_1"),
                        widgets = listOf(10, 20)
                    ),
                    actions = EditWidgetGroupActions(
                        onToggleIndicator = {},
                        onRemoveWidget = {},
                        onAddWidgetClick = {},
                        onDismissRequest = {}
                    )
                )
            }
        }
        advanceAnimation()

        composeTestRule.onNodeWithText("Widgets").assertIsDisplayed()
    }

    private fun setScreen(isIndicatorEnabled: Boolean, onToggle: () -> Unit, onAdd: () -> Unit) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditWidgetGroupScreen(
                    params = EditWidgetGroupParams(
                        item = LauncherItemState(id = "item_1"),
                        widgets = listOf(10),
                        isIndicatorEnabled = isIndicatorEnabled
                    ),
                    actions = EditWidgetGroupActions(
                        onToggleIndicator = onToggle,
                        onRemoveWidget = {},
                        onAddWidgetClick = onAdd,
                        onDismissRequest = {}
                    )
                )
            }
        }
        advanceAnimation()
    }

    @Test
    fun `when rendering, should show the indicator row and no preview label`() {
        setScreen(isIndicatorEnabled = true, onToggle = {}, onAdd = {})

        composeTestRule.onNodeWithText("LIVE PREVIEW").assertDoesNotExist()
        composeTestRule.onNodeWithText("Show widget indicator").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("•••").assertDoesNotExist()
    }

    @Test
    fun `when tapping the indicator row, should toggle the position indicator`() {
        var toggled = 0
        setScreen(isIndicatorEnabled = false, onToggle = { toggled++ }, onAdd = {})

        composeTestRule.onNodeWithText("Show widget indicator").performScrollTo().performClick()

        assertEquals(1, toggled)
    }

    private fun setStack(widgets: List<Int>, onReorder: (List<Int>) -> Unit) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditWidgetGroupScreen(
                    params = EditWidgetGroupParams(item = LauncherItemState(id = "item_1"), widgets = widgets),
                    actions = EditWidgetGroupActions(
                        onToggleIndicator = {},
                        onRemoveWidget = {},
                        onAddWidgetClick = {},
                        onDismissRequest = {},
                        onReorderWidgets = onReorder
                    )
                )
            }
        }
        advanceAnimation()
    }

    /** The button of the "Move" row in the sheet, not the ‹ › over the card (widgets-refactor RF-05). */
    private fun rowButton(description: String) = composeTestRule.onNode(
        hasContentDescription(description) and
            !hasTestTag(WIDGET_CARD_ARROW_PREVIOUS_TAG) and
            !hasTestTag(WIDGET_CARD_ARROW_NEXT_TAG)
    )

    @Test
    fun `when the stack has three widgets, should show the position and disable Move earlier on the first`() {
        setStack(listOf(1, 2, 3), onReorder = {})

        composeTestRule.onAllNodesWithText("1 of 3").assertCountEquals(2)
        rowButton("Move Widget earlier").assertIsNotEnabled()
        rowButton("Move Widget later").assertIsEnabled()
    }

    @Test
    fun `when tapping Move later, should reorder the stack and report the new order`() {
        var order: List<Int>? = null
        setStack(listOf(1, 2, 3), onReorder = { order = it })

        rowButton("Move Widget later").performClick()
        advanceAnimation()

        assertEquals(listOf(2, 1, 3), order)
        composeTestRule.onAllNodesWithText("2 of 3").assertCountEquals(2)
    }

    @Test
    fun `when the stack has one widget, should disable both Move buttons`() {
        setStack(listOf(1), onReorder = {})

        composeTestRule.onNodeWithContentDescription("Move Widget earlier").assertIsNotEnabled()
        composeTestRule.onNodeWithContentDescription("Move Widget later").assertIsNotEnabled()
    }

    @Test
    fun `when tapping Resize on home, should close the editor and then ask for the Layout mode, not a plain close`() {
        var resized = 0
        var dismissed = 0
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditWidgetGroupScreen(
                    params = EditWidgetGroupParams(item = LauncherItemState(id = "g"), widgets = listOf(1)),
                    actions = EditWidgetGroupActions(
                        onToggleIndicator = {},
                        onRemoveWidget = {},
                        onAddWidgetClick = {},
                        onDismissRequest = { dismissed++ },
                        onResizeOnHome = { resized++ }
                    )
                )
            }
        }
        advanceAnimation()

        composeTestRule.onNodeWithText("Resize on home").performClick()
        advanceAnimation()

        assertEquals(1, resized)
        assertEquals(0, dismissed)
    }
}
