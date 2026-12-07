package dev.mnascimentos.aureole.feature.home.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.model.HomeSide
import dev.mnascimentos.aureole.feature.home.model.HomeSideZone
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeTopGrabZoneTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `when long pressing the top zone, should open customize`() {
        var opened = 0
        composeTestRule.setContent {
            AureoleLauncherTheme { HomeTopGrabZone(enabled = true, onLongPress = { opened++ }) }
        }

        composeTestRule.onNodeWithTag(HOME_TOP_GRAB_ZONE_TAG).performTouchInput { longClick() }

        assertEquals(1, opened)
    }

    @Test
    fun `when in edit mode, should not draw the top zone`() {
        composeTestRule.setContent {
            AureoleLauncherTheme { HomeTopGrabZone(enabled = false, onLongPress = {}) }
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
                    onLongPress = { opened++ },
                    sideZone = HomeSideZone(side = HomeSide.Right, width = 40.dp)
                )
            }
        }

        composeTestRule.onNodeWithTag(HOME_SIDE_GRAB_ZONE_TAG).performTouchInput { longClick() }
        composeTestRule.onNodeWithTag(HOME_TOP_GRAB_ZONE_TAG).performTouchInput { longClick() }

        assertEquals(2, opened)
    }

    @Test
    fun `when in landscape and edit mode, should draw neither zone`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                HomeTopGrabZone(
                    enabled = false,
                    onLongPress = {},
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
            AureoleLauncherTheme { HomeTopGrabZone(enabled = true, onLongPress = {}) }
        }

        composeTestRule.onNodeWithTag(HOME_SIDE_GRAB_ZONE_TAG).assertDoesNotExist()
    }
}
