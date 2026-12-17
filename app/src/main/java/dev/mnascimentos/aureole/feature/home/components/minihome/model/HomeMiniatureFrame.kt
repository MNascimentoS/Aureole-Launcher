package dev.mnascimentos.aureole.feature.home.components.minihome.model

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.min

/** Share of the width given to the miniature that it takes, like the sample mini-home. */
private const val WIDTH_FRACTION = 0.85f

/** Share of the height of the window a miniature may take, so one standing up fits beside the sheet. */
private const val HEIGHT_FRACTION = 0.8f

/** Share of the miniature the home takes inside its frame; the rest is the margin between the two. */
private const val HOME_FRACTION = 0.92f

/**
 * Where the miniature of the home goes and what it shows.
 *
 * @property screen Size of the home drawn inside: the window turned to the other orientation.
 * @property scale How much that home is reduced to fit.
 */
data class HomeMiniatureFrame(val screen: DpSize, val scale: Float) {
    /** Size the miniature takes on the screen. */
    val size: DpSize get() = DpSize(screen.width * scale, screen.height * scale)

    /** How much the home is reduced inside the frame, a margin left around it. */
    val homeScale: Float get() = scale * HOME_FRACTION

    /** Where the reduced home starts inside the frame: the margin on the left and on top. */
    val homeOffset: DpSize
        get() = DpSize(size.width * (1f - HOME_FRACTION) / 2, size.height * (1f - HOME_FRACTION) / 2)

    /** The home inside is the landscape one. */
    val isLandscape: Boolean get() = screen.width > screen.height
}

/**
 * The miniature for a [window] with [maxWidth] to draw in: the home of the other orientation, which is the one that
 * fits the room there is (preview-home-real D-01, D-02). A phone standing up has a lying space above the sheet and
 * shows the landscape home; lying down, the space beside the sheet is tall and shows the portrait home.
 */
fun homeMiniatureFrame(window: DpSize, maxWidth: Dp): HomeMiniatureFrame {
    val screen = DpSize(width = window.height, height = window.width)
    val widthScale = min(maxWidth, window.width) * WIDTH_FRACTION / screen.width
    val heightScale = window.height * HEIGHT_FRACTION / screen.height
    return HomeMiniatureFrame(screen = screen, scale = minOf(widthScale, heightScale))
}
