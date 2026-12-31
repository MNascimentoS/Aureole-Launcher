package dev.mnascimentos.aureole.gestures

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.mnascimentos.aureole.MainActivity
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.feature.home.grid.extensions.enterGridEditMode
import dev.mnascimentos.aureole.feature.home.grid.gridCellTag
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/**
 * Dragging a component of the home with a real finger in edit mode: dropped on a free cell it stays there, saved and
 * after the Activity is made again; dropped on another component or past the edge of the grid it goes back.
 */
@RunWith(AndroidJUnit4::class)
class DragOnGridGestureTest {

    private val scenario = GestureScenarioRule()
    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(scenario).around(compose)

    private val seededGroup: LauncherItemState = GestureScenario.gridItems.first { it.id == GestureScenario.GROUP_ID }

    private val group: LauncherItemState
        get() = compose.activity.viewModel.uiState.value.gridItems.first { it.id == GestureScenario.GROUP_ID }

    @Test
    fun aComponentDroppedOnAFreeCellStaysThereAfterSavingAndAfterTheActivityIsMadeAgain() {
        val cell = enterEditMode()
        val size = cell.cellSize()

        cell.dragBy(Offset(0f, -ROWS_UP * size.height))
        compose.waitFor { group.row == seededGroup.row - ROWS_UP }
        assertEquals(seededGroup.col, group.col)

        // A tap on an empty spot of the grid saves the edit.
        compose.awaitTag(gridCellTag(GestureScenario.APPS_LIST_ID)).performTouchInput {
            click(Offset(width / 2f, -size.height * ROWS_UP / 2f))
        }
        compose.waitFor { !compose.activity.viewModel.uiState.value.isGridEditMode }
        assertEquals(seededGroup.row - ROWS_UP, savedGroup().row)

        compose.activityRule.scenario.recreate()
        compose.waitFor { compose.activity.viewModel.uiState.value.gridItems.isNotEmpty() }
        val moved = compose.awaitTag(gridCellTag(GestureScenario.GROUP_ID)).bounds()
        val apps = compose.awaitTag(gridCellTag(GestureScenario.APPS_LIST_ID)).bounds()
        assertEquals(seededGroup.col to seededGroup.row - ROWS_UP, group.col to group.row)
        assertEquals(seededGroup.row - ROWS_UP, savedGroup().row)
        assertEquals(apps.top - ROWS_UP * size.height, moved.top, POSITION_TOLERANCE_PX)
    }

    @Test
    fun aComponentDroppedOnAnotherOneGoesBack() {
        val cell = enterEditMode()
        val before = cell.bounds()

        cell.dragBy(Offset(-COLS_ONTO_APPS * cell.cellSize().width, 0f))
        compose.waitForIdle()

        assertEquals(seededGroup.col to seededGroup.row, group.col to group.row)
        assertEquals(before, cell.bounds())
    }

    @Test
    fun aComponentDroppedPastTheEdgeOfTheGridGoesBack() {
        val cell = enterEditMode()
        val before = cell.bounds()

        cell.dragBy(Offset(COLS_PAST_EDGE * cell.cellSize().width, 0f))
        compose.waitForIdle()

        assertEquals(seededGroup.col to seededGroup.row, group.col to group.row)
        assertEquals(before, cell.bounds())
    }

    private fun enterEditMode(): SemanticsNodeInteraction {
        val cell = compose.awaitTag(gridCellTag(GestureScenario.GROUP_ID))
        compose.runOnUiThread { compose.activity.viewModel.enterGridEditMode() }
        compose.waitFor { compose.activity.viewModel.uiState.value.isGridEditMode }
        compose.waitForIdle()
        return cell
    }

    /**
     * Down on the component, near its start edge and away from the resize handles (the end and bottom strips, the
     * corners), past the touch slop, then [travel] more, and up.
     */
    private fun SemanticsNodeInteraction.dragBy(travel: Offset) {
        performTouchInput {
            val slop = viewConfiguration.touchSlop
            val direction = travel / travel.getDistance()
            down(Offset(width * GRAB_FRACTION, centerY))
            moveBy(direction * (slop + 1f))
            repeat(DRAG_STEPS) { moveBy(travel / DRAG_STEPS.toFloat()) }
            up()
        }
    }

    private fun SemanticsNodeInteraction.bounds(): Rect = fetchSemanticsNode().boundsInRoot

    /** The size of one cell of the grid, from the seeded size of the group. */
    private fun SemanticsNodeInteraction.cellSize(): Size {
        val box = bounds()
        return Size(box.width / seededGroup.colSpan, box.height / seededGroup.rowSpan)
    }

    private fun savedGroup(): LauncherItemState =
        GridRepository(scenario.context).getGridItems().first { it.id == GestureScenario.GROUP_ID }

    private companion object {
        /** Up to the top row: the cells above the group are free. */
        const val ROWS_UP = 6

        /** Left onto the apps list. */
        const val COLS_ONTO_APPS = 10

        /** Right, past the last column. */
        const val COLS_PAST_EDGE = 8
        const val DRAG_STEPS = 10
        const val GRAB_FRACTION = 0.2f
        const val POSITION_TOLERANCE_PX = 1f
    }
}
