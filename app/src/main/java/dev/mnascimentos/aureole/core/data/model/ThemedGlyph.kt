package dev.mnascimentos.aureole.core.data.model

import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Side, in pixels, of the square a themed glyph is stored in. */
const val GLYPH_SIZE_PX = 96

private const val ALPHA_SHIFT = 24
private const val CHANNEL_MASK = 0xFF
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8

/** A pixel at least this opaque belongs to the shape. */
private const val OPAQUE_ALPHA = 128

/** A layer this covered has no shape of its own: it carries its own plate (background) under the drawing. */
private const val PLATE_COVERAGE = 0.8f

/** A shape that fills this much of its bounds is a blob: a plate with the drawing inside, not the drawing. */
private const val BLOB_FILL = 0.72f

/** A blob smaller than this share of the image is just a small solid drawing, left as it is. */
private const val BLOB_MIN_AREA = 0.2f

/**
 * A plate has one color, shaded or not: at least this share of its rim is within [RIM_COLOR_DISTANCE] of the most
 * common color of the rim. A round logo of several colors does not pass, and stays whole.
 */
private const val RIM_ONE_COLOR_SHARE = 0.6f
private const val RIM_COLOR_DISTANCE = 72f

/** Share of the bounds, on each side, taken as the rim of a blob. */
private const val RIM_SHARE = 0.1f

/** Largest distance between two colors, black to white. */
private const val MAX_DISTANCE = 442f

/** Bins of the histogram of distances the cut between background and drawing is found in. */
private const val DISTANCE_BINS = 64

/** Two groups of pixels are apart when their mean distances to the background differ by at least this. */
private const val GROUP_GAP = 60f

/** The nearer group is the background (or a plate over it) when its mean distance stays below this. */
private const val BACKGROUND_LIKE = 90f

/** With one group only, every pixel stands out when the mean distance is at least this; else none does. */
private const val STANDOUT_ALL = 40f

/** Half width of the soft edge around the cut, so the edge of the drawing is not jagged. */
private const val CUT_EDGE = 10f

/** A glyph lighter than this share of the image is noise, not a drawing. */
private const val MIN_MASS = 0.008f

/** Colors are grouped in bins of 16 levels per channel to find the background colors. */
private const val BIN_SHIFT = 4
private const val PALETTE_MIN_SHARE = 0.004f
private const val PALETTE_MAX_COLORS = 32
private const val COLOR_MAX = 255f

/** Two groups of pixels by their distance to the background: where they split and the mean of each. */
internal class GroupSplit(val cut: Float, val nearMean: Float, val farMean: Float)

/** The colors of a background, most common first, and the share of it that is of one color (shades included). */
internal class GlyphPalette(val colors: IntArray, val oneColorShare: Float)

/**
 * The monochrome glyph of an app icon that has no monochrome layer: the part of the icon that stands out from its
 * background, as an alpha per pixel. Pure, so the same icon always gives the same glyph.
 */
internal object ThemedGlyph {

    /**
     * Alpha (0..255) of the glyph for each pixel of [subject] (ARGB, [width] x [height]): the foreground layer of an
     * adaptive icon, with its background layer as [backdrop], or a whole flat icon (no [backdrop]).
     *
     * What stands out is what differs in color from the background, never what is bright: a dark drawing on a light
     * background counts as much as a light one on a dark background. When the result is a blob, or the layer covers
     * everything, the layer carries its own plate: the plate is taken off and the drawing inside stays. With nothing
     * to tell apart, the shape itself is the glyph.
     */
    fun alphaOf(subject: IntArray, width: Int, height: Int, backdrop: IntArray? = null): IntArray {
        val silhouette = IntArray(subject.size) { subject[it] ushr ALPHA_SHIFT }
        val opaque = silhouette.count { it >= OPAQUE_ALPHA }
        if (opaque == 0) return silhouette
        val isPlate = opaque >= subject.size * PLATE_COVERAGE
        val standout = if (backdrop != null && !isPlate) {
            contrast(subject, silhouette, paletteOf(backdrop) { true })
        } else {
            null
        }
        val shape = standout ?: silhouette
        val peeled = when {
            isPlate -> peel(subject, shape, width, needsOneColor = false)
            isBlob(shape, width, height) -> peel(subject, shape, width, needsOneColor = true)
            else -> null
        }
        return peeled ?: shape
    }

