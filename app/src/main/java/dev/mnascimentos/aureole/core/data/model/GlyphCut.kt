package dev.mnascimentos.aureole.core.data.model

private const val OPAQUE_ALPHA = 128

/** Largest distance between two colors, black to white. */
private const val MAX_DISTANCE = 442f

/** Bins of the histogram of distances the cut between background and drawing is found in. */
private const val DISTANCE_BINS = 64
private const val BIN_WIDTH = MAX_DISTANCE / DISTANCE_BINS
private const val HALF_BIN = 0.5f

/** Two groups of pixels are apart when their mean distances to the background differ by at least this. */
private const val GROUP_GAP = 60f

/** The nearer group is the background (or a plate over it) when its mean distance stays below this. */
private const val BACKGROUND_LIKE = 90f

/** With one group only, every pixel stands out when the mean distance is at least this; else none does. */
private const val STANDOUT_ALL = 40f

/** Half width of the soft edge around the cut, so the edge of the drawing is not jagged. */
private const val CUT_EDGE = 10f

/** Coefficients of the smooth step 3t² - 2t³. */
private const val SMOOTH_A = 3f
private const val SMOOTH_B = 2f

/** Two groups of pixels by their distance to the background: where they split and the mean of each. */
internal class GroupSplit(val cut: Float, val nearMean: Float, val farMean: Float)

/** Where the pixels of an icon split between its background and its drawing, by their distance to the background. */
internal object GlyphCut {

    /**
     * The distance to the background from which a pixel is part of the drawing. The pixels of the shape ([base]
     * alpha) fall in two groups, near the background and far from it (the cut that splits them best, as in Otsu's
     * method): the far group is the drawing, however light or shaded the near one is, so a plate never comes out
     * half transparent. With one group only, everything stands out (0) or nothing does (null).
     */
    fun of(distance: FloatArray, base: IntArray): Float? {
        val histogram = IntArray(DISTANCE_BINS)
        var count = 0
        var sum = 0.0
        for (index in distance.indices) {
            if (base[index] < OPAQUE_ALPHA) continue
            histogram[binOf(distance[index])]++
            sum += distance[index]
            count++
        }
        if (count == 0) return null
        val split = bestSplit(histogram, DISTANCE_BINS)
        val isTwoGroups = split.farMean - split.nearMean >= GROUP_GAP && split.nearMean < BACKGROUND_LIKE
        return when {
            isTwoGroups -> nearerCut(histogram, split)
            sum / count >= STANDOUT_ALL -> 0f
            else -> null
        }
    }

    /**
     * The cut of [split], or a nearer one when its near group is itself two groups well apart: the background and
     * a color that is plainly a drawing too (a light blue shape beside a dark blue one, on white). A plate shaded
     * from light to a little darker is one group, and stays out.
     */
    private fun nearerCut(histogram: IntArray, split: GroupSplit): Float {
        val within = bestSplit(histogram, binOf(split.cut))
        return if (within.farMean - within.nearMean >= GROUP_GAP) within.cut else split.cut
    }

    /** 0 below the [cut], 1 above it, smooth across [CUT_EDGE] on each side; a cut of 0 takes everything. */
    fun above(distance: Float, cut: Float): Float {
        if (cut <= 0f) return 1f
        val t = ((distance - (cut - CUT_EDGE)) / (CUT_EDGE + CUT_EDGE)).coerceIn(0f, 1f)
        return t * t * (SMOOTH_A - SMOOTH_B * t)
    }

    /**
     * The cut of the first [bins] bins of [histogram] that leaves the two most different groups, and the mean
     * distance of each.
     */
    private fun bestSplit(histogram: IntArray, bins: Int): GroupSplit {
        val count = (0 until bins).sumOf { histogram[it] }
        val total = (0 until bins).sumOf { histogram[it] * centerOf(it).toDouble() }
        var best = GroupSplit(cut = 0f, nearMean = 0f, farMean = 0f)
        var bestSpread = -1.0
        var nearCount = 0
        var nearSum = 0.0
        for (bin in 0 until bins - 1) {
            nearCount += histogram[bin]
            nearSum += histogram[bin] * centerOf(bin).toDouble()
            val farCount = count - nearCount
            if (nearCount == 0 || farCount == 0) continue
            val nearMean = nearSum / nearCount
            val farMean = (total - nearSum) / farCount
            val spread = nearCount.toDouble() * farCount * (farMean - nearMean) * (farMean - nearMean)
            if (spread > bestSpread) {
                bestSpread = spread
                // Halfway between the groups: anywhere in the gap splits them the same, the middle is the safest.
                best = GroupSplit(((nearMean + farMean) / 2).toFloat(), nearMean.toFloat(), farMean.toFloat())
            }
        }
        return best
    }

    private fun binOf(distance: Float): Int = (distance / BIN_WIDTH).toInt().coerceIn(0, DISTANCE_BINS - 1)

    private fun centerOf(bin: Int): Float = (bin + HALF_BIN) * BIN_WIDTH
}
