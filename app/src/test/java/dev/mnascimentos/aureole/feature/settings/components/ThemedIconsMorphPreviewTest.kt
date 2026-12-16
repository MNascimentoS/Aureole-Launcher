package dev.mnascimentos.aureole.feature.settings.components

import android.content.ComponentName
import android.graphics.drawable.ColorDrawable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AppMotion
import dev.mnascimentos.aureole.feature.settings.SettingsNavGraph
import dev.mnascimentos.aureole.feature.settings.model.SettingsScreenActions
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState
import dev.mnascimentos.aureole.feature.settings.model.ThemedIconsPreviewMetrics
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Longer than the fade of the preview above the sheet. */
private const val PREVIEW_FADE_MS = 600L

/** The preview of "Themed icons": the apps it picks, the row, and when it shows above the Appearance list. */
@RunWith(RobolectricTestRunner::class)
class ThemedIconsMorphPreviewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun app(packageName: String, label: String = packageName) = AppInfo(
        label = label,
        packageName = packageName,
        componentName = ComponentName(packageName, "$packageName.Main"),
        icon = ColorDrawable()
    )

    private val apps = listOf(app("notes", "Notes"), app("dialer", "Phone"), app("camera", "Camera"))

    @After
    fun tearDown() {
        AppMotion.isDisabled = false
    }

    @Test
    fun `when picking the apps, should give the installed ones of the shortcuts first, then A to Z`() {
        val picked = apps.themedIconsPreviewApps(listOf(listOf("dialer"), listOf("not.installed")))

        assertEquals(listOf("dialer", "camera", "notes"), picked.map { it.packageName })
    }

    @Test
    fun `when the switch flips with the row on screen, should run and reverse without leaving it`() {
        var isThemed by mutableStateOf(false)
        composeTestRule.setContent {
            AureoleLauncherTheme { ThemedIconsMorphPreview(apps = apps, isThemed = isThemed) }
        }
        composeTestRule.mainClock.autoAdvance = false

        isThemed = true
        composeTestRule.mainClock.advanceTimeBy(ThemedIconsPreviewMetrics.PULSE_MS / 2L)
        isThemed = false
        composeTestRule.mainClock.advanceTimeBy(ThemedIconsPreviewMetrics.STAY_MS)

        composeTestRule.onNodeWithTag(THEMED_ICONS_PREVIEW_TAG).assertExists()
    }

    @Test
    fun `when the animations are off, should swap the icons with no motion`() {
        AppMotion.isDisabled = true
        var isThemed by mutableStateOf(false)
        composeTestRule.setContent {
            AureoleLauncherTheme { ThemedIconsMorphPreview(apps = apps, isThemed = isThemed, startsSettled = true) }
        }

        isThemed = true
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(THEMED_ICONS_PREVIEW_TAG).assertExists()
    }

    @Test
    fun `when Themed icons is tapped on the Appearance list, should show the preview and take it away by itself`() {
        var uiState by mutableStateOf(SettingsUiState(allApps = apps))
        val actions = SettingsScreenActions(
            onToggleThemedAppIcons = {
                uiState = uiState.copy(isThemedAppIconsEnabled = !uiState.isThemedAppIconsEnabled)
            }
        )
        composeTestRule.setContent {
            AureoleLauncherTheme { SettingsNavGraph(uiState = uiState, actions = actions) }
        }
        composeTestRule.onNodeWithText("Appearance").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(THEMED_ICONS_PREVIEW_TAG).assertDoesNotExist()

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithText("Themed icons").performClick()
        composeTestRule.mainClock.advanceTimeBy(PREVIEW_FADE_MS)
        composeTestRule.onNodeWithTag(THEMED_ICONS_PREVIEW_TAG).assertExists()

        composeTestRule.mainClock.advanceTimeBy(ThemedIconsPreviewMetrics.STAY_MS + PREVIEW_FADE_MS)
        composeTestRule.onNodeWithTag(THEMED_ICONS_PREVIEW_TAG).assertDoesNotExist()
    }
}