    /** Bounds of the glyph in [alpha] ([width] wide): the pixels of the shape; null when there is none. */
    fun boundsOf(alpha: IntArray, width: Int): LayerBounds? {
        var left = width
        var top = Int.MAX_VALUE
        var right = -1
        var bottom = -1
        for (index in alpha.indices) {
            if (alpha[index] < OPAQUE_ALPHA) continue
            val x = index % width
            val y = index / width
            if (x < left) left = x
            if (x > right) right = x
            if (y < top) top = y
            if (y > bottom) bottom = y
        }
        return if (right < 0) null else LayerBounds(left, top, right + 1, bottom + 1)
    }

    /**
     * Where a drawing of [sourceWidth] x [sourceHeight] goes inside a square of [box] pixels: as large as fits, with
     * its proportion kept (never stretched) and centered, so every glyph has the same optical size.
     */
    fun fitBounds(sourceWidth: Int, sourceHeight: Int, box: Int): LayerBounds {
        if (sourceWidth <= 0 || sourceHeight <= 0) return LayerBounds(0, 0, box, box)
        val scale = box.toFloat() / maxOf(sourceWidth, sourceHeight)
        val width = (sourceWidth * scale).roundToInt().coerceIn(1, box)
        val height = (sourceHeight * scale).roundToInt().coerceIn(1, box)
        val left = (box - width) / 2
        val top = (box - height) / 2
        return LayerBounds(left, top, left + width, top + height)
    }

    /** The shape is a blob: it fills most of its bounds and those bounds are a good part of the image. */
    private fun isBlob(shape: IntArray, width: Int, height: Int): Boolean {
        val bounds = boundsOf(shape, width) ?: return false
        val area = (bounds.right - bounds.left) * (bounds.bottom - bounds.top)
        val filled = shape.count { it >= OPAQUE_ALPHA }
        return area >= width * height * BLOB_MIN_AREA && filled >= area * BLOB_FILL
    }

    /**
     * Takes the plate off [shape]: the colors of its rim are the plate, and what differs from them inside is the
     * drawing. With [needsOneColor] the rim has to be of one color to count as a plate (a round logo of many colors
     * is the drawing itself). Null when there is no plate, or nothing inside it.
     */
    private fun peel(subject: IntArray, shape: IntArray, width: Int, needsOneColor: Boolean): IntArray? {
        val bounds = boundsOf(shape, width) ?: return null
        val rimX = ((bounds.right - bounds.left) * RIM_SHARE).roundToInt().coerceAtLeast(1)
        val rimY = ((bounds.bottom - bounds.top) * RIM_SHARE).roundToInt().coerceAtLeast(1)
        val rim = paletteOf(subject) { index ->
            val x = index % width
            val y = index / width
            val isInside = x >= bounds.left + rimX && x < bounds.right - rimX &&
                y >= bounds.top + rimY && y < bounds.bottom - rimY
            shape[index] >= OPAQUE_ALPHA && !isInside
        }
        if (needsOneColor && rim.oneColorShare < RIM_ONE_COLOR_SHARE) return null
        return contrast(subject, shape, rim)
    }

    /**
     * [base] alpha kept where the pixel of [subject] stands out from every color of [palette]; null when there is
     * no palette or what stands out is too little to be a drawing.
     */
    private fun contrast(subject: IntArray, base: IntArray, palette: GlyphPalette): IntArray? {
        if (palette.colors.isEmpty()) return null
        val distance = FloatArray(subject.size) { index ->
            if (base[index] == 0) 0f else distanceTo(palette.colors, subject[index])
        }
        val cut = cutOf(distance, base) ?: return null
        var mass = 0L
        val alpha = IntArray(subject.size) { index ->
            val value = (base[index] * aboveCut(distance[index], cut)).roundToInt()
            mass += value
            value
        }
        return alpha.takeIf { mass >= subject.size * COLOR_MAX * MIN_MASS }
    }

