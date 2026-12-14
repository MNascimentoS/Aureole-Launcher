package dev.mnascimentos.aureole.composable.sheets

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.TweenSpec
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
import androidx.compose.ui.unit.IntOffset
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_EASING_X1
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_EASING_X2
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_EASING_Y1
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_EASING_Y2
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_FADE_OUT_MS
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_SLIDE_FRACTION
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_SLIDE_MS
import kotlin.math.roundToInt

/** Starts fast and settles softly, as the Material "emphasized decelerate" curve. */
private val SheetPageEasing = CubicBezierEasing(
    SHEET_PAGE_EASING_X1,
    SHEET_PAGE_EASING_Y1,
    SHEET_PAGE_EASING_X2,
    SHEET_PAGE_EASING_Y2
)

/** The time and the curve of a page sliding in or out of a sheet, for whatever moves along with it. */
fun <T> sheetPageTween(): TweenSpec<T> = tween(SHEET_PAGE_SLIDE_MS, easing = SheetPageEasing)

/**
 * The slide of a page inside a sheet (the Settings pickers, the clock and group pages; clock-round-11 D-06 A, D-07 B),
 * as the Material shared axis: [isForward] (into a page) the content shifts a little to the left and the new one comes
 * from a little to the right; back, the other way. The old page fades out in the first [SHEET_PAGE_FADE_OUT_MS] and
 * the new one fades in over the rest of [SHEET_PAGE_SLIDE_MS], so the two never sit on each other.
 */
fun <S> AnimatedContentTransitionScope<S>.sheetPageSlide(isForward: Boolean): ContentTransform {
    val slide = sheetPageTween<IntOffset>()
    val direction = if (isForward) 1 else -1
    val enter = slideInHorizontally(slide) { width -> direction * shift(width) } +
        fadeIn(
            tween(
                durationMillis = SHEET_PAGE_SLIDE_MS - SHEET_PAGE_FADE_OUT_MS,
                delayMillis = SHEET_PAGE_FADE_OUT_MS,
                easing = LinearOutSlowInEasing
            )
        )
    val exit = slideOutHorizontally(slide) { width -> -direction * shift(width) } +
        fadeOut(tween(SHEET_PAGE_FADE_OUT_MS, easing = FastOutLinearInEasing))
    // The content changes size on the same curve and in the same time as the tab bar that shrinks or grows with it
    // (SheetTabBarVisibility), so a sheet that hugs both goes from one height to the other in one curve. With the
    // default size spring, the bar went first and the sheet dipped (or rose) before heading to its new height: the
    // "jump" when opening and closing a page (clock-round-13 RF-13).
    val resize = SizeTransform { _, _ -> sheetPageTween() }
    return (enter togetherWith exit) using resize
}

private fun shift(width: Int): Int = (width * SHEET_PAGE_SLIDE_FRACTION).roundToInt()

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
        enter = expandVertically(sheetPageTween()) +
            fadeIn(tween(SHEET_PAGE_SLIDE_MS)),
        exit = shrinkVertically(sheetPageTween()) +
            fadeOut(tween(SHEET_PAGE_FADE_OUT_MS))
    ) {
        Column(content = content)
    }
}
