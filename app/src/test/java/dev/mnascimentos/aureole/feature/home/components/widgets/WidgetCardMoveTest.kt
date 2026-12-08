package dev.mnascimentos.aureole.feature.home.components.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performScrollTo
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetGroupActions
import dev.mnascimentos.aureole.feature.home.components.widgets.model.EditWidgetGroupParams
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WIDGET_CARD_ARROW_NEXT_TAG
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WIDGET_CARD_ARROW_PREVIOUS_TAG
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetFit
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/**
 * The selected card of the "Widgets" editor moves its widget one place per tap of ‹ or › (widgets-refactor RF-05,
 * D-04 F): the order is saved as the "Move" row does it, the row and the card show the new place, and TalkBack
 * moves a card with no drag.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class WidgetCardMoveTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val saved = mutableListOf<List<Int>>()

    private fun setScreen() {
        composeTestRule.setContent {
            var widgets by remember { mutableStateOf(listOf(10, 20, 30)) }
            AureoleLauncherTheme {
                EditWidgetGroupScreen(
                    params = EditWidgetGroupParams(item = LauncherItemState(id = "g"), widgets = widgets),
                    actions = EditWidgetGroupActions(
                        onToggleIndicator = {},
                        onRemoveWidget = {},
                        onAddWidgetClick = {},
                        onDismissRequest = {},
                        onReorderWidgets = {
                            saved += it
                            widgets = it
                        }
                    )
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
    }

    @Test
    fun `the first card cannot go back, and its forward arrow moves it one place and saves the order`() {
        setScreen()
        composeTestRule.onNodeWithTag(WIDGET_CARD_ARROW_PREVIOUS_TAG).assertIsNotEnabled()
        composeTestRule.onNodeWithTag(WIDGET_CARD_ARROW_NEXT_TAG).assertIsEnabled()

        composeTestRule.onNodeWithTag(WIDGET_CARD_ARROW_NEXT_TAG).performClick()
        composeTestRule.waitForIdle()

        assertEquals(listOf(listOf(20, 10, 30)), saved)
        // The card's tag and the "Move" row both show the new place.
        composeTestRule.onAllNodesWithText("2 of 3").assertCountEquals(2)
    }

    @Test
    fun `back from the second place returns the widget to the first`() {
        setScreen()
        composeTestRule.onNodeWithTag(WIDGET_CARD_ARROW_NEXT_TAG).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(WIDGET_CARD_ARROW_PREVIOUS_TAG).performClick()
        composeTestRule.waitForIdle()

        assertEquals(listOf(20, 10, 30), saved.first())
        assertEquals(listOf(10, 20, 30), saved.last())
    }

    @Test
    fun `TalkBack moves a card with no drag`() {
        setScreen()

        composeTestRule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions)).onFirst()
            .performCustomAccessibilityActionWithLabel("Move right")
        composeTestRule.waitForIdle()

        assertEquals(listOf(listOf(20, 10, 30)), saved)
    }

    @Test
    fun `picking a fit changes only the selected widget`() {
        val fits = mutableListOf<Pair<Int, WidgetFit>>()
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditWidgetGroupScreen(
                    params = EditWidgetGroupParams(
                        item = LauncherItemState(id = "g"),
                        widgets = listOf(10, 20),
                        fits = mapOf(20 to WidgetFit.ORIGINAL)
                    ),
                    actions = EditWidgetGroupActions(
                        onToggleIndicator = {},
                        onRemoveWidget = {},
                        onAddWidgetClick = {},
                        onDismissRequest = {},
                        onFitChange = { id, fit -> fits += id to fit }
                    )
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Stretch").assertIsSelected()
        composeTestRule.onNodeWithText("Original").performScrollTo().performClick()

        assertEquals(listOf(10 to WidgetFit.ORIGINAL), fits)
    }

    private fun setReconfigurable(widgets: List<Int>, onReconfigure: (Int) -> Unit) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                EditWidgetGroupScreen(
                    params = EditWidgetGroupParams(item = LauncherItemState(id = "g"), widgets = widgets),
                    actions = EditWidgetGroupActions(
                        onToggleIndicator = {},
                        onRemoveWidget = {},
                        onAddWidgetClick = {},
                        onDismissRequest = {},
                        onReconfigure = onReconfigure
                    )
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
    }

    @Test
    fun `Reconfigure shows for a widget its provider lets configure again, and opens it`() {
        val context = RuntimeEnvironment.getApplication()
        val info = AppWidgetProviderInfo().apply {
            provider = ComponentName("com.example", "com.example.Widget")
            configure = ComponentName("com.example", "com.example.Configure")
            widgetFeatures = AppWidgetProviderInfo.WIDGET_FEATURE_RECONFIGURABLE
        }
        shadowOf(AppWidgetManager.getInstance(context)).addBoundWidget(CONFIGURABLE, info)
        val opened = mutableListOf<Int>()
        setReconfigurable(listOf(CONFIGURABLE), onReconfigure = { opened += it })

        composeTestRule.onNodeWithText("Reconfigure").performScrollTo().performClick()

        assertEquals(listOf(CONFIGURABLE), opened)
    }

    @Test
    fun `Reconfigure stays hidden for a widget with no configuration screen`() {
        setReconfigurable(listOf(10), onReconfigure = {})

        composeTestRule.onNodeWithText("Reconfigure").assertDoesNotExist()
    }

    private companion object {
        const val CONFIGURABLE = 501
        const val SETTLE_MS = 1_000L
    }
}
