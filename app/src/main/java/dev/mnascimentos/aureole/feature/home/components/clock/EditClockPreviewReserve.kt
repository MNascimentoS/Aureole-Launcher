package dev.mnascimentos.aureole.feature.home.components.clock

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints
import dev.mnascimentos.aureole.feature.home.components.clock.extensions.inEveryClockFont
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/**
 * The reserve of the clock editor's preview (`AureoleEditOverlayParams.previewReserveContent`): the clock being
 * edited in every font of the "Clock font" page. Never shown: the overlay keeps the room of the tallest above the
 * expanded sheet on every page, so picking a font does not move the sheet (clock-round-15 RF-01, D-01 A, D-03 B).
 */
internal fun clockPreviewReserve(
    clockState: MainUiState,
    tempCustomGreeting: String
): @Composable BoxScope.() -> Unit = {
    ClockPreviewReserve(clockState = clockState, tempCustomGreeting = tempCustomGreeting)
}

/**
 * Height of the tallest of the clock's looks in every font, measured once per size of the room it gets and kept: the
 * clocks are composed only to measure, then let go. Size, weight and layout are the current ones, so changing them
 * measures again (RF-03); picking another font gives the same looks, so it keeps the height.
 */
@Composable
private fun ClockPreviewReserve(clockState: MainUiState, tempCustomGreeting: String) {
    // A frame after the preview: its clock has its fonts before these clocks ask for every font of the catalog.
    var isReady by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        isReady = true
    }
    if (!isReady) return
    val looks = remember(clockState) { clockState.inEveryClockFont() }
    val heights = remember(looks, tempCustomGreeting) { mutableMapOf<Constraints, Int>() }
    SubcomposeLayout(modifier = Modifier.fillMaxWidth()) { constraints ->
        val height = heights.getOrPut(constraints) {
            looks.mapIndexed { index, look ->
                subcompose(index) { EditClockPreviewCard(uiState = look, tempCustomGreeting = tempCustomGreeting) }
                    .maxOfOrNull { it.measure(constraints).height } ?: 0
            }.maxOrNull() ?: 0
        }
        layout(constraints.maxWidth, height.coerceIn(constraints.minHeight, constraints.maxHeight)) {}
    }
}
