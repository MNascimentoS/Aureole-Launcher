package dev.mnascimentos.aureole.feature.home.components.containers

import android.content.ComponentName
import android.graphics.drawable.ColorDrawable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import dev.mnascimentos.aureole.composable.ProvideHomeUiState
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.ContainerItemEntity
import dev.mnascimentos.aureole.core.data.model.ContainerItemType
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.designsystem.model.OVERLAY_PREVIEW_TAG
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.feature.home.components.containers.model.EditContainerScreenParams
import dev.mnascimentos.aureole.feature.home.components.containers.model.GROUP_POSITION_BADGE_TAG
import dev.mnascimentos.aureole.feature.home.components.containers.model.GROUP_PREVIEW_TAG
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupSheetPage
import dev.mnascimentos.aureole.feature.home.model.MainUiState
import dev.mnascimentos.aureole.testing.pressSystemBack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The group preview above "Customize group": always a row, whatever position the group saves, short enough to rise
 * with the sheet and stay pinned on top, with the sheet 16 dp below it; the whole row shrinks to fit many items.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class GroupPreviewPinTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val apps = (1..MANY_ITEMS).map { index ->
        val pkg = "com.example.app$index"
        AppInfo(
            label = "App $index",
            packageName = pkg,
            componentName = ComponentName(pkg, "MainActivity"),
            icon = ColorDrawable(APP_COLOR)
        )
    }

    private fun groupOf(itemCount: Int, orientation: String = UPRIGHT) = ContainerModel(
        id = GROUP_ID,
        orientation = orientation,
        items = apps.take(itemCount).mapIndexed { index, app ->
            ContainerItemEntity(
                id = "item$index",
                panelId = GROUP_ID,
                itemType = ContainerItemType.APP,
                packageName = app.packageName,
                orderIndex = index
            )
        }
    )

    private fun setSheet(panel: ContainerModel, initialPage: GroupSheetPage = GroupSheetPage.Tabs) {
        composeTestRule.setContent {
            AureoleLauncherTheme {
                ProvideHomeUiState(MainUiState(apps = apps)) {
                    EditContainerScreen(
                        params = EditContainerScreenParams(
                            panel = panel,
                            allApps = apps,
                            onDismiss = {},
                            onSave = {},
                            initialPage = initialPage
                        )
                    )
                }
            }
        }
        settle()
    }

    private fun settle() {
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeTestRule.waitForIdle()
    }

    private fun expand() {
        composeTestRule.onNodeWithContentDescription(HANDLE).performCustomAccessibilityActionWithLabel("Expand")
        settle()
    }

    private fun group(): DpRect = composeTestRule.onNodeWithTag(GROUP_PREVIEW_TAG).getUnclippedBoundsInRoot()

    private fun preview(): DpRect = composeTestRule.onNodeWithTag(OVERLAY_PREVIEW_TAG).getUnclippedBoundsInRoot()

    private fun sheetTop(): Dp =
        composeTestRule.onNodeWithContentDescription(HANDLE).getUnclippedBoundsInRoot().top - SHEET_TOP_PADDING

    private fun assertNear(expected: Dp, actual: Dp, tolerance: Dp = TOLERANCE) {
        val miss = (actual - expected).value
        assertTrue("expected $expected, was $actual", miss * miss <= tolerance.value * tolerance.value)
    }

    @Test
    fun `an upright group is drawn as a row, with its position on a badge`() {
        setSheet(groupOf(itemCount = 4))

        val group = group()
        assertTrue("a row is wider than tall: $group", group.width > group.height)
        assertNear(ROW_HEIGHT, group.height)
        composeTestRule.onNodeWithTag(GROUP_POSITION_BADGE_TAG).assertContentDescriptionEquals("Upright")
    }

    @Test
    fun `a group lying down shows Lying down on the badge`() {
        setSheet(groupOf(itemCount = 1, orientation = LYING))

        composeTestRule.onNodeWithTag(GROUP_POSITION_BADGE_TAG).assertContentDescriptionEquals("Lying down")
    }

    @Test
    fun `the row keeps its full size with 1 item`() {
        setSheet(groupOf(itemCount = 1))
        val one = group()
        composeTestRule.onNodeWithText("App 1").assertExists()

        assertNear(ROW_HEIGHT, one.height)
        assertTrue(one.width < ROOM_WIDTH)
    }

    @Test
    fun `the row keeps its full size with 4 items, wider than with 1 and still inside the room`() {
        setSheet(groupOf(itemCount = FEW_ITEMS))
        val four = group()
        composeTestRule.onNodeWithText("App $FEW_ITEMS").assertExists()

        assertNear(ROW_HEIGHT, four.height)
        assertTrue("4 items and the plus slot fit the room: $four", four.width <= ROOM_WIDTH + TOLERANCE)
        assertTrue("the row grows with its items: $four", four.width > ROW_HEIGHT * 2)
    }

    @Test
    fun `eight items and the plus slot fit the width in one shorter row`() {
        setSheet(groupOf(itemCount = MANY_ITEMS))

        val group = group()
        assertTrue("never wider than the room: $group", group.width <= ROOM_WIDTH + TOLERANCE)
        // The items shrink with the row: 60 dp at full size, about 35 dp here.
        val icon = ICON * ((group.height - OUTLINE_PADDING) / (ROW_HEIGHT - OUTLINE_PADDING))
        assertNear(MANY_ITEMS_ICON, icon, MANY_ITEMS_TOLERANCE)
    }

    @Test
    fun `expanded, the preview rises to the top and the sheet stops 16 dp below it`() {
        setSheet(groupOf(itemCount = 4))
        val restTop = preview().top

        expand()

        assertTrue("the preview rose: $restTop → ${preview().top}", preview().top < restTop)
        assertNear(TOP_LIMIT, preview().top)
        assertNear(PREVIEW_GAP, sheetTop() - preview().bottom)
    }

    @Test
    fun `New folder opens expanded with the whole preview on top`() {
        setSheet(groupOf(itemCount = 4), initialPage = GroupSheetPage.NewFolder)

        assertTrue("the preview is not cut: ${preview()}", preview().top >= TOP_LIMIT - TOLERANCE)
        assertNear(PREVIEW_GAP, sheetTop() - preview().bottom)
        assertNear(ROW_HEIGHT, group().height)
    }

    @Test
    fun `the pages have no back arrow and the system back returns to the tab`() {
        setSheet(groupOf(itemCount = 1))

        composeTestRule.onNodeWithContentDescription(ADD_APP).performSemanticsAction(SemanticsActions.OnClick)
        settle()
        composeTestRule.onNodeWithText("Add apps").assertExists()
        composeTestRule.onNodeWithContentDescription("Back").assertDoesNotExist()
        composeTestRule.pressSystemBack()
        settle()
        composeTestRule.onNodeWithText("Items").assertExists()

        composeTestRule.onNodeWithContentDescription(ADD_FOLDER).performSemanticsAction(SemanticsActions.OnClick)
        settle()
        composeTestRule.onNodeWithText("New folder").assertExists()
        composeTestRule.onNodeWithContentDescription("Back").assertDoesNotExist()
        composeTestRule.pressSystemBack()
        settle()
        composeTestRule.onNodeWithText("Items").assertExists()
    }

    @Test
    fun `a tab of another height resizes the sheet on a spring, never in one frame`() {
        setSheet(groupOf(itemCount = 1))
        val before = sheetTop()
        composeTestRule.mainClock.autoAdvance = false

        composeTestRule.onNodeWithText("Layout").performClick()
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.mainClock.advanceTimeByFrame()
        val early = sheetTop()
        composeTestRule.mainClock.advanceTimeBy(SETTLE_MS)
        val after = sheetTop()

        assertTrue("the tab changes the height: $before → $after", (after - before).value.let { it * it } > 1f)
        val isBetween = if (after < before) early > after && early <= before else early < after && early >= before
        assertTrue("the first frames are on the way: $before → $early → $after", isBetween)
    }

    @Test
    @Config(qualifiers = "w891dp-h411dp")
    fun `in landscape the preview is a column that stays put as the sheet scrolls`() {
        setSheet(groupOf(itemCount = 4, orientation = LYING))
        val atRest = group()
        assertTrue("a column is taller than wide: $atRest", atRest.height > atRest.width)
        composeTestRule.onNodeWithTag(GROUP_POSITION_BADGE_TAG).assertContentDescriptionEquals("Lying down")

        composeTestRule.onNodeWithContentDescription(ADD_APP).performTouchInput { swipeUp() }
        settle()

        assertEquals(atRest, group())
    }

    @Test
    fun `when the Layout tab opens, should fit above the tabs without scrolling`() {
        setSheet(groupOf(FEW_ITEMS))
        composeTestRule.onNodeWithText("Layout").performClick()
        settle()

        val last = composeTestRule.onNodeWithText("Fill the whole cell").getUnclippedBoundsInRoot()
        val tabs = composeTestRule.onNodeWithText("Appearance").getUnclippedBoundsInRoot()
        assertTrue("the switch ends at ${last.bottom}, the tabs start at ${tabs.top}", last.bottom <= tabs.top)
    }

    private companion object {
        const val FEW_ITEMS = 4
        const val GROUP_ID = "group"
        const val UPRIGHT = "Vertical"
        const val LYING = "Horizontal"
        const val HANDLE = "Close"
        const val ADD_APP = "Opens with one tap"
        const val ADD_FOLDER = "Several apps in one place"
        const val MANY_ITEMS = 8
        const val SETTLE_MS = 1_500L
        const val APP_COLOR = 0xFF1B65C0.toInt()

        /** Robolectric draws no status bar: the top of the safe area is the top of the screen. */
        val TOP_LIMIT = 0.dp
        val PREVIEW_GAP = 16.dp

        /** 60 dp items with the padding they have on the home, and the 8 dp inside the dashed outline. */
        val ROW_HEIGHT = 88.dp
        val ICON = 60.dp
        val OUTLINE_PADDING = 16.dp
        val MANY_ITEMS_ICON = 35.dp
        val MANY_ITEMS_TOLERANCE = 4.dp

        /** 411 dp minus 24 dp on each side. */
        val ROOM_WIDTH = 363.dp
        val TOLERANCE = 2.dp
        val SHEET_TOP_PADDING = 4.dp
    }
}
