package dev.mnascimentos.aureole.feature.home.components.clock.model

import dev.mnascimentos.aureole.core.data.model.CLOCK_CARD_THEME_REF
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.data.model.withMigratedFont
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef

/** Picks the clock font (a catalog key or `FONT_KEY_LAUNCHER`); an old saved font is read first, so its bold stays. */
fun ClockConfig.withFontFamilyPicked(fontFamily: String): ClockConfig =
    withMigratedFont().copy(fontFamily = fontFamily)

/** Turns the bold of the time on or off; an old saved font is read first, so it keeps its look. */
fun ClockConfig.withFontBoldPicked(isBold: Boolean): ClockConfig = withMigratedFont().copy(isFontBold = isBold)

/** Picks the text color; null is "Theme default". The legacy ARGB is cleared so the ref is the only source. */
fun ClockConfig.withTextColorPicked(color: ThemeColorRef?): ClockConfig =
    copy(textColor = 0, textColorRef = color?.toJson())

/** Picks the card color; null is "None", no card. The legacy ARGB is cleared so the ref is the only source. */
fun ClockConfig.withCardColorPicked(color: ThemeColorRef?): ClockConfig =
    copy(backgroundColor = 0, backgroundColorRef = color?.toJson())

/**
 * Picks what fills the card (a `ClockCardFill` key). A clock with no card ("None") gets the theme card, so the
 * pick always shows.
 */
fun ClockConfig.withCardFillPicked(fill: String): ClockConfig = if (isBackgroundEnabled) {
    copy(cardFill = fill)
} else {
    copy(cardFill = fill, backgroundColorRef = CLOCK_CARD_THEME_REF.toJson())
}
