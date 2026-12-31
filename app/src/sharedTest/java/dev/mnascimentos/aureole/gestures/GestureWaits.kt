package dev.mnascimentos.aureole.gestures

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionCollection
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst

/**
 * How long a gesture test waits for the screen to answer. Every wait is bounded: a test that never sees what it waits
 * for fails at this deadline instead of holding the suite.
 */
const val GESTURE_WAIT_MS = 20_000L

/** Waits, up to [timeoutMillis], until [condition] holds; fails the test past the deadline. */
fun ComposeTestRule.waitFor(timeoutMillis: Long = GESTURE_WAIT_MS, condition: () -> Boolean) {
    waitUntil(timeoutMillis, condition)
}

/** Waits until a node shows [text] and returns the first one. */
fun ComposeTestRule.awaitText(text: String, timeoutMillis: Long = GESTURE_WAIT_MS): SemanticsNodeInteraction {
    waitFor(timeoutMillis) { onAllNodesWithText(text, useUnmergedTree = true).exists() }
    return onAllNodesWithText(text, useUnmergedTree = true).onFirst()
}

/** Waits until a node carries [tag] and returns the first one. */
fun ComposeTestRule.awaitTag(tag: String, timeoutMillis: Long = GESTURE_WAIT_MS): SemanticsNodeInteraction {
    waitFor(timeoutMillis) { onAllNodesWithTag(tag, useUnmergedTree = true).exists() }
    return onAllNodesWithTag(tag, useUnmergedTree = true).onFirst()
}

/** Waits until no node shows [text] any more. */
fun ComposeTestRule.awaitNoText(text: String, timeoutMillis: Long = GESTURE_WAIT_MS) {
    waitFor(timeoutMillis) { !onAllNodesWithText(text, useUnmergedTree = true).exists() }
}

/** Whether some node carries [tag] now. */
fun ComposeTestRule.hasTag(tag: String): Boolean = onAllNodesWithTag(tag, useUnmergedTree = true).exists()

private fun SemanticsNodeInteractionCollection.exists(): Boolean =
    fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
