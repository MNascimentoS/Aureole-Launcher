package dev.mnascimentos.aureole.composable.sheets

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_SLIDE_MS

/**
 * The slide of a page inside a sheet (the Settings pickers, the clock and group pages; clock-round-11 D-06 A, D-07 B):
 * [isForward] (into a page) the content moves to the left, the new one coming in from the right; back, to the right.
 * Both fade, in [SHEET_PAGE_SLIDE_MS].
 */
fun <S> AnimatedContentTransitionScope<S>.sheetPageSlide(isForward: Boolean): ContentTransform {
    val enter = slideInHorizontally(tween(SHEET_PAGE_SLIDE_MS)) { width -> if (isForward) width else -width } +
        fadeIn(tween(SHEET_PAGE_SLIDE_MS))
    val exit = slideOutHorizontally(tween(SHEET_PAGE_SLIDE_MS)) { width -> if (isForward) -width else width } +
        fadeOut(tween(SHEET_PAGE_SLIDE_MS))
    return enter togetherWith exit
}

/** No animation: the content swaps in the same frame, and so does its size, as a sheet page did before. */
fun <S> AnimatedContentTransitionScope<S>.sheetPageCut(): ContentTransform =
    EnterTransition.None togetherWith ExitTransition.None using null

/**
 * The content of a sheet with pages: the tabs while [isOnTabs] holds for [page], else the page, which slides in from
 * the side ([sheetPageSlide]) and slides back when it goes. [slides] picks which swaps animate (the others cut, as
 * before); the content is laid out in a column, so a page may weigh its own parts.
 */
@Composable
fun <P> SheetPageSwitch(
    page: P,
    isOnTabs: (P) -> Boolean,
    modifier: Modifier = Modifier,
    slides: (from: P, to: P) -> Boolean = { _, _ -> true },
    content: @Composable ColumnScope.(P) -> Unit
) {
    AnimatedContent(
        targetState = page,
        transitionSpec = {
            if (slides(initialState, targetState)) {
                sheetPageSlide(isForward = !isOnTabs(targetState))
            } else {
                sheetPageCut()
            }
        },
        modifier = modifier,
        label = "sheetPage"
    ) { shown ->
        Column { content(shown) }
    }
}

/**
 * Whether the tab bar of a sheet with pages is shown: it goes with the tabs ([isOnTabs]) and, as they slide, shrinks
 * and fades out (or grows back) in the same [SHEET_PAGE_SLIDE_MS] (clock-round-11 RF-07), so the sheet never jumps.
 */
@Composable
fun rememberSheetTabBarState(isOnTabs: Boolean): MutableTransitionState<Boolean> =
    remember { MutableTransitionState(isOnTabs) }.apply { targetState = isOnTabs }

/** The tab bar is still drawn: on the tabs, or while it shrinks away. */
val MutableTransitionState<Boolean>.isTabBarDrawn: Boolean
    get() = targetState || currentState || !isIdle

/** The tab bar of a sheet with pages, shrinking and fading with the tabs ([state], [rememberSheetTabBarState]). */
@Composable
fun ColumnScope.SheetTabBarVisibility(
    state: MutableTransitionState<Boolean>,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    AnimatedVisibility(
        visibleState = state,
        modifier = modifier,
        enter = expandVertically(tween(SHEET_PAGE_SLIDE_MS)) + fadeIn(tween(SHEET_PAGE_SLIDE_MS)),
        exit = shrinkVertically(tween(SHEET_PAGE_SLIDE_MS)) + fadeOut(tween(SHEET_PAGE_SLIDE_MS))
    ) {
        Column(content = content)
    }
}
