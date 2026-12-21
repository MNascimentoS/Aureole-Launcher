package dev.mnascimentos.aureole.feature.home.components.minihome

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.minihome.model.MiniHomeBackdrop
import dev.mnascimentos.aureole.composable.sheets.ThemePreviewOverlay
import dev.mnascimentos.aureole.composable.sheets.model.ThemePreviewOverlayParams
import dev.mnascimentos.aureole.composable.sheets.model.ThemePreviewState
import dev.mnascimentos.aureole.composable.widgets.WIDGET_PLACEHOLDER_TAG
import dev.mnascimentos.aureole.composable.widgets.WidgetPlaceholder
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleThemeConfig
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The miniature of the home the user built, and the previews that show it in place of the sample. */
@RunWith(RobolectricTestRunner::class)
class HomeMiniatureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val home = MainUiState(
        gridItems = listOf(LauncherItemState(id = "clock", type = LauncherItemType.CLOCK, colSpan = 2, rowSpan = 2))
    )

    @Test
    fun `when the home has items, should draw the miniature with them`() {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                CompositionLocalProvider(LocalHomeUiState provides home) {
                    HomeMiniature(backdrop = MiniHomeBackdrop())
                }
            }
        }

        composeTestRule.onNodeWithTag(HOME_MINIATURE_TAG).assertIsDisplayed()
    }

    @Test
    fun `when a widget is drawn as a box, should show the placeholder`() {
        composeTestRule.setContent { AureoleLauncherTheme { WidgetPlaceholder() } }

        composeTestRule.onNodeWithTag(WIDGET_PLACEHOLDER_TAG).assertExists()
        composeTestRule.onNodeWithText("Widgets").assertExists()
    }

    @Test
    fun `when the sheet is over the home, should preview the theme on the home and not on the sample`() {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalHomeUiState provides home) { PaletteOverlay() }
        }

        composeTestRule.onNodeWithTag(HOME_MINIATURE_TAG).assertExists()
    }

    @Test
    fun `when there is no home behind the sheet, should keep the sample`() {
        composeTestRule.setContent { PaletteOverlay() }

        composeTestRule.onNodeWithTag(HOME_MINIATURE_TAG).assertDoesNotExist()
    }

    @Composable
    private fun PaletteOverlay() {
        ThemePreviewOverlay(
            params = ThemePreviewOverlayParams(
                title = "Palette",
                base = AureoleThemeConfig(darkTheme = true),
                pending = ThemePreviewState(),
                isChanged = { false },
                onCommit = {},
                onDismissRequest = {}
            )
        ) {}
    }
}
