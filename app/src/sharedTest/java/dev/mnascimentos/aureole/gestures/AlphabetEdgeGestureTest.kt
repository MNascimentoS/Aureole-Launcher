package dev.mnascimentos.aureole.gestures

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.mnascimentos.aureole.MainActivity
import dev.mnascimentos.aureole.feature.home.components.scrubber.model.SCRUBBER_BADGE_TAG
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/**
 * A finger that comes in from the alphabet edge of the home opens the drawer on the letter at its height (the large
 * letter shows it), and going down, without lifting, moves to the next letter.
 */
@RunWith(AndroidJUnit4::class)
class AlphabetEdgeGestureTest {

    private val scenario = GestureScenarioRule()
    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(scenario).around(compose)

    private val isDrawerOpen: Boolean
        get() = compose.activity.viewModel.drawerState.value.isAllAppsDrawerOpen

    /** Where the alphabet at the edge shows [letter]: of the nodes with that text, the one nearest the edge. */
    private fun letterOnTheEdge(letter: Char): Rect {
        compose.awaitText(letter.toString())
        return compose.onAllNodesWithText(letter.toString(), useUnmergedTree = true)
            .fetchSemanticsNodes(atLeastOneRootRequired = false)
            .maxBy { it.boundsInRoot.right }
            .boundsInRoot
    }

    private fun badgeShows(letter: Char): Boolean = compose.onAllNodes(
        hasText(letter.toString()) and hasAnyAncestor(hasTestTag(SCRUBBER_BADGE_TAG)),
        useUnmergedTree = true
    ).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()

    @Test
    fun aFingerFromTheEdgeOpensTheDrawerOnItsLetterAndGoingDownMovesToTheNext() {
        compose.waitFor { compose.activity.viewModel.drawerState.value.alphabet == ALPHABET }
        val first = letterOnTheEdge(FIRST)
        val next = letterOnTheEdge(NEXT)
        val edgeX = compose.screenBounds().right - EDGE_INSET_PX

        compose.screen().performTouchInput { startDrag(Offset(edgeX, first.center.y), Offset(-1f, 0f)) }
        compose.waitFor { isDrawerOpen }
        compose.waitFor { badgeShows(FIRST) }

        compose.screen().performTouchInput { slowMoveBy(Offset(0f, next.center.y - first.center.y)) }
        compose.waitFor { badgeShows(NEXT) && !badgeShows(FIRST) }

        compose.screen().performTouchInput { up() }
        compose.waitForIdle()
        assertTrue("the drawer stays open on the letter", isDrawerOpen)
        assertEquals(ALPHABET, compose.activity.viewModel.drawerState.value.alphabet)
    }

    private companion object {
        /** One letter per made-up app. */
        val ALPHABET = listOf('A', 'B', 'C', 'D')
        const val FIRST = 'B'
        const val NEXT = 'C'

        /** Just inside the screen, on the alphabet edge. */
        const val EDGE_INSET_PX = 2f
    }
}
