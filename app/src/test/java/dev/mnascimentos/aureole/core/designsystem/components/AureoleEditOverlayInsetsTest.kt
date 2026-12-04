package dev.mnascimentos.aureole.core.designsystem.components

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayConfig
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayParams
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val SIDE_BAR_DP = 48
private const val BODY_TAG = "body"

/** With a navigation bar on the side (landscape, 3 buttons), nothing of the sheet sits under it (RF-03, RF-06). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h360dp-land")
class AureoleEditOverlayInsetsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var hostView: View? = null

    private fun setOverlayWithRightBar() {
        composeTestRule.setContent {
            val view = LocalView.current
            SideEffect { hostView = view }
            AureoleLauncherTheme {
                AureoleEditOverlay(
                    onDismissRequest = {},
                    params = AureoleEditOverlayParams(
                        config = AureoleEditOverlayConfig(title = "Title", animated = false),
                        bottomBarContent = { Text("Bottom button") },
                        sheetContent = { Box(modifier = Modifier.fillMaxWidth().height(10.dp).testTag(BODY_TAG)) }
                    )
                )
            }
        }
        composeTestRule.runOnIdle {
            val view = checkNotNull(hostView)
            val barPx = (SIDE_BAR_DP * view.resources.displayMetrics.density).toInt()
            val insets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, barPx, 0))
                .build()
            ViewCompat.dispatchApplyWindowInsets(view, insets)
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `the bottom bar of the sheet stays left of a navigation bar on the right`() {
        setOverlayWithRightBar()

        val screenRight = composeTestRule.onRoot().getUnclippedBoundsInRoot().right
        val buttonRight = composeTestRule.onNodeWithText("Bottom button").getUnclippedBoundsInRoot().right
        val titleRight = composeTestRule.onNodeWithText("Title").getUnclippedBoundsInRoot().right

        assertTrue(buttonRight <= screenRight - SIDE_BAR_DP.dp)
        assertTrue(titleRight <= screenRight - SIDE_BAR_DP.dp)
    }

    @Test
    fun `in landscape with no preview the sheet is the settings width, centered in the safe area`() {
        setOverlayWithRightBar()

        val body = composeTestRule.onNodeWithTag(BODY_TAG).getUnclippedBoundsInRoot()
        // Screen 800 dp, bar 48 dp on the right: the safe area is 0..752 dp, so the sheet is centered on 376 dp
        // (400 dp, the screen center, if the bar were ignored) and its body is narrower than 480 dp.
        val center = (body.left + body.right) / 2
        assertTrue("center $center", center > 375.dp && center < 377.dp)
        assertTrue(body.right - body.left <= 480.dp)
    }
}
