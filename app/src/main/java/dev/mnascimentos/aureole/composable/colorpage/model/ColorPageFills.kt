package dev.mnascimentos.aureole.composable.colorpage.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * What a card may be filled with, as tiles on the line of "None" of its color page (customize-screen-refactor D-52).
 *
 * @property label Section label above that line ("CARD BACKGROUND").
 * @property options The fills, after "None".
 */
data class ColorPageFills(val label: String, val options: List<ColorPageFill>)

/**
 * One fill of a card.
 *
 * @property name What the tile writes.
 * @property strip Colors of its strip, from side to side: one for a solid card, more for a glass one.
 * @property isSelected The card has it now.
 * @property onSelect Called when it is tapped.
 */
data class ColorPageFill(
    val name: String,
    val strip: List<Color>,
    val isSelected: Boolean,
    val onSelect: () -> Unit
)

private const val SAMPLE_INDIGO_HEX = 0xFF5B5BA8
private const val SAMPLE_ROSE_HEX = 0xFFA8577E
private const val SAMPLE_AMBER_HEX = 0xFFE0935A

/** A dusk photo, what shows through the sample of a glass card: no theme color looks like something behind a glass. */
private val GlassSampleBackdrop = listOf(Color(SAMPLE_INDIGO_HEX), Color(SAMPLE_ROSE_HEX), Color(SAMPLE_AMBER_HEX))

/** How much of the card's color covers the photo. */
private const val GLASS_SAMPLE_TINT = 0.45f

/** The strip of a glass card of [cardColor]: the sample photo seen through it. */
fun glassStripOf(cardColor: Color): List<Color> =
    GlassSampleBackdrop.map { behind -> lerp(behind, cardColor, GLASS_SAMPLE_TINT) }
