package dev.mnascimentos.aureole.feature.home.components.clock.model

/**
 * Minimum height of the clock pager: the tallest page at rest, so switching tabs does not move the footer,
 * and none when expanded, so the content follows the tab and the divider stays right below it.
 */
fun pagerMinHeight(isExpanded: Boolean, tallestPx: Int): Int =
    if (isExpanded) 0 else tallestPx.coerceAtLeast(0)

/**
 * The tallest page seen since the editor opened: it only grows, so a page that gets shorter (a section that
 * collapses, the color page coming back) never shrinks the sheet and the preview above it stays put for the whole
 * session (onboarding-redesenho RF-C2).
 */
fun sessionTallestPage(previousPx: Int, pageHeights: List<Int>): Int =
    maxOf(previousPx, pageHeights.maxOrNull() ?: 0, 0)

/**
 * The tab the sheet follows: where the pager is going ([targetPage]) as soon as a tab is tapped or a swipe is let go,
 * so an expanded sheet starts back to rest together with the page instead of after it lands; while a finger still
 * drags the pager ([isDragged]), the page it left ([settledPage]), so a swipe that changes its mind moves nothing.
 */
fun clockFrontPage(settledPage: Int, targetPage: Int, isDragged: Boolean): Int =
    if (isDragged) settledPage else targetPage

/**
 * Full height of the tab in front ([settledPage]), its content and the end margin, as last measured; null while it
 * was never measured, which keeps the old rule (the sheet always expands). The sheet compares it with its rest
 * height to expand or bounce (clock-round-10 RF-21).
 */
fun activePageHeight(pageHeights: List<Int>, settledPage: Int): Int? =
    pageHeights.getOrNull(settledPage)?.takeIf { it > 0 }

/**
 * What tells the clock sheet its content swapped for one of another height: the tab in front once it settles and
 * its measured height (a message section that opens, a larger system font, RF-21).
 */
fun clockSheetContentKey(settledPage: Int, pageHeights: List<Int>): Pair<Int, Int> =
    settledPage to (pageHeights.getOrNull(settledPage) ?: 0)
