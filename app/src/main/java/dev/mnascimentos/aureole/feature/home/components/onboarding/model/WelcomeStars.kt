package dev.mnascimentos.aureole.feature.home.components.onboarding.model

import kotlin.math.PI
import kotlin.math.cos
import kotlin.random.Random

/** The star field behind the welcome and the widget hub: how many, from which seed, and how they move. */
object WelcomeStarsSpec {
    const val COUNT = 36
    const val SEED = 7

    /** Radius of the nearest star, in dp; a star's own is this times its depth. */
    const val MAX_RADIUS_DP = 1.6f

    /** A star glows and dims between these, on a sine. */
    const val MIN_ALPHA = 0.1f
    const val MAX_ALPHA = 0.7f

    /** Each star has a rhythm of its own between these, in steps of [PERIOD_STEPS]. */
    const val MIN_PERIOD_MS = 2400
    const val MAX_PERIOD_MS = 4800
    const val PERIOD_STEPS = 10
    const val PERIOD_STRIDE = 7

    /** Each star drifts this far up and down, in dp, once every [DRIFT_MS]. */
    const val DRIFT_DP = 12f
    const val DRIFT_MS = 16_000

    /** Standing still (animations off, previews): this alpha and no drift. */
    const val STILL_ALPHA = 0.4f
}

/**
 * One star: where it is, as shares of the width and the height, how near it is (its size, and where in its rhythm
 * and in its drift it starts) and how long one glow and dim takes.
 */
data class WelcomeStar(val x: Float, val y: Float, val depth: Float, val periodMs: Int)

/** The stars of [seed]: always the same field for the same seed, each with a rhythm of its own. */
fun welcomeStars(seed: Int = WelcomeStarsSpec.SEED, count: Int = WelcomeStarsSpec.COUNT): List<WelcomeStar> {
    val random = Random(seed)
    val span = WelcomeStarsSpec.MAX_PERIOD_MS - WelcomeStarsSpec.MIN_PERIOD_MS
    return List(count) { index ->
        val step = index * WelcomeStarsSpec.PERIOD_STRIDE % WelcomeStarsSpec.PERIOD_STEPS
        WelcomeStar(
            x = random.nextFloat(),
            y = random.nextFloat(),
            depth = random.nextFloat(),
            periodMs = WelcomeStarsSpec.MIN_PERIOD_MS + span * step / WelcomeStarsSpec.PERIOD_STEPS
        )
    }
}

/** How bright the star is at [timeMs]: a sine between the two alphas, with no jump; null is standing still. */
fun WelcomeStar.alphaAt(timeMs: Long?): Float {
    if (timeMs == null) return WelcomeStarsSpec.STILL_ALPHA
    val middle = (WelcomeStarsSpec.MIN_ALPHA + WelcomeStarsSpec.MAX_ALPHA) / 2
    val swing = (WelcomeStarsSpec.MAX_ALPHA - WelcomeStarsSpec.MIN_ALPHA) / 2
    return middle - swing * wave(timeMs, periodMs, depth)
}

/** How far below its place the star is at [timeMs], in dp (negative is above); null is standing still. */
fun WelcomeStar.driftDpAt(timeMs: Long?): Float =
    if (timeMs == null) 0f else WelcomeStarsSpec.DRIFT_DP * wave(timeMs, WelcomeStarsSpec.DRIFT_MS, depth)

/** A cosine wave of [periodMs] at [timeMs], started [phase] of a turn in: 1 at the start, -1 half a turn later. */
private fun wave(timeMs: Long, periodMs: Int, phase: Float): Float {
    val turn = timeMs % periodMs / periodMs.toFloat() + phase
    return cos(2 * PI * turn).toFloat()
}
