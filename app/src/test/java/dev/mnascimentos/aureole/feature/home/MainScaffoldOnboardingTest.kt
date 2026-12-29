package dev.mnascimentos.aureole.feature.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import dev.mnascimentos.aureole.composable.LocalHomeAreaStates
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.designsystem.model.LocalLeftHanded
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.model.HomeAreas
import dev.mnascimentos.aureole.feature.home.model.HomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import dev.mnascimentos.aureole.feature.home.model.toAreaStates
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainScaffoldOnboardingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun render(stage: OnboardingStage, actions: HomeScreenActions = createDefaultHomeScreenActions()) {
        val uiState = MainUiState(isLoading = false, onboarding = OnboardingUiState(stage = stage))
        val uiStateAreas = HomeAreas(uiState, drawer = DrawerUiState(isSwipeUpAllAppsEnabled = true))
        composeTestRule.setContent {
            AureoleLauncherTheme {
                CompositionLocalProvider(
                    LocalHomeUiState provides uiState,
                    LocalHomeAreaStates provides uiStateAreas.toAreaStates(),
                    LocalLeftHanded provides uiStateAreas.system.isLeftHandedMode,
                    LocalHomeActions provides actions
                ) {
                    MainScaffold(appWidgetHost = null, onWidgetSelected = {})
                }
            }
        }
    }

    @Test
    fun `when the tour starts, should welcome the user above the home`() {
        render(OnboardingStage.WELCOME)

        composeTestRule.onNodeWithText("Welcome to Aureole").assertExists()
    }

    @Test
    fun `when the tour is over, should show no onboarding`() {
        render(OnboardingStage.COMPLETED)

        composeTestRule.onNodeWithText("Welcome to Aureole").assertDoesNotExist()
        composeTestRule.onNodeWithText("Swipe up").assertDoesNotExist()
    }

    @Test
    fun `when the gesture coach is shown, a swipe up should still open the apps`() {
        var drawerOpened = false
        val actions = createDefaultHomeScreenActions().copy(onAllAppsDrawerOpen = { drawerOpened = true })
        render(OnboardingStage.GESTURES, actions)
        composeTestRule.onNodeWithText("Swipe up").assertExists()

        composeTestRule.onRoot().performTouchInput { swipeUp(startY = centerY, endY = 0f) }
        // The drawer follows the finger and settles in an animation before it opens.
        composeTestRule.waitForIdle()

        assertTrue(drawerOpened)
    }
}
