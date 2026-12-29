package dev.mnascimentos.aureole.feature.home.components.containers

import android.content.ComponentName
import android.graphics.drawable.ColorDrawable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.ContainerItemEntity
import dev.mnascimentos.aureole.core.data.model.ContainerItemSpacing
import dev.mnascimentos.aureole.core.data.model.ContainerItemType
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_SLIDE_MS
import dev.mnascimentos.aureole.core.designsystem.palette.frostbitePalette
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.containers.model.EditContainerScreenParams
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.testing.pressSystemBack
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** "Customize group": tabs at the foot, pages in place and the tips of the first group. */
@RunWith(RobolectricTestRunner::class)
class GroupSheetScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val app = AppInfo(
        label = APP_LABEL,
        packageName = APP_PACKAGE,
        componentName = ComponentName(APP_PACKAGE, "MainActivity"),
        icon = ColorDrawable(APP_COLOR)
    )
    private var tipsSeen = 0
    private val saved = mutableListOf<ContainerModel>()

    private fun setSheet(
        isNew: Boolean,
        areTipsSeen: Boolean = false,
        uiState: MainUiState = MainUiState(),
        panel: ContainerModel = ContainerModel(id = "group")
    ) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                ProvideHomeUiState(uiState) {
                    EditContainerScreen(
                        params = EditContainerScreenParams(
                            panel = panel,
                            allApps = listOf(app),
                            onDismiss = {},
                            onSave = { saved += it },
                            isNew = isNew,
                            areTipsSeen = areTipsSeen,
                            onTipsSeen = { tipsSeen++ }
                        )
                    )
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(OPEN_MS)
        composeTestRule.waitForIdle()
    }

    @Test
    fun `when a group is opened again, should show the tabs and no tip`() {
        setSheet(isNew = false)

        composeTestRule.onNodeWithText("Customize group").assertIsDisplayed()
        composeTestRule.onNodeWithText("Items").assertIsDisplayed()
        composeTestRule.onNodeWithText("Layout").assertIsDisplayed()
        composeTestRule.onNodeWithText("Appearance").assertIsDisplayed()
        composeTestRule.onNodeWithText("Skip tips").assertDoesNotExist()
        composeTestRule.onNodeWithText(SAVED_HINT).assertDoesNotExist()
    }

    @Test
    fun `when the onboarding runs, should show the saved notice on the Items tab`() {
        setSheet(
            isNew = false,
            uiState = MainUiState(onboarding = OnboardingUiState(stage = OnboardingStage.CHECKLIST))
        )

        composeTestRule.onNodeWithText(SAVED_HINT).assertExists()
    }

    @Test
    fun `when the first group opens, should show tip 1 and save the skip`() {
        setSheet(isNew = true)

        composeTestRule.onNodeWithText("This is your app & folder group").assertIsDisplayed()
        composeTestRule.onNodeWithText("Skip tips").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("This is your app & folder group").assertDoesNotExist()
        assertEquals(1, tipsSeen)
    }

    @Test
    fun `when an app is added from tip 1, should go on to tip 2`() {
        setSheet(isNew = true)

        // By semantics: in the small Robolectric screen the button may sit below the sheet's visible part.
        composeTestRule.onNodeWithText("Add app").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Tap to put in the group").assertExists()
        composeTestRule.onNodeWithText(APP_LABEL).performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("1 item in the group").assertExists()
        // No back arrow on the page: the system back returns to the tab.
        composeTestRule.pressSystemBack()

        composeTestRule.onNodeWithText("Done, the group is already on the home").assertExists()
        composeTestRule.onNodeWithContentDescription("Remove $APP_LABEL", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `when the Add tiles are tapped, should open Add apps, New folder and Quick button`() {
        setSheet(isNew = false)

        composeTestRule.onNodeWithContentDescription(
            "Opens with one tap"
        ).performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Add apps").assertExists()
        composeTestRule.pressSystemBack()

        composeTestRule.onNodeWithContentDescription(
            "Several apps in one place"
        ).performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("New folder").assertExists()
        composeTestRule.pressSystemBack()

        composeTestRule.onNodeWithContentDescription(
            "Flashlight, Wi-Fi and more"
        ).performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Quick button").assertExists()
    }

    @Test
    fun `when the tabs change, should show the layout and the appearance`() {
        setSheet(isNew = false)

        composeTestRule.onNodeWithText("Layout").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Upright").assertIsDisplayed()
        composeTestRule.onNodeWithText("Lying down").assertIsDisplayed()
        composeTestRule.onNodeWithText("Your changes are saved automatically when you close").assertDoesNotExist()

        composeTestRule.onNodeWithText("Appearance").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Group background").assertIsDisplayed()
        composeTestRule.onNodeWithText("Group background").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(COLOR_PAGE_ONLY_TEXT).assertIsDisplayed()
    }

    @Test
    fun `when the Layout segments are tapped, should save position, alignment and spacing on close`() {
        setSheet(isNew = false, panel = ContainerModel(id = "group", orientation = "Vertical"))
        composeTestRule.onNodeWithText("Layout").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Upright").assertIsSelected()

        listOf("Lying down", "Right", "Wide").forEach {
            composeTestRule.onNodeWithText(it).performSemanticsAction(SemanticsActions.OnClick)
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText(it).assertIsSelected()
        }
        composeTestRule.onNodeWithText("Where the items sit inside the group's space").assertDoesNotExist()
        composeTestRule.pressSystemBack()

        val group = saved.last()
        assertEquals("Horizontal", group.orientation)
        assertEquals("Bottom", group.position)
        assertEquals(ContainerItemSpacing.WIDE, group.itemSpacing)
    }

    @Test
    fun `when a Layout segment is touched outside its drawing, should still take the 48 dp touch`() {
        setSheet(isNew = false, panel = ContainerModel(id = "group", orientation = "Vertical"))
        composeTestRule.onNodeWithText("Layout").performClick()
        composeTestRule.waitForIdle()

        // The segment is drawn 36 dp tall: 5 dp above it is still inside the 48 dp around its centre.
        composeTestRule.onNodeWithText("Lying down").performTouchInput { click(Offset(centerX, -5.dp.toPx())) }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Lying down").assertIsSelected()
    }

    @Test
    fun `when a color is picked, the color page stays open and the system back returns to the tab`() {
        setSheet(isNew = false)
        composeTestRule.onNodeWithText("Appearance").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Group background").performClick()
        composeTestRule.waitForIdle()

        // The palettes come after the line of "None", Glass and Solid: below the fold of the test window.
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(frostbitePalette.name))
        composeTestRule.onNodeWithText(frostbitePalette.name).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(frostbitePalette.name).assertIsDisplayed()

        composeTestRule.pressSystemBack()
        composeTestRule.onNodeWithText(COLOR_PAGE_ONLY_TEXT).assertDoesNotExist()
        composeTestRule.onNodeWithText("Group background").assertIsDisplayed()
    }

    @Test
    fun `the page of the group background has Glass and Solid on the line of None, as the card of the clock`() {
        setSheet(isNew = false)
        composeTestRule.onNodeWithText("Appearance").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Group background").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Glass").assertIsDisplayed()
        composeTestRule.onNodeWithText("Solid").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("GROUP COLOR", ignoreCase = true).assertExists()
    }

    @Test
    fun `the color page slides in over the Appearance tab and back`() {
        setSheet(isNew = false)
        composeTestRule.onNodeWithText("Appearance").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.autoAdvance = false

        composeTestRule.onNodeWithText("Group background").performClick()
        composeTestRule.mainClock.advanceTimeBy(SHEET_PAGE_SLIDE_MS / 2L)
        composeTestRule.onNodeWithText(COLOR_PAGE_ONLY_TEXT).assertExists()
        composeTestRule.onNodeWithText("Items").assertExists()

        composeTestRule.mainClock.advanceTimeBy(SHEET_PAGE_SLIDE_MS.toLong() + FRAME_MS)
        composeTestRule.onNodeWithText("Items").assertDoesNotExist()
        composeTestRule.pressSystemBack()
        composeTestRule.mainClock.advanceTimeBy(SHEET_PAGE_SLIDE_MS.toLong() + FRAME_MS)
        // The body of the page leaves a few frames after its header.
        composeTestRule.mainClock.advanceTimeBy(SHEET_PAGE_SLIDE_MS.toLong())
        composeTestRule.onNodeWithText(COLOR_PAGE_ONLY_TEXT).assertDoesNotExist()
        composeTestRule.onNodeWithText("Items").assertIsDisplayed()
    }

    @Test
    fun `when a folder of the group is tapped, should open its folder sheet in the sheet`() {
        val folder = AppFolder(id = "folder", panelId = "group", name = "Misc", appPackageNames = listOf(APP_PACKAGE))
        val item = ContainerItemEntity(
            id = "item",
            panelId = "group",
            itemType = ContainerItemType.FOLDER,
            folderId = folder.id
        )
        setSheet(isNew = false, panel = ContainerModel(id = "group", folders = listOf(folder), items = listOf(item)))

        composeTestRule.onNodeWithText("Misc").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()

        // The folder sheet opens on its apps; the look is the other tab.
        composeTestRule.onNodeWithText("Folder color").assertDoesNotExist()
        composeTestRule.onNodeWithText("Look").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Folder color").assertExists()
    }

    private companion object {
        const val OPEN_MS = 500L
        const val FRAME_MS = 32L
        const val SAVED_HINT = "Your changes are saved automatically when you close"
        const val APP_LABEL = "Camera"
        const val APP_PACKAGE = "com.example.camera"
        const val APP_COLOR = 0xFF1B65C0.toInt()

        /** A fill tile: only the color page has it. */
        const val COLOR_PAGE_ONLY_TEXT = "Glass"
    }
}
