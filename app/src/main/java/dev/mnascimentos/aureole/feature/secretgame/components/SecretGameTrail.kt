package dev.mnascimentos.aureole.feature.secretgame.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import dev.mnascimentos.aureole.feature.secretgame.model.SecretCloud
import dev.mnascimentos.aureole.feature.secretgame.model.SecretCodeCell
import dev.mnascimentos.aureole.feature.secretgame.model.SecretCodeGlyphs
import dev.mnascimentos.aureole.feature.secretgame.model.MS_PER_SECOND
import dev.mnascimentos.aureole.feature.secretgame.model.SecretFaceSprite
import dev.mnascimentos.aureole.feature.secretgame.model.secretCloudTrail
import dev.mnascimentos.aureole.feature.secretgame.model.secretCodeCells
import dev.mnascimentos.aureole.feature.secretgame.model.secretTrailMask
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameDrawing as D

/** Mede os glifos do código uma vez (monospace do sistema), normal e negrito, no corpo [fontSize] ([refPx] px). */
internal fun measureSecretGlyphs(measurer: TextMeasurer, fontSize: TextUnit, refPx: Float): SecretCodeGlyphs {
    fun style(weight: FontWeight) =
        TextStyle(fontFamily = FontFamily.Monospace, fontWeight = weight, fontSize = fontSize)
    return SecretCodeGlyphs(
        regular = D.CODE_GLYPHS.map { measurer.measure(it.toString(), style(FontWeight.Medium)) },
        bold = D.CODE_GLYPHS.map { measurer.measure(it.toString(), style(FontWeight.Bold)) },
        refPx = refPx,
    )
}

/** Onde o rastro de um rosto se ancora, em px: [x] do centro, [base] = meio do cabelo, [w] = largura do rosto. */
private class TrailAnchor(val x: Float, val base: Float, val w: Float, val length: Float)

private fun DrawScope.anchorOf(face: SecretFaceSprite, faceAspect: Float): TrailAnchor {
    val u = size.width
    val w = face.sprite.width * u
    return TrailAnchor(
        x = face.sprite.x * u,
        base = face.sprite.y * u - D.TRAIL_BASE_RISE * w * faceAspect,
        w = w,
        length = face.trail / face.sprite.width,
    )
}

/** Nuvens de desenho do Aislan (RF-04, D-11 = B), desenhadas antes do rosto. Só é chamado com trail > 0. */
internal fun DrawScope.drawDreamerTrail(face: SecretFaceSprite, faceAspect: Float, color: Color) {
    val a = anchorOf(face, faceAspect)
    val clouds = secretCloudTrail(face.id, face.timeMs / MS_PER_SECOND, a.length)
    withTrailMask(a, D.TRAIL_MASK_CLOUD) {
        clouds.forEach { drawCloud(it, a, color.copy(alpha = it.alpha * face.sprite.alpha)) }
    }
}

/** Chuva de código do Mateus (RF-05), desenhada antes do rosto. Só é chamado com trail > 0. */
internal fun DrawScope.drawCreatorTrail(
    face: SecretFaceSprite,
    faceAspect: Float,
    color: Color,
    glyphs: SecretCodeGlyphs
) {
    val a = anchorOf(face, faceAspect)
    val cells = secretCodeCells(face.id, face.timeMs / MS_PER_SECOND, a.length)
    withTrailMask(a, D.TRAIL_MASK_CODE) {
        cells.forEach { drawGlyph(it, a, color, face.sprite.alpha, glyphs) }
    }
}

/**
 * Desenha [content] numa layer e recorta pela máscara macia (base sobre o cabelo + coluna que afina): as manchas
 * se somam numa segunda layer, que entra com DstIn. Sem retângulo nem borda reta (RF-08).
 */
private inline fun DrawScope.withTrailMask(a: TrailAnchor, wide: Float, content: DrawScope.() -> Unit) {
    val reach = wide * a.w
    val bounds = Rect(a.x - reach, a.base - a.length * a.w - reach, a.x + reach, a.base + reach)
    val canvas = drawContext.canvas
    canvas.saveLayer(bounds, Paint())
    content()
    canvas.saveLayer(bounds, Paint().apply { blendMode = BlendMode.DstIn })
    secretTrailMask(wide, a.length).forEach { blob ->
        val center = Offset(a.x, a.base + blob.dy * a.w)
        val radius = blob.radius * a.w
        val ink = Color.Black.copy(alpha = blob.alpha)
        drawCircle(
            brush = Brush.radialGradient(
                0f to ink,
                D.TRAIL_MASK_SOLID to ink,
                1f to Color.Transparent,
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center,
            blendMode = BlendMode.Plus
        )
    }
    canvas.restore()
    canvas.restore()
}

/** Contorno só por fora da união dos bolinhos: traço dobrado, metade de dentro apagada (tapa nuvens de trás). */
private fun DrawScope.drawCloud(cloud: SecretCloud, a: TrailAnchor, color: Color) {
    if (color.alpha <= D.MIN_DRAW) return
    val lw = cloud.stroke * a.w
    val circles = cloud.circles.map { Offset(a.x + it.x * a.w, a.base + it.y * a.w) to it.r * a.w }
    circles.forEach { (center, r) -> drawCircle(color, r, center, style = Stroke(lw * 2)) }
    val union = Path().apply {
        circles.forEach { (center, r) -> addOval(Rect(center, r)) }
    }
    drawPath(union, Color.Black, blendMode = BlendMode.DstOut)
    val (shine, r) = circles[D.CLOUD_SHINE_CIRCLE.coerceAtMost(circles.size - 1)]
    val arc = r * D.CLOUD_SHINE_RADIUS
    drawArc(
        color = color.copy(alpha = color.alpha * D.CLOUD_SHINE_ALPHA),
        startAngle = D.CLOUD_SHINE_START_DEG,
        sweepAngle = D.CLOUD_SHINE_SWEEP_DEG,
        useCenter = false,
        topLeft = Offset(shine.x - arc, shine.y - arc),
        size = Size(arc * 2, arc * 2),
        style = Stroke(lw * D.CLOUD_SHINE_STROKE, cap = StrokeCap.Round)
    )
}

/** Uma letra escalada do corpo de referência para o tamanho da célula; a ponta em negrito e com brilho. */
private fun DrawScope.drawGlyph(
    cell: SecretCodeCell,
    a: TrailAnchor,
    color: Color,
    alpha: Float,
    glyphs: SecretCodeGlyphs
) {
    val alphaNow = cell.alpha * alpha
    if (alphaNow <= D.MIN_DRAW) return
    val layout = (if (cell.isHead) glyphs.bold else glyphs.regular)[cell.glyph]
    val scale = cell.size * a.w / glyphs.refPx
    val x = a.x + cell.x * a.w
    val y = a.base + cell.y * a.w
    val glow = if (cell.isHead) {
        Shadow(
            color = color.copy(alpha = D.CODE_HEAD_GLOW_ALPHA * alpha),
            blurRadius = D.CODE_HEAD_BLUR * cell.cell * a.w / scale
        )
    } else {
        null
    }
    withTransform({
        translate(x - layout.size.width * scale * D.HALF, y - layout.size.height * scale * D.HALF)
        scale(scale, scale, Offset.Zero)
    }) {
        drawText(layout, color = color, alpha = alphaNow, shadow = glow)
    }
}
