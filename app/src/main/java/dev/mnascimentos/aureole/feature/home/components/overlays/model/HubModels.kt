package dev.mnascimentos.aureole.feature.home.components.overlays.model

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.sqrt

/** Default "Header offset" of Settings › Behavior, in percent. */
private const val DEFAULT_HEADER_OFFSET_PERCENT = 10

/**
 * How the widget hub opens.
 *
 * @property headerOffsetPercent The "Header offset" of Settings › Behavior: how far below the status bar it stops.
 * @property glass The user's "Cards and glass", for the preview sheet; the cards are plain.
 * @property initialSelected The item whose preview sheet is open when it opens (screenshot tests).
 * @property frozenProgress The hub held at this share of its way up, with no animation (screenshot tests); null for
 * the real one.
 * @property initialScroll How far the grid is scrolled when it opens (screenshot tests).
 * @property previewSeed Fixes what the preview sheet draws at random (screenshot tests); null for the real one.
 */
data class AddWidgetsOptions(
    val headerOffsetPercent: Int = DEFAULT_HEADER_OFFSET_PERCENT,
    val glass: HubGlass = HubGlass(),
    val initialSelected: CustomizeAddItem? = null,
    val frozenProgress: Float? = null,
    val initialScroll: Dp = 0.dp,
    val previewSeed: Int? = null
)

/**
 * Where the hub starts, from 0 (below the screen) to 1 (in place). With animations it always starts below the screen,
 * even when it is born visible, so every opening slides up; with none it is in place at once, when visible.
 */
fun initialHubProgress(isVisible: Boolean, animationsEnabled: Boolean): Float =
    if (isVisible && !animationsEnabled) 1f else 0f

/** The spring the hub rises on, as the animation takes it. */
data class HubRiseSpring(val dampingRatio: Float, val stiffness: Float)

/** Shares of the height the overshoot is kept between, so the spring is always one that bounces a little. */
private const val MIN_OVERSHOOT_SHARE = 0.001f
private const val MAX_OVERSHOOT_SHARE = 0.2f
private const val MILLIS_PER_SECOND = 1000f

/**
 * The spring that takes the hub from below a screen [heightPx] tall to its place, going [overshootPx] past it at
 * [peakMs] and coming back. The damping comes from how big the overshoot is next to the way, the stiffness from when
 * the peak is, so the bounce is the same on any screen.
 */
fun hubRiseSpring(
    heightPx: Float,
    overshootPx: Float,
    peakMs: Int = CustomizeMotionSpec.HUB_RISE_PEAK_MS
): HubRiseSpring {
    val share = if (heightPx > 0f) overshootPx / heightPx else MIN_OVERSHOOT_SHARE
    val decay = -ln(share.coerceIn(MIN_OVERSHOOT_SHARE, MAX_OVERSHOOT_SHARE)) / PI.toFloat()
    val damping = decay / sqrt(1f + decay * decay)
    val dampedFrequency = PI.toFloat() * MILLIS_PER_SECOND / peakMs
    val frequency = dampedFrequency / sqrt(1f - damping * damping)
    return HubRiseSpring(dampingRatio = damping, stiffness = frequency * frequency)
}

/** When the label of group [groupIndex] starts coming in, after the hub opens. */
fun hubLabelDelayMs(groupIndex: Int): Int =
    CustomizeMotionSpec.HUB_LABEL_DELAY_MS + groupIndex.coerceAtLeast(0) * CustomizeMotionSpec.HUB_LABEL_STEP_MS

/** When the card at [row] (counted through all the groups) and [column] starts coming in, after the hub opens. */
fun hubCardDelayMs(row: Int, column: Int): Int =
    CustomizeMotionSpec.HUB_CARD_DELAY_MS +
        row.coerceAtLeast(0) * CustomizeMotionSpec.HUB_ROW_STEP_MS +
        column.coerceAtLeast(0) * CustomizeMotionSpec.HUB_COLUMN_STEP_MS

/**
 * The title bar of the hub for a scroll position.
 *
 * @property translationY How far below the top of the screen the bar is drawn, in pixels.
 * @property isPinned The bar reached the top of the screen and stays there.
 * @property hasBand The bar is pinned with content scrolled behind it: it shows its `surface` band.
 */
data class HubTitleBar(val translationY: Float, val isPinned: Boolean, val hasBand: Boolean)

/**
 * The title bar with the grid scrolled [scrollPx], over a header offset of [offsetPx]: the offset scrolls away with
 * the grid, then the bar pins to the top of the screen; the band shows only past that point.
 */
fun hubTitleBarAt(scrollPx: Int, offsetPx: Int): HubTitleBar {
    val left = (offsetPx - scrollPx).coerceAtLeast(0)
    return HubTitleBar(translationY = left.toFloat(), isPinned = left == 0, hasBand = scrollPx > offsetPx)
}

/** Glass opacity the hub's alphas were drawn for: the default of "Cards and glass". */
const val HUB_DEFAULT_GLASS_OPACITY = 0.5f

/** How the preview sheet of the hub is drawn. */
enum class HubSurface { GLASS, SOLID }

/**
 * The user's "Cards and glass" (Settings › Appearance) as the hub uses it.
 *
 * @property isEnabled Glass is on, and the device can draw it.
 * @property opacity The opacity chosen there, 0 to 1.
 */
data class HubGlass(val isEnabled: Boolean = true, val opacity: Float = HUB_DEFAULT_GLASS_OPACITY) {
    /** On: glass at the chosen opacity; off: solid. */
    val surface: HubSurface
        get() = if (isEnabled) HubSurface.GLASS else HubSurface.SOLID
}

/** The hub's glass for the home's settings: on only with the switch on and blur supported. */
fun hubGlassFor(isHazeEnabled: Boolean, isHazeSupported: Boolean, hazeOpacity: Float): HubGlass =
    HubGlass(isEnabled = isHazeEnabled && isHazeSupported, opacity = hazeOpacity)
