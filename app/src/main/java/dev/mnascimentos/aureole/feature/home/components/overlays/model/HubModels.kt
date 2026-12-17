package dev.mnascimentos.aureole.feature.home.components.overlays.model

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Default "Header offset" of Settings › Behavior, in percent. */
private const val DEFAULT_HEADER_OFFSET_PERCENT = 10

/**
 * How the widget hub opens (hub-widgets RF-01, RF-12).
 *
 * @property headerOffsetPercent The "Header offset" of Settings › Behavior: how far below the status bar it stops.
 * @property initialSelected The item whose preview sheet is open when it opens (screenshot tests).
 * @property frozenProgress The hub held at this share of its way up, with no animation (screenshot tests); null for
 * the real one.
 * @property initialScroll How far the grid is scrolled when it opens (screenshot tests).
 */
data class AddWidgetsOptions(
    val headerOffsetPercent: Int = DEFAULT_HEADER_OFFSET_PERCENT,
    val initialSelected: CustomizeAddItem? = null,
    val frozenProgress: Float? = null,
    val initialScroll: Dp = 0.dp
)

/**
 * Where the hub starts, from 0 (below the screen) to 1 (in place). With animations it always starts below the screen,
 * even when it is born visible, so every opening slides up (RF-12); with none it is in place at once, when visible.
 */
fun initialHubProgress(isVisible: Boolean, animationsEnabled: Boolean): Float =
    if (isVisible && !animationsEnabled) 1f else 0f

/**
 * The title bar of the hub for a scroll position.
 *
 * @property translationY How far below the top of the screen the bar is drawn, in pixels.
 * @property isPinned The bar reached the top of the screen and stays there.
 * @property hasBand The bar is pinned with content scrolled behind it: it shows its `surface` band (RF-05).
 */
data class HubTitleBar(val translationY: Float, val isPinned: Boolean, val hasBand: Boolean)

/**
 * The title bar with the grid scrolled [scrollPx], over a header offset of [offsetPx]: the offset scrolls away with
 * the grid, then the bar pins to the top of the screen (D-02 A); the band shows only past that point.
 */
fun hubTitleBarAt(scrollPx: Int, offsetPx: Int): HubTitleBar {
    val left = (offsetPx - scrollPx).coerceAtLeast(0)
    return HubTitleBar(translationY = left.toFloat(), isPinned = left == 0, hasBand = scrollPx > offsetPx)
}
