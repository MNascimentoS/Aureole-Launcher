package dev.mnascimentos.aureole.composable.clock

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.widget.TextClock
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.composable.clock.model.ResolvedClockConfig
import dev.mnascimentos.aureole.composable.clock.model.clockDateSamples
import dev.mnascimentos.aureole.composable.clock.model.clockTimeSamples
import dev.mnascimentos.aureole.core.data.model.ClockTextSize
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.theme.AvailableFonts
import dev.mnascimentos.aureole.core.designsystem.theme.model.FONT_KEY_LAUNCHER
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.util.Locale

/**
 * Every font of the catalog and the launcher font, with and without bold, in Small, Medium and Large, in 12 h and
 * 24 h: the time and the date the card draws fit its width, measured with the paint that draws them, and are laid
 * out at the view's width (no horizontal scroll offset), so nothing is cut (clock-round-13 RF-05, RF-06). Native
 * graphics, so the real font files are measured.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ClockTextWidthTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `no font cuts the time or the date in any size or format`() {
        var config by mutableStateOf<ResolvedClockConfig?>(null)
        var root: View? = null
        var sidePadding = 0.dp
        composeTestRule.setContent {
            root = LocalView.current
            AureoleLauncherTheme {
                sidePadding = AureoleDS.dimens.large
                Box(modifier = Modifier.width(CARD_WIDTH)) { config?.let { ClockHeader(resolvedConfig = it) } }
            }
        }
        composeTestRule.waitForIdle()
        val roomPx = with(composeTestRule.density) { (CARD_WIDTH - sidePadding * 2).toPx() }
        val cuts = mutableListOf<String>()
        val cases = (listOf(FONT_KEY_LAUNCHER) + AvailableFonts.keys).flatMap { font ->
            listOf(false, true).flatMap { bold ->
                ClockTextSize.entries.flatMap { size -> listOf("12H", "24H").map { configOf(font, bold, size, it) } }
            }
        }
        for (case in cases) {
            config = case
            composeTestRule.waitForIdle()
            composeTestRule.runOnIdle { root!!.draw(Canvas(DRAW_TARGET)) }
            val label = "${case.fontFamily} bold=${case.isFontBold} ${case.textSize} ${case.timeFormat}"
            cuts += cutsIn(clocksIn(root!!), roomPx, label)
        }

        assertEquals(emptyList<String>(), cuts)
    }

    private fun cutsIn(clocks: List<TextClock>, roomPx: Float, label: String): List<String> {
        if (clocks.size != TIME_AND_DATE) return listOf("$label: ${clocks.size} lines")
        return clocks.mapNotNull { clock ->
            val widest = widestOf(clock)
            "$label '${clock.text}': $widest > $roomPx (scrollX ${clock.scrollX})"
                .takeIf { widest > roomPx || clock.scrollX != 0 }
        }
    }

    private fun widestOf(clock: TextClock): Float {
        val pattern = (if (clock.is24HourModeEnabled) clock.format24Hour else clock.format12Hour).toString()
        val samples = if (pattern.contains(':')) {
            clockTimeSamples(pattern, Locale.getDefault())
        } else {
            clockDateSamples(pattern, Locale.getDefault())
        }
        return samples.maxOf { clock.paint.measureText(it) }
    }

    private fun clocksIn(view: View): List<TextClock> = when (view) {
        is TextClock -> listOf(view)
        is ViewGroup -> (0 until view.childCount).flatMap { clocksIn(view.getChildAt(it)) }
        else -> emptyList()
    }

    private fun configOf(font: String, bold: Boolean, size: ClockTextSize, format: String) = ResolvedClockConfig(
        style = "TIME_DATE",
        customGreeting = "",
        alignment = "CENTER",
        fontFamily = font,
        timeFormat = format,
        dateFormat = "DEFAULT",
        textColor = 0,
        backgroundColor = 0,
        isFontBold = bold,
        textSize = size
    )

    private companion object {
        const val TIME_AND_DATE = 2

        // A narrow card (a 3-column clock on a small phone), so Large has to shrink the wide fonts.
        val CARD_WIDTH = 260.dp
        val DRAW_TARGET: Bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    }
}
