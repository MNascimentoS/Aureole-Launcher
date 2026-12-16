package dev.mnascimentos.aureole.core.data.model

import kotlin.math.roundToInt

/** Side, in pixels, of the square a themed glyph is stored in. */
const val GLYPH_SIZE_PX = 96

private const val ALPHA_SHIFT = 24
private const val COLOR_MAX = 255f

/** A pixel at least this opaque belongs to the shape. */
private const val OPAQUE_ALPHA = 128

/** A layer this covered has no shape of its own: it carries its own plate (background) under the drawing. */
private const val PLATE_COVERAGE = 0.8f

/** A shape that fills this much of its bounds is a blob: a plate with the drawing inside, not the drawing. */
private const val BLOB_FILL = 0.72f

/** A blob smaller than this share of the image is just a small solid drawing, left as it is. */
private const val BLOB_MIN_AREA = 0.2f

/**
 * A plate has one color, shaded or not: at least this share of its rim is close to the most common color of the
 * rim ([GlyphPalette.oneColorShare]). A round logo of several colors does not pass, and stays whole.
 */
private const val RIM_ONE_COLOR_SHARE = 0.6f

/** A rim with at least this share of one color has that color as its plate, whatever else touches it. */
private const val RIM_MAIN_SHARE = 0.5f

/** Share of the bounds, on each side, taken as the rim of a blob. */
private const val RIM_SHARE = 0.1f

/**
 * What is left inside a shaped plate has to span at least this share of the plate to be its drawing: a thin logo
 * spans most of it, however little ink it has, while a small mark in a corner (a card with its chip) does not, and
 * that plate reads better whole, with the mark as a detail.
 */
private const val PEELED_MIN_EXTENT = 0.15f

/** And it has to have some ink of its own: the soft fringe left around a cut-out is not a drawing. */
private const val PEELED_MIN_INK = 0.03f

/** Width, in pixels of the work image, of the soft fringe along the edge of a shape. */
private const val FRINGE_PX = 3

/** A glyph lighter than this share of the image is noise, not a drawing. */
private const val MIN_MASS = 0.008f

/**
 * Alpha kept by the parts of the glyph whose tone is far from its main tone: a second, lighter tone, so a closed
 * shape (a round logo of several colors, a shield, a mascot) keeps what is drawn inside it instead of being a plain
 * blob. Never below this, so the outline of the glyph stays whole.
 */
private const val TONE_FLOOR = 0.5f

/** A glyph whose tones differ less than this (0..1 of luminance) is of one tone and stays flat. */
private const val TONE_MIN_SPREAD = 0.18f

