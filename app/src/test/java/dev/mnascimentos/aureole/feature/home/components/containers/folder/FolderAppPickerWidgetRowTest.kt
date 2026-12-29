package dev.mnascimentos.aureole.feature.home.components.containers.folder

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.core.graphics.drawable.toDrawable
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderWidgetRowParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderWidgetThumb
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FolderAppPickerWidgetRowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `without widgets the row says where they show and the plus opens the picker`() {
        var added = 0
        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderAppPickerWidgetRow(
                    params = FolderWidgetRowParams(widgets = emptyList(), onAdd = { added++ }, onRemove = {})
                )
            }
        }

        composeTestRule.onNodeWithText("Add widget").assertIsDisplayed()
        composeTestRule.onNodeWithText("Shows on top of the apps").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Add widget").performClick()

        assertEquals(1, added)
    }

    @Test
    fun `with widgets the row counts them and a thumbnail takes its widget out`() {
        val removed = mutableListOf<Int>()
        composeTestRule.setContent {
            AureoleLauncherTheme {
                FolderAppPickerWidgetRow(
                    params = FolderWidgetRowParams(
                        widgets = listOf(
                            FolderWidgetThumb(
                                widgetId = 7,
                                label = "Weather",
                                preview = 0xFF1B65C0.toInt().toDrawable()
                            ),
                            FolderWidgetThumb(widgetId = 9, label = "")
                        ),
                        onAdd = {},
                        onRemove = { removed += it }
                    )
                )
            }
        }

        composeTestRule.onNodeWithText("2 widgets").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Weather").performClick()
        composeTestRule.onAllNodes(hasClickLabel("Remove Widget from the folder"))[0]
            .performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(listOf(7, 9), removed)
    }

    private fun hasClickLabel(label: String) = SemanticsMatcher("click label $label") { node ->
        node.config.getOrNull(SemanticsActions.OnClick)?.label == label
    }
}
