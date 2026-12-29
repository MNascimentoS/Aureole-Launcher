package dev.mnascimentos.aureole.feature.home.components.clock.extensions

import androidx.compose.ui.unit.DpSize
import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState

/** Key of the clock of the list header, which has no grid item id, in `ClockUiState.clockSizes`. */
const val HEADER_CLOCK_SIZE_KEY = "clock_header"

/** Key of the clock [clockId] in `ClockUiState.clockSizes`: its grid item id, or the list header's. */
fun clockSizeKey(clockId: String?): String = clockId ?: HEADER_CLOCK_SIZE_KEY

/** Size the clock [clockId] has on the home; null while it was never measured. */
fun ClockUiState.clockSizeOf(clockId: String?): DpSize? = clockSizes[clockSizeKey(clockId)]

/** [this] state with the clock [clockId] measured at [size]. */
fun ClockUiState.withClockSize(clockId: String?, size: DpSize): ClockUiState =
    copy(clockSizes = clockSizes + (clockSizeKey(clockId) to size))

/** Size on the home of the clock the editor is changing; null while it was never measured. */
val ClockUiState.editingClockSize: DpSize?
    get() = clockSizeOf(editingClockId)
