package dev.mnascimentos.aureole.feature.home.components.appsdrawer.model

/** How long an entry of the apps list takes to fade while a finger is on the alphabet. */
const val APPS_LIST_SCRUB_FADE_MS = 120

/**
 * The letter the apps list narrows to: [selected] while it has apps to show, else the one already [current], so a
 * letter without a section never empties the list.
 */
fun scrubLetterFor(selected: Char, current: Char?, letterIndexMap: Map<Char, Int>): Char? =
    if (letterIndexMap.containsKey(selected)) selected else current

/**
 * Whether an entry of the apps list shows: all of them with no finger on the alphabet ([scrubLetter] null), and
 * only the ones of the selected letter while there is one. [firstLetter] null is an entry of no letter, such as
 * the settings row. The hidden entries keep their room, so the section stays where it was.
 */
fun isShownWhileScrubbing(firstLetter: Char?, scrubLetter: Char?): Boolean =
    scrubLetter == null || firstLetter == scrubLetter
