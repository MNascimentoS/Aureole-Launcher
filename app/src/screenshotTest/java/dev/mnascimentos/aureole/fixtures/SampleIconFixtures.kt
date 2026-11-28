package dev.mnascimentos.aureole.fixtures

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import androidx.core.graphics.ColorUtils

private const val CORNER_RATIO = 0.28f
private const val LIGHTEN_RATIO = 0.35f
private const val LETTER_SIZE_RATIO = 0.46f
private const val HALF = 2f

/**
 * Ícone de exemplo dos screenshots (home-preview D-03): squircle com gradiente da cor do app, mais claro no topo à
 * esquerda, e a inicial do nome em branco. Sem tamanho intrínseco, como o `ColorDrawable` de antes: quem desenha
 * escolhe o tamanho.
 */
internal fun sampleIcon(label: String, color: Int): Drawable {
    val light = ColorUtils.blendARGB(color, Color.WHITE, LIGHTEN_RATIO)
    val tile = SquircleDrawable(intArrayOf(light, color))
    return LayerDrawable(arrayOf(tile, InitialDrawable(label.firstOrNull()?.uppercase().orEmpty())))
}

/** Fundo do ícone: cantos de ~28% do lado, gradiente de cima à esquerda para baixo à direita. */
private class SquircleDrawable(colors: IntArray) : GradientDrawable(Orientation.TL_BR, colors) {
    override fun onBoundsChange(bounds: android.graphics.Rect) {
        super.onBoundsChange(bounds)
        cornerRadius = minOf(bounds.width(), bounds.height()) * CORNER_RATIO
    }
}

/** A inicial do app em branco, centrada no ícone. */
private class InitialDrawable(private val letter: String) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    override fun draw(canvas: Canvas) {
        val box = bounds
        paint.textSize = minOf(box.width(), box.height()) * LETTER_SIZE_RATIO
        val baseline = box.exactCenterY() - (paint.descent() + paint.ascent()) / HALF
        canvas.drawText(letter, box.exactCenterX(), baseline, paint)
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
