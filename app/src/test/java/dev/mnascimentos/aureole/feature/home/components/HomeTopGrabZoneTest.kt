package dev.mnascimentos.aureole.feature.home.components

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.common.rememberHomeHoldController
import dev.mnascimentos.aureole.feature.home.model.HomeHoldController
import dev.mnascimentos.aureole.feature.home.model.HomeSide
import dev.mnascimentos.aureole.feature.home.model.HomeSideZone
import dev.mnascimentos.aureole.feature.home.model.LocalHomeActions
import dev.mnascimentos.aureole.feature.home.model.createDefaultHomeScreenActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeTopGrabZoneTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `when holding the top zone, should open customize`() {
        var opened = 0
        composeTestRule.setContent {
            AureoleLauncherTheme { HomeTopGrabZone(enabled = true, onCustomize = { opened++ }) }
        }

        composeTestRule.onNodeWithTag(HOME_TOP_GRAB_ZONE_TAG).performTouchInput { longClick(durationMillis = HOLD_MS) }

        assertEquals(1, opened)
    }

    @Test
    fun `when letting go before the waves take the screen, should not open customize`() {
        var opened = 0
        composeTestRule.setContent {
            AureoleLauncherTheme { HomeTopGrabZone(enabled = true, onCustomize = { opened++ }) }
        }

        composeTestRule.onNodeWithTag(HOME_TOP_GRAB_ZONE_TAG).performTouchInput { longClick(durationMillis = 1_000) }

        assertEquals(0, opened)
    }

    @Test
    fun `when holding the top zone, should show the home's waves`() {
        lateinit var controller: HomeHoldController
        composeTestRule.setContent {
            AureoleLauncherTheme {
                controller = rememberHomeHoldController(onCustomize = {}, isTutorial = false)
                CompositionLocalProvider(
                    LocalHomeActions provides createDefaultHomeScreenActions().copy(holdController = controller)
                ) {
                    HomeTopGrabZone(enabled = true, onCustomize = {})
                }
            }
        }

        composeTestRule.onNodeWithTag(HOME_TOP_GRAB_ZONE_TAG).performTouchInput {
            down(center)
            advanceEventTime(900)
            move()
        }

        assertNotNull(controller.ring.center)
    }

    @Test
    fun `when in edit mode, should not draw the top zone`() {
        composeTestRule.setContent {
            AureoleLauncherTheme { HomeTopGrabZone(enabled = false, onCustomize = {}) }
        }

        composeTestRule.onNodeWithTag(HOME_TOP_GRAB_ZONE_TAG).assertDoesNotExist()
    }

    @Test
    fun `when in landscape, should open customize from the side zone too`() {
        var opened = 0
        composeTestRule.setContent {
            AureoleLauncherTheme {
                HomeTopGrabZone(
                    enabled = true,
                    onCustomize = { opened++ },
                    sideZone = HomeSideZone(side = HomeSide.Right, width = 40.dp)
                )
            }
        }

        composeTestRule.onNodeWithTag(HOME_SIDE_GRAB_ZONE_TAG).performTouchInput { longClick(durationMillis = HOLD_MS) }
        composeTestRule.onNodeWithTag(HOME_TOP_GRAB_ZONE_TAG).performTouchInput { longClick(durationMillis = HOLD_MS) }

        assertEquals(2, opened)
    }

    @Test
    fun `when in landscape and edit mode, should draw neither zone`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                HomeTopGrabZone(
                    enabled = false,
                    onCustomize = {},
                    sideZone = HomeSideZone(side = HomeSide.Left, width = 40.dp)
                )
            }
        }

        composeTestRule.onNodeWithTag(HOME_TOP_GRAB_ZONE_TAG).assertDoesNotExist()
        composeTestRule.onNodeWithTag(HOME_SIDE_GRAB_ZONE_TAG).assertDoesNotExist()
    }

    @Test
    fun `when in portrait, should not draw the side zone`() {
        composeTestRule.setContent {
            AureoleLauncherTheme { HomeTopGrabZone(enabled = true, onCustomize = {}) }
        }

        composeTestRule.onNodeWithTag(HOME_SIDE_GRAB_ZONE_TAG).assertDoesNotExist()
    }

    private companion object {
        const val HOLD_MS = 1_400L
    }
}
