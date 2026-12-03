package dev.mnascimentos.aureole.core.data.model

/**
 * The text size of a clock (clock-round-10-2 RF-06, RF-07): a share of the size the card gives the time, applied to
 * the time, the date and the message together (D-09 A). [MEDIUM] is the size every clock had before. The [key] is
 * saved: never rename it.
 */
enum class ClockTextSize(val key: String, val scale: Float) {
    SMALL("SMALL", SMALL_SCALE),
    MEDIUM("MEDIUM", 1f),
    LARGE("LARGE", LARGE_SCALE);

    companion object {
        /** The size saved as [key]; a clock saved before the field, or an unknown key, reads as [MEDIUM] (RF-08). */
        fun fromKey(key: String?): ClockTextSize = entries.firstOrNull { it.key == key } ?: MEDIUM
    }
}

/** Shares of the size of the time for [ClockTextSize.SMALL] and [ClockTextSize.LARGE] (80% and 120%, RF-07). */
private const val SMALL_SCALE = 0.8f
private const val LARGE_SCALE = 1.2f
