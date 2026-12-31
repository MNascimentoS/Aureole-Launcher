package dev.mnascimentos.aureole.feature.home.components.clock.extensions

import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.clock.model.withFontBoldPicked
import dev.mnascimentos.aureole.feature.home.components.clock.model.withFontFamilyPicked

// The clock editor fields, passed on to the clock area (`ClockAreaLogic.editClock`).

fun HomeViewModel.updateClockStyle(style: String) = clock.editClock { it.copy(style = style) }

fun HomeViewModel.updateClockMessage(message: String) = clock.editClock { it.copy(message = message) }

fun HomeViewModel.updateClockCustomGreeting(greeting: String) =
    clock.editClock { it.copy(customGreeting = greeting) }

fun HomeViewModel.updateClockAlignment(alignment: String) = clock.editClock { it.copy(alignment = alignment) }

/** Picks the clock font (a catalog key or `FONT_KEY_LAUNCHER`); an old saved font is read first, so its bold stays. */
fun HomeViewModel.updateClockFontFamily(fontFamily: String) = clock.editClock { it.withFontFamilyPicked(fontFamily) }

/** Turns the bold of the time on or off; an old saved font is read first, so it keeps its look. */
fun HomeViewModel.updateClockFontBold(isBold: Boolean) = clock.editClock { it.withFontBoldPicked(isBold) }

/** Picks the text size of the clock (a `ClockTextSize` key). */
fun HomeViewModel.updateClockTextSize(textSize: String) = clock.editClock { it.copy(textSize = textSize) }

fun HomeViewModel.updateClockTimeFormat(format: String) = clock.editClock { it.copy(timeFormat = format) }

fun HomeViewModel.updateClockDateFormat(format: String) = clock.editClock { it.copy(dateFormat = format) }
