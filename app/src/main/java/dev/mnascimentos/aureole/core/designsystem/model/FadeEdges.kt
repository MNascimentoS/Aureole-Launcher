package dev.mnascimentos.aureole.core.designsystem.model

/** Which edges of a scrollable area fade out: only an edge with content hidden behind it (RF-E3). */
data class FadeEdges(val top: Boolean, val bottom: Boolean)

/**
 * Fade on top only when it can scroll back up, and at the bottom only when it can scroll further down. Inside an
 * overlay sheet ([inTitleBandSheet]) the top never fades: the title band changes color instead (clock-round-10
 * RF-10, D-09 A).
 */
fun fadeEdgesFor(canScrollBackward: Boolean, canScrollForward: Boolean, inTitleBandSheet: Boolean = false): FadeEdges =
    FadeEdges(top = canScrollBackward && !inTitleBandSheet, bottom = canScrollForward)
