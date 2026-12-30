package dev.mnascimentos.aureole.feature.home.components.widgets

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.TextView
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.composable.LocalHomeAreaStates
import dev.mnascimentos.aureole.composable.widgets.AddWidgetButton
import dev.mnascimentos.aureole.composable.widgets.WidgetPositionIndicatorBar
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.widgets.model.StackedWidgetConfig
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreaStates
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class WidgetsSectionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `when AddWidgetButton is rendered without haze, should display text and handle click`() {
        var clicked = false

        composeTestRule.setContent {
            AureoleLauncherTheme {
                AddWidgetButton(
                    onClick = { clicked = true },
                    isHazeEnabled = false
                )
            }
        }

        composeTestRule.onNodeWithText("Add widget").assertIsDisplayed()
        composeTestRule.onNodeWithText("Add widget").performClick()

        assertTrue(clicked)
    }

    @Test
    fun `when AddWidgetButton is rendered with haze enabled, should display text`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                AddWidgetButton(
                    onClick = {},
                    hazeState = HazeState(),
                    isHazeEnabled = true,
                    hazeOpacity = 0.8f
                )
            }
        }

        composeTestRule.onNodeWithText("Add widget").assertIsDisplayed()
    }

    @Test
    fun `when WidgetPositionIndicatorBar is rendered, should render without error`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                WidgetPositionIndicatorBar(
                    pageCount = 3,
                    currentPage = 1
                )
            }
        }

        composeTestRule.waitForIdle()
    }

    @Test
    fun `when StackedWidgetSection rendered with widgets, should display pager`() {
        val config = StackedWidgetConfig(
            topWidgetIds = listOf(1, 2),
            currentHeightDp = 160.dp,
            currentHeightPx = 480f
        )
        val state = WidgetsUiState(
            widgetStacks = mapOf("top_widgets" to listOf(1, 2))
        )

        composeTestRule.setContent {
            AureoleLauncherTheme {
                CompositionLocalProvider(
                    LocalHomeAreaStates provides HomeAreaStates(widgets = remember { mutableStateOf(state) }),
                    LocalHomeActions provides createDefaultHomeScreenActions()
                ) {
                    StackedWidgetSection(
                        config = config,
                        stackId = "top_widgets"
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
    }

    @Test
    fun `when the stack is empty, should show the add button and open the picker for that stack`() {
        var clickedStackId: String? = null
        val config = StackedWidgetConfig(
            topWidgetIds = emptyList(),
            currentHeightDp = 160.dp,
            currentHeightPx = 480f
        )
        val state = WidgetsUiState(
            widgetStacks = mapOf("stack_1" to emptyList())
        )

        composeTestRule.setContent {
            AureoleLauncherTheme {
                CompositionLocalProvider(
                    LocalHomeAreaStates provides HomeAreaStates(widgets = remember { mutableStateOf(state) }),
                    LocalHomeActions provides createDefaultHomeScreenActions().copy(
                        onAddWidgetClick = { clickedStackId = it }
                    )
                ) {
                    StackedWidgetSection(
                        config = config,
                        stackId = "stack_1"
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Add widget").performClick()

        assertEquals("stack_1", clickedStackId)
    }

    @Test
    fun `when createErrorWidgetView is called, should return TextView with correct parameters`() {
        val context: Context = RuntimeEnvironment.getApplication()
        val errorView: TextView = createErrorWidgetView(context, "Test Error Message")

        assertNotNull(errorView)
        assertEquals("Test Error Message", errorView.text.toString())
        assertEquals(Color.WHITE, errorView.currentTextColor)
        assertEquals(Gravity.CENTER, errorView.gravity)
    }

    @Test
    fun `when createWidgetHostView with null host, should return error view`() {
        val context: Context = RuntimeEnvironment.getApplication()
        val view = createWidgetHostView(context, appWidgetHost = null, widgetId = 999)

        assertTrue(view is TextView)
        assertEquals("Widget indisponível", (view as TextView).text.toString())
    }
}
