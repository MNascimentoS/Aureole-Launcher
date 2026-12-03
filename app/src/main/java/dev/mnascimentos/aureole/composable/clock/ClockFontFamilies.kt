package dev.mnascimentos.aureole.composable.clock

import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import dev.mnascimentos.aureole.core.data.model.ClockFontChoice
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AvailableFonts

/** Compose family of this font; the launcher font is the family of the current theme. */
@Composable
@ReadOnlyComposable
internal fun ClockFontChoice.fontFamily(): FontFamily {
    // Read unconditionally: a theme read only in the launcher branch would change the reads when the font changes.
    val themeFamily = AureoleDS.typography.fontFamily
    return fontFamilyFor(themeFamily)
}

/** Compose family of this font, given the family of the current theme (also for a key the catalog lost). */
internal fun ClockFontChoice.fontFamilyFor(themeFamily: FontFamily): FontFamily =
    if (followsLauncher) themeFamily else AvailableFonts[fontKey] ?: themeFamily

/**
 * Weight of the clock's time and date: bold when the bold switch is on (clock-round-10 RF-04). A font without a
 * Bold file gets a synthetic one.
 */
internal val ClockFontChoice.timeWeight: FontWeight
    get() = if (isBold) FontWeight.Bold else FontWeight.Normal

/** Weight of the clock's message: bold when the bold switch is on, medium (as before) when it is off (RF-04). */
internal val ClockFontChoice.messageWeight: FontWeight
    get() = if (isBold) FontWeight.Bold else FontWeight.Medium

/** Android [Typeface] of the clock's time, in [timeWeight]. */
@Composable
internal fun ClockFontChoice.timeTypeface(): Typeface {
    val resolver = LocalFontFamilyResolver.current
    val family = fontFamily()
    val weight = timeWeight
    return remember(family, weight, resolver) {
        resolver.resolve(family, weight).value as? Typeface ?: Typeface.DEFAULT
    }
}

/** Android [Typeface] of the clock's date: the family and the weight ([timeWeight]) of the time. */
@Composable
internal fun ClockFontChoice.dateTypeface(): Typeface {
    val resolver = LocalFontFamilyResolver.current
    val family = fontFamily()
    val weight = timeWeight
    return remember(family, weight, resolver) {
        resolver.resolve(family, weight).value as? Typeface ?: Typeface.DEFAULT
    }
}
