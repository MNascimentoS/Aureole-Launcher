package dev.mnascimentos.aureole.feature.home.components.containers.folder

import android.content.ComponentName
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toDrawable
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.composable.widgets.WIDGET_PLACEHOLDER_TAG
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDimens
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderPopupActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderPopupMetrics
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.OpenedFolderPopupConfig
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.OpenedFolderWidgetMetrics
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The opened folder with widgets on top of its apps, in grid and in list mode. Without a host, boxes stand in. */
@RunWith(RobolectricTestRunner::class)
class OpenedFolderWidgetTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val app = AppInfo(
        label = "Test App",
        packageName = "com.example.test",
        componentName = ComponentName("com.example.test", "MainActivity"),
        icon = 0xFF1B65C0.toInt().toDrawable()
    )

    private fun open(folder: AppFolder) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                ProvideHomeUiState(MainUiState()) {
                    OpenedFolderPopup(
                        config = OpenedFolderPopupConfig(
                            folder = folder,
                            allApps = listOf(app),
                            actions = FolderPopupActions(onDismiss = {}, onAppClick = {})
                        )
                    )
                }
            }
        }
    }

    @Test
    fun `grid folder shows its widget above the apps`() {
        open(
            AppFolder(
                id = "f",
                name = "Tools",
                appPackageNames = listOf(app.packageName),
                widgetIds = listOf(7),
                displayAsGrid = true
            )
        )

        composeTestRule.onAllNodesWithTag(WIDGET_PLACEHOLDER_TAG).assertCountEquals(1)
        composeTestRule.onNodeWithText("Test App").assertIsDisplayed()
    }

    @Test
    fun `list folder shows its widget above the apps`() {
        open(
            AppFolder(
                id = "f",
                name = "Tools",
                appPackageNames = listOf(app.packageName),
                widgetIds = listOf(7),
                opensExpanded = false
            )
        )

        composeTestRule.onAllNodesWithTag(WIDGET_PLACEHOLDER_TAG).assertCountEquals(1)
        composeTestRule.onNodeWithText("Test App").assertIsDisplayed()
    }

    @Test
    fun `list folder with widgets keeps the list width and a 140 dp carousel 16 dp from each side`() {
        open(
            AppFolder(
                id = "f",
                name = "Tools",
                appPackageNames = listOf(app.packageName),
                widgetIds = listOf(7),
                opensExpanded = false
            )
        )

        composeTestRule.onAllNodesWithTag(WIDGET_PLACEHOLDER_TAG)[0]
            .assertWidthIsEqualTo(FolderPopupMetrics.WidthMax - AureoleDimens().medium * 2)
            .assertHeightIsEqualTo(OpenedFolderWidgetMetrics.LIST_HEIGHT_DP.dp)
    }

    @Test
    fun `grid folder with only a widget has no empty hint`() {
        open(AppFolder(id = "f", name = "Tools", widgetIds = listOf(7), displayAsGrid = true))

        composeTestRule.onAllNodesWithTag(WIDGET_PLACEHOLDER_TAG).assertCountEquals(1)
        composeTestRule.onAllNodesWithText("No apps in the folder.").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Add apps").assertCountEquals(0)
    }

    @Test
    fun `list folder with only a widget has no empty hint`() {
        open(AppFolder(id = "f", name = "Tools", widgetIds = listOf(7), opensExpanded = false))

        composeTestRule.onAllNodesWithTag(WIDGET_PLACEHOLDER_TAG).assertCountEquals(1)
        composeTestRule.onAllNodesWithText("No apps in folder").assertCountEquals(0)
    }

    @Test
    fun `grid folder without widgets nor apps keeps the empty hint`() {
        open(AppFolder(id = "f", name = "Tools", displayAsGrid = true))

        composeTestRule.onAllNodesWithTag(WIDGET_PLACEHOLDER_TAG).assertCountEquals(0)
        composeTestRule.onNodeWithText("Add apps").assertIsDisplayed()
    }

    @Test
    fun `grid folder with a widget has no title`() {
        open(AppFolder(id = "f", name = "Tools", widgetIds = listOf(7), displayAsGrid = true))

        composeTestRule.onAllNodesWithText("Tools").assertCountEquals(0)
    }

    @Test
    fun `list folder with a widget has no title`() {
        open(
            AppFolder(
                id = "f",
                name = "Tools",
                appPackageNames = listOf(app.packageName),
                widgetIds = listOf(7, 8),
                opensExpanded = false
            )
        )

        composeTestRule.onAllNodesWithText("Tools").assertCountEquals(0)
    }

    @Test
    fun `folders without widgets keep their title`() {
        open(AppFolder(id = "f", name = "Tools", appPackageNames = listOf(app.packageName), displayAsGrid = true))

        composeTestRule.onNodeWithText("Tools").assertIsDisplayed()
    }
}