/** Share of the spread where the second tone starts and where it is full, so tones come in two clear steps. */
private const val TONE_STEP_LOW = 0.3f
private const val TONE_STEP_HIGH = 0.7f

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
     * to tell apart, the shape itself is the glyph. Inside the glyph, what is far from its main tone takes a second,
     * lighter tone ([withDetails]).
     */
    fun alphaOf(subject: IntArray, width: Int, height: Int, backdrop: IntArray? = null): IntArray {
        val silhouette = IntArray(subject.size) { subject[it] ushr ALPHA_SHIFT }
        val opaque = silhouette.count { it >= OPAQUE_ALPHA }
        if (opaque == 0) return silhouette
        val isPlate = opaque >= subject.size * PLATE_COVERAGE
        val standout = if (backdrop != null && !isPlate) {
            contrast(subject, silhouette, GlyphPalette.of(backdrop) { true })
        } else {
            null
        }
        val shape = standout ?: silhouette
        val peeled = when {
            isPlate -> peel(subject, shape, width, needsOneColor = false)
            isBlob(shape, width, height) -> peel(subject, shape, width, needsOneColor = true)
            else -> null
        }
        return GlyphVeil.without(withDetails(subject, peeled ?: shape), width)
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
            left = minOf(left, x)
            right = maxOf(right, x)
            top = minOf(top, y)
            bottom = maxOf(bottom, y)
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
        val area = areaOf(boundsOf(shape, width))
        val filled = shape.count { it >= OPAQUE_ALPHA }
        return area > 0 && area >= width * height * BLOB_MIN_AREA && filled >= area * BLOB_FILL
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
        val rim = GlyphPalette.of(subject) { index ->
            val x = index % width
            val y = index / width
            val isInside = x >= bounds.left + rimX && x < bounds.right - rimX &&
                y >= bounds.top + rimY && y < bounds.bottom - rimY
            shape[index] >= OPAQUE_ALPHA && !isInside
        }
        val isPlate = !needsOneColor || rim.oneColorShare >= RIM_ONE_COLOR_SHARE
        // A rim mostly of one color is that plate; the other colors on it are the drawing reaching the edge.
        val plate = if (rim.oneColorShare >= RIM_MAIN_SHARE) rim.mainColorOnly() else rim
        val drawing = if (isPlate) contrast(subject, shape, plate) else null
        // A layer that is all plate has no outline to fall back to: any drawing in it is better than the square.
        return drawing?.takeIf { !needsOneColor || isDrawingOf(it, shape, width) }
    }

    /**
     * What was left inside the plate [shape] spans enough of it, and has enough ink, to be its drawing. Only ink
     * well inside the plate counts: the soft fringe along a hole cut in the plate (a logo cut out of it) is not ink.
     */
    private fun isDrawingOf(drawing: IntArray, shape: IntArray, width: Int): Boolean {
        val spansEnough = areaOf(boundsOf(drawing, width)) >= areaOf(boundsOf(shape, width)) * PEELED_MIN_EXTENT
        val ink = drawing.indices.count { drawing[it] >= OPAQUE_ALPHA && isInside(shape, it, width) }
        return spansEnough && ink >= shape.count { it >= OPAQUE_ALPHA } * PEELED_MIN_INK
    }

    /** The pixel at [index] has the shape all around it, [FRINGE_PX] pixels away on each side. */
    private fun isInside(shape: IntArray, index: Int, width: Int): Boolean {
        val x = index % width
        val isInRow = x >= FRINGE_PX && x < width - FRINGE_PX
        return isInRow && listOf(-FRINGE_PX, FRINGE_PX, -FRINGE_PX * width, FRINGE_PX * width).all { offset ->
            (shape.getOrNull(index + offset) ?: 0) >= OPAQUE_ALPHA
        }
    }

    private fun areaOf(bounds: LayerBounds?): Int =
        if (bounds == null) 0 else (bounds.right - bounds.left) * (bounds.bottom - bounds.top)

    /**
     * [glyph] with the parts whose tone is far from its main tone in a second, lighter tone ([TONE_FLOOR]). The
     * main tone is the median luminance of the glyph (its body); what is clearly lighter or darker than it is a
     * detail drawn on the body. A glyph of one tone is left as it is.
     */
    private fun withDetails(subject: IntArray, glyph: IntArray): IntArray {
        val tones = GlyphTones.of(subject, glyph)
        if (tones == null || tones.spread < TONE_MIN_SPREAD) return glyph
        return IntArray(subject.size) { index ->
            val away = (GlyphTones.distance(subject[index], tones.main) / tones.spread).coerceIn(0f, 1f)
            val detail = ((away - TONE_STEP_LOW) / (TONE_STEP_HIGH - TONE_STEP_LOW)).coerceIn(0f, 1f)
            (glyph[index] * (1f - (1f - TONE_FLOOR) * detail)).roundToInt()
        }
    }

    /**
     * [base] alpha kept where the pixel of [subject] stands out from every color of [palette] ([GlyphCut]); null
     * when there is no palette or what stands out is too little to be a drawing.
     */
    private fun contrast(subject: IntArray, base: IntArray, palette: GlyphPalette): IntArray? {
        val distance = FloatArray(subject.size) { index ->
            if (base[index] == 0 || palette.colors.isEmpty()) 0f else palette.distanceTo(subject[index])
        }
        // Without a palette every distance is 0, so nothing stands out and there is no cut.
        val cut = GlyphCut.of(distance, base) ?: return null
        var mass = 0L
        val alpha = IntArray(subject.size) { index ->
            val value = (base[index] * GlyphCut.above(distance[index], cut)).roundToInt()
            mass += value
            value
        }
        return alpha.takeIf { mass >= subject.size * COLOR_MAX * MIN_MASS }
    }
}
