package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState

/**
 * Which shortcut opened the apps list, so it closes the way it came in.
 *
 * - [BOTTOM]: swipe up, the Home button, a quick button, an "All apps" shortcut or the onboarding coach.
 * - [EDGE]: pulling the alphabet edge (the scrubber).
 */
enum class AllAppsOpenSource { BOTTOM, EDGE }

/** Where the apps list slides in from, and back out to. */
enum class DrawerMotion { FROM_BOTTOM, FROM_RIGHT, FROM_LEFT }

/** The bottom for every shortcut but the edge, which brings the list in from the side it was pulled from. */
fun drawerMotionFor(source: AllAppsOpenSource, isLeftHanded: Boolean): DrawerMotion = when {
    source == AllAppsOpenSource.BOTTOM -> DrawerMotion.FROM_BOTTOM
    isLeftHanded -> DrawerMotion.FROM_LEFT
    else -> DrawerMotion.FROM_RIGHT
}

/**
 * The apps list goes back to its first item once it is closed and off screen ([isStillVisible] is false when the
 * exit animation is over), so it always opens from the start and never jumps while it leaves. The edge scrub
 * scrolls to its letter after opening, so it still lands there.
 */
fun shouldResetDrawerScroll(isOpen: Boolean, isStillVisible: Boolean): Boolean = !isOpen && !isStillVisible

/**
 * Opens or closes the apps list. Opening records [source]; it stays while the list is open (a second open request
 * does not change it) and while it closes, so the exit goes back the same way. Closing also drops the search typed in
 * the list: the search lives only there, and a query left behind (search an app, open it, press Home) kept the plain
 * home counted as an overlay, with the alphabet edge and the swipes off until one more Back cleared it.
 */
fun DrawerUiState.withAllAppsDrawer(
    open: Boolean,
    source: AllAppsOpenSource = AllAppsOpenSource.BOTTOM
): DrawerUiState =
    copy(
        isAllAppsDrawerOpen = open,
        allAppsOpenSource = if (open && !isAllAppsDrawerOpen) source else allAppsOpenSource,
        searchQuery = if (open) searchQuery else ""
    )
