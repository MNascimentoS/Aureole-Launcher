package dev.mnascimentos.aureole.feature.home.components.overlays.extensions

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.overlays.CustomizeBottomSheet
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeSheetOptions
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CustomizeToSettingsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val home = object : LifecycleOwner {
        override val lifecycle = LifecycleRegistry(this)
    }
    private var opened = 0
    private val dismissed = mutableIntStateOf(0)

    private fun show() {
        home.lifecycle.currentState = Lifecycle.State.RESUMED
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides home) {
                AureoleLauncherTheme {
                    CustomizeBottomSheet(
                        uiState = MainUiState(),
                        actions = createDefaultHomeScreenActions().copy(onSettingsClick = { opened++ }),
                        onDismissRequest = { dismissed.intValue++ },
                        options = CustomizeSheetOptions(settings = {})
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Settings").performScrollTo()
    }

    private fun homeGoesTo(state: Lifecycle.State) {
        composeTestRule.runOnUiThread { home.lifecycle.currentState = state }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `Settings opens once over the sheet, which goes only when the home is covered (D-54)`() {
        show()

        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.onNodeWithText("Settings").performClick()
        homeGoesTo(Lifecycle.State.STARTED)

        assertEquals(1, opened)
        composeTestRule.onNodeWithText("Customize").assertIsDisplayed()
        assertEquals(0, dismissed.intValue)

        homeGoesTo(Lifecycle.State.CREATED)
        assertEquals(1, dismissed.intValue)
    }

    @Test
    fun `leaving the home another way keeps the sheet, and coming back lets Settings open again`() {
        show()
        homeGoesTo(Lifecycle.State.CREATED)
        assertEquals(0, dismissed.intValue)

        homeGoesTo(Lifecycle.State.RESUMED)
        composeTestRule.onNodeWithText("Settings").performClick()
        homeGoesTo(Lifecycle.State.STARTED)
        homeGoesTo(Lifecycle.State.RESUMED)
        composeTestRule.onNodeWithText("Settings").performClick()

        assertEquals(2, opened)
    }
}
