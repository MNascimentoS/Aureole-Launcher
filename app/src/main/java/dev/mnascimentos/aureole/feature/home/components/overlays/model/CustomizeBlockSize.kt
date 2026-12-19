package dev.mnascimentos.aureole.feature.home.components.overlays.model

import dev.mnascimentos.aureole.feature.home.grid.GridDefaults

/** Cells of the home's fine grid in one block of the size badge, each way (customize-hub-changes D-02 B). */
const val SIZE_BLOCK_CELLS = 5

/**
 * The size an item of the widget hub arrives on the home with, in blocks of [SIZE_BLOCK_CELLS] cells: what the badge
 * of its card shows (customize-hub-changes RF-04).
 */
data class HubBlockSize(val columns: Int, val rows: Int)

/** [cells] of the fine grid in blocks, rounded up; never less than one block. */
fun blocksOf(cells: Int): Int = ((cells + SIZE_BLOCK_CELLS - 1) / SIZE_BLOCK_CELLS).coerceAtLeast(1)

/** The size the item arrives with, from the default span of its type in [GridDefaults] (D-02 B). */
fun CustomizeAddItem.blockSize(): HubBlockSize {
    val (columns, rows) = GridDefaults.getDefaultSpanForType(type).first
    return HubBlockSize(columns = blocksOf(columns), rows = blocksOf(rows))
}
