package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.inEveryClockFont
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import kotlinx.coroutines.delay

/** After this the sheet is open, and its own pages are in (`EditClockPager`). */
private const val RESERVE_DELAY_MS = 700L

/**
 * The reserve of the clock editor's preview (`AureoleEditOverlayParams.previewReserveContent`): the clock being
 * edited in every font of the "Clock font" page. Never shown: the overlay keeps the room of the tallest above the
 * expanded sheet on every page, so picking a font does not move the sheet.
 */
internal fun clockPreviewReserve(
    appearance: AppearanceUiState,
    clockState: ClockUiState,
    tempCustomGreeting: String
): @Composable BoxScope.() -> Unit = {
    ClockPreviewReserve(appearance = appearance, clockState = clockState, tempCustomGreeting = tempCustomGreeting)
}

/**
 * Height of the tallest of the clock's looks in every font, measured once per size of the room it gets and kept: the
 * clocks are composed only to measure, then let go. Size, weight and layout are the current ones, so changing them
 * measures again; picking another font gives the same looks, so it keeps the height.
 *
 * Only an expanded sheet needs it, and these clocks are heavy: they wait for the sheet to open and come one per frame,
 * so they hold neither its opening nor a change of size back. Meanwhile the last height known stays.
 */
@Composable
private fun ClockPreviewReserve(appearance: AppearanceUiState, clockState: ClockUiState, tempCustomGreeting: String) {
    val looks = remember(clockState) { clockState.inEveryClockFont() }
    // Measured with no glass: it does not change the height.
    val bare = remember(appearance) { appearance.copy(isHazeEnabled = false) }
    val heights = remember(looks, tempCustomGreeting) { mutableMapOf<Constraints, List<Int>>() }
    val lastTallest = remember { IntArray(1) }
    var isSheetOpen by remember { mutableStateOf(false) }
    var room by remember { mutableStateOf<Constraints?>(null) }
    var turn by remember { mutableIntStateOf(0) }
    LaunchedEffect(heights, room) {
        if (room == null) return@LaunchedEffect
        if (!isSheetOpen) delay(RESERVE_DELAY_MS)
        isSheetOpen = true
        // One turn per look, and no more: a reserve the overlay stopped measuring would never be done.
        repeat(looks.size - heights[room].orEmpty().size) {
            withFrameNanos { }
            turn++
        }
    }
    SubcomposeLayout(modifier = Modifier.fillMaxWidth()) { constraints ->
        if (room != constraints) room = constraints
        val known = heights[constraints].orEmpty()
        if (turn > 0 && isSheetOpen && known.size < looks.size) {
            val height = subcompose(known.size) {
                EditClockPreviewCard(
                    appearance = bare,
                    clockState = looks[known.size],
                    tempCustomGreeting = tempCustomGreeting
                )
            }.maxOfOrNull { it.measure(constraints).height } ?: 0
            heights[constraints] = known + height
        }
        heights[constraints]?.takeIf { it.size == looks.size }?.let { lastTallest[0] = it.maxOrNull() ?: 0 }
        val tallest = lastTallest[0]
        layout(constraints.maxWidth, tallest.coerceIn(constraints.minHeight, constraints.maxHeight)) {}
    }
}