    /**
     * The distance to the background from which a pixel is part of the drawing. The pixels of the shape fall in two
     * groups, near the background and far from it (the cut that splits them best, as in Otsu's method): the far
     * group is the drawing, however light or shaded the near one is, so a plate never comes out half transparent.
     * With one group only, everything stands out (0) or nothing does (null).
     */
    private fun cutOf(distance: FloatArray, base: IntArray): Float? {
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
        val split = bestSplit(histogram, count)
        val isTwoGroups = split.farMean - split.nearMean >= GROUP_GAP && split.nearMean < BACKGROUND_LIKE
        return when {
            isTwoGroups -> split.cut
            sum / count >= STANDOUT_ALL -> 0f
            else -> null
        }
    }

    /** The cut of [histogram] that leaves the two most different groups, and the mean distance of each. */
    private fun bestSplit(histogram: IntArray, count: Int): GroupSplit {
        val total = histogram.indices.sumOf { histogram[it] * centerOf(it).toDouble() }
        var best = GroupSplit(cut = 0f, nearMean = 0f, farMean = 0f)
        var bestSpread = -1.0
        var nearCount = 0
        var nearSum = 0.0
        for (bin in 0 until DISTANCE_BINS - 1) {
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

    private fun centerOf(bin: Int): Float = (bin + 0.5f) * BIN_WIDTH

    /** 0 below the [cut], 1 above it, smooth across [CUT_EDGE] on each side; a cut of 0 takes everything. */
    private fun aboveCut(distance: Float, cut: Float): Float {
        if (cut <= 0f) return 1f
        val t = ((distance - (cut - CUT_EDGE)) / (2 * CUT_EDGE)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    /** Distance from [color] to the nearest of [colors], in RGB. */
    private fun distanceTo(colors: IntArray, color: Int): Float {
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
        return sqrt(nearest.toFloat())
    }

    /** The colors of the opaque pixels of [pixels] that [includes] picks, grouped in bins, most common first. */
    private fun paletteOf(pixels: IntArray, includes: (Int) -> Boolean): GlyphPalette {
        val bins = HashMap<Int, IntArray>()
        var total = 0
        for (index in pixels.indices) {
            val pixel = pixels[index]
            if (pixel ushr ALPHA_SHIFT < OPAQUE_ALPHA || !includes(index)) continue
            val red = (pixel shr RED_SHIFT) and CHANNEL_MASK
            val green = (pixel shr GREEN_SHIFT) and CHANNEL_MASK
            val blue = pixel and CHANNEL_MASK
            val key = (red shr BIN_SHIFT shl RED_SHIFT) or (green shr BIN_SHIFT shl GREEN_SHIFT) or (blue shr BIN_SHIFT)
            val bin = bins.getOrPut(key) { IntArray(BIN_FIELDS) }
            bin[BIN_COUNT]++
            bin[BIN_RED] += red
            bin[BIN_GREEN] += green
            bin[BIN_BLUE] += blue
            total++
        }
        if (total == 0) return GlyphPalette(IntArray(0), 0f)
        val byCount = bins.values.sortedByDescending { it[BIN_COUNT] }
        val colors = byCount.filter { it[BIN_COUNT] >= total * PALETTE_MIN_SHARE }
            .take(PALETTE_MAX_COLORS)
            .map(::meanColorOf)
            .toIntArray()
        val top = intArrayOf(meanColorOf(byCount.first()))
        val oneColor = byCount.filter { distanceTo(top, meanColorOf(it)) <= RIM_COLOR_DISTANCE }.sumOf { it[BIN_COUNT] }
        return GlyphPalette(colors, oneColor.toFloat() / total)
    }

    private fun meanColorOf(bin: IntArray): Int {
        val count = bin[BIN_COUNT]
        return (bin[BIN_RED] / count shl RED_SHIFT) or (bin[BIN_GREEN] / count shl GREEN_SHIFT) or (bin[BIN_BLUE] / count)
    }

    private const val BIN_WIDTH = MAX_DISTANCE / DISTANCE_BINS
    private const val BIN_FIELDS = 4
    private const val BIN_COUNT = 0
    private const val BIN_RED = 1
    private const val BIN_GREEN = 2
    private const val BIN_BLUE = 3
}
