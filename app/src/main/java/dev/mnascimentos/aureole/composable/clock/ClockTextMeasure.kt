package dev.mnascimentos.aureole.composable.clock

import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import dev.mnascimentos.aureole.composable.clock.model.clockTimeSamples
import dev.mnascimentos.aureole.composable.clock.model.fittedLineSizeSp

/**
 * Width, in pixels, of the widest of [samples] written in [typeface] at [textSizePx], with the flags of a TextView's
 * paint (anti-aliased): a bare Paint hints each glyph to whole pixels and measures some fonts a few percent narrower
 * than the TextClock draws them (Orbitron's date, Space Mono's AM/PM, clock-round-13 RF-06).
 */
internal fun widestWidthPx(samples: List<String>, typeface: Typeface, textSizePx: Float): Float {
    val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        textSize = textSizePx
    }
    return samples.maxOfOrNull { paint.measureText(it) } ?: 0f
}

/**
 * [sizeSp] shrunk until the widest of [samples] fits [maxWidthPx] on one line ([fittedLineSizeSp]), measuring again at
 * each smaller size: glyph advances round to whole pixels, so a width does not shrink in the same proportion as the
 * size and one pass can still leave a long date a few pixels over (clock-round-13 RF-06). [toPx] turns sp into px.
 */
internal fun fittedSizeSp(
    sizeSp: Float,
    samples: List<String>,
    typeface: Typeface,
    maxWidthPx: Float,
    toPx: (Float) -> Float
): Float {
    var size = sizeSp
    repeat(FIT_PASSES) {
        val next = fittedLineSizeSp(size, widestWidthPx(samples, typeface, toPx(size)), maxWidthPx)
        if (next >= size) return size
        size = next
    }
    return size
}

private const val FIT_PASSES = 6

/**
 * Width, in dp, of the widest time [pattern] writes in [typeface], at a size in sp: the measure the clock card fits
 * its time with, for the editor's "No room to grow" (clock-round-13 D-05 B).
 */
@Composable
internal fun rememberWidestTimeDp(typeface: Typeface, pattern: String): (Float) -> Float {
    val density = LocalDensity.current
    val locale = LocalConfiguration.current.locales[0]
    return remember(typeface, pattern, locale, density) {
        val samples = clockTimeSamples(pattern, locale)
        val measure: (Float) -> Float = { sizeSp ->
            widestWidthPx(samples, typeface, with(density) { sizeSp.sp.toPx() }) / density.density
        }
        measure
    }
}
