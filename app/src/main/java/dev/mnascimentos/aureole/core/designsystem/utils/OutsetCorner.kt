package dev.mnascimentos.aureole.core.designsystem.utils

/**
 * How round an outline drawn [outset] outside a shape of [radius] is, so the gap is the same all around. Straight
 * stays straight: with the app's corner radius at 0 ("Cards and glass" in the settings) the outline is square too.
 */
internal fun outsetCorner(radius: Float, outset: Float): Float = if (radius <= 0f) 0f else radius + outset
