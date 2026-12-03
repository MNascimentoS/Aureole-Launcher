package dev.mnascimentos.aureole.composable.colorpage

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageGridParams
import dev.mnascimentos.aureole.composable.colorpage.model.ColorPageTile
import dev.mnascimentos.aureole.composable.colorpage.model.cardColorTiles
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorEntry
import dev.mnascimentos.aureole.composable.sheets.model.ComponentColorRole
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRole
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleThemeConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The color page grid: "None" above the label, one mark at a time, Theme read as its name (RF-13, RF-14). */
@RunWith(RobolectricTestRunner::class)
class ColorPageGridTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val themeRef = ThemeColorRef.Role(ThemeColorRole.SURFACE)
    private val picked = mutableListOf<ColorPageTile>()

    private fun setGrid(hasNone: Boolean, markedKey: String, isDarkTheme: Boolean = true) {
        composeTestRule.setContent {
            AureoleLauncherTheme(config = AureoleThemeConfig(darkTheme = isDarkTheme)) {
                ColorPageGrid(
                    params = ColorPageGridParams(
                        label = "Card color",
                        role = ComponentColorRole.CARD,
                        tiles = cardColorTiles(null, themeRef, isDarkTheme),
                        hasNone = hasNone,
                        markedKey = markedKey,
                        themeColor = Color.Gray,
                        onSelect = { picked += it }
                    )
                )
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `with None, it sits above the section label and is the one marked tile`() {
        setGrid(hasNone = true, markedKey = ColorPageTile.None.key)

        val none = composeTestRule.onNode(hasText("None") and isSelectable()).fetchSemanticsNode()
        val label = composeTestRule.onNodeWithText("CARD COLOR").fetchSemanticsNode()
        assertTrue(none.boundsInRoot.bottom <= label.boundsInRoot.top)
        assertEquals(1, composeTestRule.onAllNodes(isSelected()).fetchSemanticsNodes().size)
        composeTestRule.onNode(hasContentDescription("Theme") and isSelectable()).assertIsNotSelected()
    }

    @Test
    fun `picking a tile reports it, in the light theme too`() {
        setGrid(hasNone = true, markedKey = ComponentColorEntry.Theme.key, isDarkTheme = false)

        composeTestRule.onNode(hasContentDescription("Theme") and isSelectable()).assertIsSelected()
        composeTestRule.onNode(hasText("None") and isSelectable()).performClick()

        assertEquals(listOf<ColorPageTile>(ColorPageTile.None), picked)
    }

    @Test
    fun `without None, the label stays and the grid starts with Theme, read as its name`() {
        setGrid(hasNone = false, markedKey = ComponentColorEntry.Theme.key)

        composeTestRule.onNodeWithText("CARD COLOR").fetchSemanticsNode()
        assertEquals(0, composeTestRule.onAllNodes(hasText("None") and isSelectable()).fetchSemanticsNodes().size)
        composeTestRule.onNode(hasContentDescription("Theme") and isSelectable()).assertIsSelected()
    }
}
