package dev.mnascimentos.aureole.feature.home.components.clock.model

/** Fixed values of the clock editor that are not design system tokens. */
object EditClockMetrics {
    /** Opacity of a disabled part of the editor (Format › Date with a layout without date), Material's 38%. */
    const val DISABLED_ALPHA = 0.38f

    /** How long "No room to grow" takes to come in and go out (clock-round-13 RF-09, D-07 C). */
    const val NOTICE_ANIMATION_MS = 280

    /** How far, in dp, "No room to grow" slides down as it comes in (and up as it goes, D-07 C). */
    const val NOTICE_SLIDE_DP = 8f
}

/** Test tag of the "No room to grow" notice under "Text size". */
const val CLOCK_NO_ROOM_NOTICE_TAG = "clock_no_room_notice"

/** Test tag of the time bar in the miniature of a layout tile (it follows the clock alignment, RF-D5). */
const val CLOCK_LAYOUT_TIME_BAR_TAG = "clock_layout_time_bar"
