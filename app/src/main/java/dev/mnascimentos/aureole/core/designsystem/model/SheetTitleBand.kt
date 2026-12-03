package dev.mnascimentos.aureole.core.designsystem.model

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/** How long the title band takes to change color, in ms (a short transition, clock-round-10 RF-10). */
const val TITLE_BAND_TRANSITION_MS = 180

/**
 * The band at the top of an overlay sheet, from its top edge to where its scrolling list starts: the handle, the
 * title and whatever is fixed between the title and the list (a switch, a divider, a grid label, a search). It
 * changes color, edge to edge, while the list has content scrolled up behind it (clock-round-10 RF-10, D-11 B,
 * D-20 A). The sheet hands it to its content ([LocalSheetTitleBand]); the scrolling list of the page in front
 * (`fadingEdges`) reports into it, so no sheet repeats the logic. One list owns it at a time: the last one that
 * reported, until it leaves.
 */
@Stable
class SheetTitleBand {
    /** Whether the list in front has content scrolled behind the band. */
    var isScrolled by mutableStateOf(false)
        private set

    /** Top of the list in front, in window pixels; NaN while no list reported. */
    var listTopInWindow by mutableFloatStateOf(Float.NaN)
        private set

    private var owner: Any? = null

    /** [owner], the list in front, has content behind the band or not. */
    fun report(owner: Any, isScrolled: Boolean) {
        this.owner = owner
        this.isScrolled = isScrolled
    }

    /** [owner] starts at [topInWindow]; ignored while another list owns the band. */
    fun place(owner: Any, topInWindow: Float) {
        if (this.owner != null && this.owner !== owner) return
        this.owner = owner
        listTopInWindow = topInWindow
    }

    /** [owner] left the front (another page, or gone): the band goes back to normal. */
    fun release(owner: Any) {
        if (this.owner !== owner) return
        this.owner = null
        isScrolled = false
        listTopInWindow = Float.NaN
    }
}

/** The band of the overlay sheet around this content; null outside a sheet (home, drawer keep their top fade). */
val LocalSheetTitleBand = staticCompositionLocalOf<SheetTitleBand?> { null }

/**
 * Height of the band, in pixels: from the sheet's top ([sheetTopInWindow]) to the top of the list in front; zero
 * when no list reported or the list sits above the sheet.
 */
fun titleBandHeight(sheetTopInWindow: Float, listTopInWindow: Float): Float =
    if (listTopInWindow.isNaN()) 0f else (listTopInWindow - sheetTopInWindow).coerceAtLeast(0f)
