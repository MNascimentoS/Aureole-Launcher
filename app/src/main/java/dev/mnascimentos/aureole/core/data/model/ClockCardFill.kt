package dev.mnascimentos.aureole.core.data.model

/**
 * What fills the card of a clock (customize-screen-refactor D-44): the [GLASS], blurred, or a [SOLID] color, whatever
 * the glass of the launcher is. [LAUNCHER] is a clock where neither was picked: it follows "Cards and glass", as every
 * clock did before. The [key] is saved: never rename it.
 */
enum class ClockCardFill(val key: String) {
    LAUNCHER("LAUNCHER"),
    GLASS("GLASS"),
    SOLID("SOLID");

    /** Whether the card is glass, in a launcher whose own glass is [isLauncherGlass]. */
    fun isGlass(isLauncherGlass: Boolean): Boolean = when (this) {
        LAUNCHER -> isLauncherGlass
        GLASS -> true
        SOLID -> false
    }

    companion object {
        /** The fill saved as [key]; a clock saved before the field, or an unknown key, follows the launcher. */
        fun fromKey(key: String?): ClockCardFill = entries.firstOrNull { it.key == key } ?: LAUNCHER
    }
}
