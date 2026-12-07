package dev.mnascimentos.aureole.core.data.model

import kotlin.math.abs

private const val CHANNEL_MASK = 0xFF
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val OPAQUE_ALPHA = 128
private const val TONE_LEVELS = 256
private const val RED_WEIGHT = 0.299f
private const val GREEN_WEIGHT = 0.587f
private const val BLUE_WEIGHT = 0.114f
private const val COLOR_MAX = 255f
private const val MEDIAN_SHARE = 0.5f

/** The spread of tones is read at this share of the pixels, so a few stray pixels do not set it. */
private const val SPREAD_SHARE = 0.95f

/**
 * The tones of a glyph.
 *
 * @property main Its main tone: the median luminance (0..1) of its pixels, the tone of its body.
 * @property spread How far from [main] its tones go (0..1), read at 95% of its pixels.
 */
internal class GlyphTones(val main: Float, val spread: Float) {

    companion object {

        /** The tones of the pixels of [subject] that are part of [glyph]; null for an empty glyph. */
        fun of(subject: IntArray, glyph: IntArray): GlyphTones? {
            val levels = IntArray(TONE_LEVELS)
            var count = 0
            for (index in subject.indices) {
                if (glyph[index] < OPAQUE_ALPHA) continue
                levels[levelOf(subject[index])]++
                count++
            }
            if (count == 0) return null
            val main = levelAt(levels, count * MEDIAN_SHARE)
            val away = IntArray(TONE_LEVELS)
            for (level in levels.indices) away[abs(level - main)] += levels[level]
            val spread = levelAt(away, count * SPREAD_SHARE)
            return GlyphTones(main / COLOR_MAX, spread / COLOR_MAX)
        }

        /** How far the tone of [color] is from [tone], in luminance (0..1). */
        fun distance(color: Int, tone: Float): Float = abs(levelOf(color) / COLOR_MAX - tone)

        /** The level below which [amount] pixels of [histogram] fall. */
        private fun levelAt(histogram: IntArray, amount: Float): Int {
            var seen = 0
            for (level in histogram.indices) {
                seen += histogram[level]
                if (seen >= amount) return level
            }
            return histogram.lastIndex
        }

        private fun levelOf(color: Int): Int {
            val red = (color shr RED_SHIFT) and CHANNEL_MASK
            val green = (color shr GREEN_SHIFT) and CHANNEL_MASK
            val blue = color and CHANNEL_MASK
            return (RED_WEIGHT * red + GREEN_WEIGHT * green + BLUE_WEIGHT * blue).toInt().coerceIn(0, TONE_LEVELS - 1)
        }
    }
}
