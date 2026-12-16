package dev.mnascimentos.aureole.core.data.model

import kotlin.math.sqrt

private const val ALPHA_SHIFT = 24
private const val CHANNEL_MASK = 0xFF
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val OPAQUE_ALPHA = 128

/** Colors are grouped in bins of 16 levels per channel to find the background colors. */
private const val BIN_SHIFT = 4
private const val PALETTE_MIN_SHARE = 0.004f
private const val PALETTE_MAX_COLORS = 32

/** Two colors this close are shades of one color (a shaded or slightly graded plate). */
private const val ONE_COLOR_DISTANCE = 72f

private const val BIN_FIELDS = 4
private const val BIN_COUNT = 0
private const val BIN_RED = 1
private const val BIN_GREEN = 2
private const val BIN_BLUE = 3

/**
 * The colors of the background of an icon, most common first.
 *
 * @property colors The background colors (RGB), one per group of close colors.
 * @property oneColorShare Share of the background that is of one color, its shades included: high for a plate, low
 * for a rim of several colors.
 */
internal class GlyphPalette(val colors: IntArray, val oneColorShare: Float) {

    /** Distance from [color] to the nearest color of the background, in RGB (0..441). */
    fun distanceTo(color: Int): Float = sqrt(nearestSquared(colors, color).toFloat())

    /**
     * Only the main color of the background and its shades. On a rim, what has another color is the drawing reaching
     * the edge (the straps of a bag that fills its icon), not background: left in, it would be cut out of the glyph.
     */
    fun mainColorOnly(): GlyphPalette {
        val main = colors.firstOrNull() ?: return this
        val limit = ONE_COLOR_DISTANCE * ONE_COLOR_DISTANCE
        val shades = colors.filter { nearestSquared(intArrayOf(main), it) <= limit }
        return GlyphPalette(shades.toIntArray(), oneColorShare)
    }

    companion object {

        /** The colors of the opaque pixels of [pixels] that [includes] picks, grouped in bins. */
        fun of(pixels: IntArray, includes: (Int) -> Boolean): GlyphPalette {
            val bins = HashMap<Int, IntArray>()
            var total = 0
            for (index in pixels.indices) {
                val pixel = pixels[index]
                if (pixel ushr ALPHA_SHIFT < OPAQUE_ALPHA || !includes(index)) continue
                val bin = bins.getOrPut(binKeyOf(pixel)) { IntArray(BIN_FIELDS) }
                bin[BIN_COUNT]++
                bin[BIN_RED] += (pixel shr RED_SHIFT) and CHANNEL_MASK
                bin[BIN_GREEN] += (pixel shr GREEN_SHIFT) and CHANNEL_MASK
                bin[BIN_BLUE] += pixel and CHANNEL_MASK
                total++
            }
            if (total == 0) return GlyphPalette(IntArray(0), 0f)
            val byCount = bins.values.sortedByDescending { it[BIN_COUNT] }
            val colors = byCount.filter { it[BIN_COUNT] >= total * PALETTE_MIN_SHARE }
                .take(PALETTE_MAX_COLORS)
                .map(::meanColorOf)
                .toIntArray()
            val top = intArrayOf(meanColorOf(byCount.first()))
            val limit = ONE_COLOR_DISTANCE * ONE_COLOR_DISTANCE
            val oneColor = byCount.filter { nearestSquared(top, meanColorOf(it)) <= limit }.sumOf { it[BIN_COUNT] }
            return GlyphPalette(colors, oneColor.toFloat() / total)
        }

        private fun binKeyOf(pixel: Int): Int {
            val red = ((pixel shr RED_SHIFT) and CHANNEL_MASK) shr BIN_SHIFT
            val green = ((pixel shr GREEN_SHIFT) and CHANNEL_MASK) shr BIN_SHIFT
            val blue = (pixel and CHANNEL_MASK) shr BIN_SHIFT
            return (red shl RED_SHIFT) or (green shl GREEN_SHIFT) or blue
        }

        private fun meanColorOf(bin: IntArray): Int {
            val count = bin[BIN_COUNT]
            val red = bin[BIN_RED] / count
            val green = bin[BIN_GREEN] / count
            val blue = bin[BIN_BLUE] / count
            return (red shl RED_SHIFT) or (green shl GREEN_SHIFT) or blue
        }

        private fun nearestSquared(colors: IntArray, color: Int): Int {
            val red = (color shr RED_SHIFT) and CHANNEL_MASK
            val green = (color shr GREEN_SHIFT) and CHANNEL_MASK
            val blue = color and CHANNEL_MASK
            var nearest = Int.MAX_VALUE
            for (other in colors) {
                val dr = red - ((other shr RED_SHIFT) and CHANNEL_MASK)
                val dg = green - ((other shr GREEN_SHIFT) and CHANNEL_MASK)
                val db = blue - (other and CHANNEL_MASK)
                val squared = dr * dr + dg * dg + db * db
                if (squared < nearest) nearest = squared
            }
            return nearest
        }
    }
}
