package dev.mnascimentos.aureole.feature.secretgame.model

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sqrt
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameDrawing as D

/**
 * Uma mancha da máscara do rastro, em larguras do rosto a partir da base (meio do cabelo): centro em (0, [dy]),
 * cheia até [D.TRAIL_MASK_SOLID] do [radius] e zero na borda. As manchas se somam (até 1).
 */
data class SecretMaskBlob(val dy: Float, val radius: Float, val alpha: Float)

/**
 * Máscara macia dos rastros (RF-04/RF-05): base circular de raio [wide] sobre o cabelo + coluna de manchas que afina
 * 40 % e some até o topo do rastro, [length] larguras do rosto acima da base. Sem corte reto.
 */
fun secretTrailMask(wide: Float, length: Float): List<SecretMaskBlob> =
    listOf(SecretMaskBlob(0f, wide, 1f)) + (1..D.TRAIL_MASK_STEPS).map { i ->
        val k = i.toFloat() / D.TRAIL_MASK_STEPS
        SecretMaskBlob(
            dy = -k * length,
            radius = wide * (1f - D.TRAIL_MASK_NARROW * k),
            alpha = (1f - k).pow(D.TRAIL_MASK_CURVE) * D.TRAIL_MASK_ALPHA,
        )
    }

/** Alpha da máscara em ([dx], [dy]) (larguras do rosto a partir da base), somando as manchas e limitado a 1. */
fun List<SecretMaskBlob>.alphaAt(dx: Float, dy: Float): Float =
    sumOf { blob ->
        val d = hypot(dx, dy - blob.dy) / blob.radius
        val fade = ((1f - d) / (1f - D.TRAIL_MASK_SOLID)).coerceIn(0f, 1f)
        (blob.alpha * fade).toDouble()
    }.toFloat().coerceAtMost(1f)

/** Altura (dy a partir da base) do arco do topo da cabeça na posição [dx]: onde o código nasce. */
fun secretCrownY(dx: Float): Float {
    val c = (abs(dx) / D.CODE_CROWN_RX).coerceAtMost(1f)
    return D.CROWN_DROP - D.CODE_CROWN_RY * sqrt(1f - c * c)
}

/** Hash inteiro determinístico (sem `Random` global): cada rosto ([a] = semente) tem o seu desenho. */
internal fun trailHash(a: Int, b: Int, c: Int): Long {
    var h = a * HASH_A + b * HASH_B + c * HASH_C
    h = (h xor (h ushr HASH_SHIFT_A)) * HASH_MIX
    return (h xor (h ushr HASH_SHIFT_B)).toLong() and UNSIGNED_MASK
}

/** Número em [0, 1) tirado de [trailHash]. */
internal fun trailRandom(a: Int, b: Int, c: Int): Float = (trailHash(a, b, c) % RANDOM_STEPS).toFloat() / RANDOM_STEPS

private const val HASH_A = 374_761_393
private const val HASH_B = 668_265_263
private const val HASH_C = Int.MAX_VALUE
private const val HASH_MIX = 1_274_126_177
private const val HASH_SHIFT_A = 13
private const val HASH_SHIFT_B = 16
private const val UNSIGNED_MASK = 0xFFFF_FFFFL
private const val RANDOM_STEPS = 10_000
