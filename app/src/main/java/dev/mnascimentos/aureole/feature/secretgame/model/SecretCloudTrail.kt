package dev.mnascimentos.aureole.feature.secretgame.model

import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameDrawing as D

/** Um bolinho da nuvem: centro ([x], [y]) e raio [r], em larguras do rosto a partir da base (meio do cabelo). */
data class SecretCircle(val x: Float, val y: Float, val r: Float)

/**
 * Uma nuvem de desenho do rastro do Aislan (RF-04, D-11 = B): só o contorno de fora da união dos [circles], com
 * traço [stroke] (larguras do rosto) e [alpha] antes do sprite; o arquinho de brilho fica no 2º bolinho.
 */
data class SecretCloud(val circles: List<SecretCircle>, val alpha: Float, val stroke: Float)

/** Os 4 estilos (`[dx, dy, r]` em meias larguras): clássica, comprida, alta e redondinha. */
val SecretCloudShapes: List<List<SecretCircle>> = listOf(
    listOf(
        SecretCircle(x = -0.62f, y = 0.18f, r = 0.34f),
        SecretCircle(x = -0.22f, y = -0.14f, r = 0.46f),
        SecretCircle(x = 0.25f, y = -0.22f, r = 0.42f),
        SecretCircle(x = 0.62f, y = 0.12f, r = 0.32f),
        SecretCircle(x = 0.02f, y = 0.22f, r = 0.38f),
    ),
    listOf(
        SecretCircle(x = -0.75f, y = 0.10f, r = 0.25f),
        SecretCircle(x = -0.38f, y = -0.08f, r = 0.33f),
        SecretCircle(x = 0.02f, y = -0.14f, r = 0.36f),
        SecretCircle(x = 0.40f, y = -0.06f, r = 0.30f),
        SecretCircle(x = 0.76f, y = 0.12f, r = 0.23f),
        SecretCircle(x = 0f, y = 0.14f, r = 0.30f),
    ),
    listOf(
        SecretCircle(x = -0.40f, y = 0.25f, r = 0.30f),
        SecretCircle(x = 0.38f, y = 0.25f, r = 0.30f),
        SecretCircle(x = 0f, y = 0.20f, r = 0.36f),
        SecretCircle(x = -0.15f, y = -0.20f, r = 0.38f),
        SecretCircle(x = 0.18f, y = -0.42f, r = 0.32f),
    ),
    listOf(
        SecretCircle(x = -0.40f, y = 0.12f, r = 0.32f),
        SecretCircle(x = 0.40f, y = 0.12f, r = 0.32f),
        SecretCircle(x = 0f, y = -0.12f, r = 0.45f),
    ),
)

/** Posições x de cada nuvem numa onda de 2 ou 3 nuvens. */
private fun cloudSlots(count: Int): List<Float> =
    if (count == 2) listOf(-SLOT_PAIR, SLOT_PAIR) else listOf(-SLOT_TRIO, 0f, SLOT_TRIO)

/** Uma nuvem sorteada antes do desenho: onda [wave], posição [slot], subida [k] (0 = base, 1 = topo). */
private class CloudPick(val wave: Int, val slot: Int, val k: Float, val x: Float, val look: CloudLook)

/** O sorteio de cada volta da nuvem: estilo, tamanho (0,45 a 1) e quanto ela fica apagada (RF-09). */
private class CloudLook(val style: Int, val size: Float, val dim: Float)

/**
 * Nuvens do rastro do Aislan, de trás para a frente (a de cima e a maior primeiro): 4 ondas emendadas de 2 ou 3
 * nuvens sobem da base [length] larguras do rosto, na mesma velocidade das letras do código
 * ([secretCodeRiseSpeed], `jogo-secreto-play-nuvens` RF-03) em qualquer nível; cada nuvem nasce grande e diminui
 * subindo, balança e some no topo. [seed] = id do rosto, [timeS] = relógio do jogo em segundos (pausa congela). O
 * sorteio de cada nuvem (estilo, tamanho, posição e quanto ela fica apagada) só muda quando ela some.
 */
fun secretCloudTrail(seed: Int, timeS: Float, length: Float): List<SecretCloud> {
    val travel = length + D.CLOUD_TRAVEL_EXTRA
    val laps = secretCloudLaps(timeS, length)
    val picks = (0 until D.CLOUD_WAVES).flatMap { i ->
        (0 until D.CLOUD_MAX_PER_WAVE).mapNotNull { j -> pick(seed, laps, i, j) }
    }
    return picks
        .sortedWith(compareByDescending<CloudPick> { it.k }.thenByDescending { it.look.size })
        .map { cloudOf(it, seed, timeS, travel) }
}

/**
 * Quantas subidas a esteira de nuvens já fez em [timeS]: o caminho é o rastro ([length]) mais a folga do topo, e a
 * subida anda [secretCodeRiseSpeed] larguras do rosto por segundo, então rastro maior = volta mais longa, mesma
 * velocidade.
 */
internal fun secretCloudLaps(timeS: Float, length: Float): Float =
    timeS * secretCodeRiseSpeed() / (length + D.CLOUD_TRAVEL_EXTRA)

/** [laps] = quantas subidas a esteira já fez ([secretCloudLaps]). */
private fun pick(seed: Int, laps: Float, i: Int, j: Int): CloudPick? {
    val lag = D.CLOUD_MAX_LAG * trailRandom(seed, i * LAG_MIX + j, SALT_LAG)
    val p = laps + i.toFloat() / D.CLOUD_WAVES + seed * D.CLOUD_SEED_SHIFT - lag
    val lap = floor(p)
    val key = i * KEY_MIX + lap.toInt()
    val roll = trailRandom(seed, key, SALT_COUNT)
    val count = if (roll < D.CLOUD_TWO_BELOW) 2 else D.CLOUD_MAX_PER_WAVE
    if (j >= count) return null
    val style = (trailRandom(seed, key, SALT_STYLE + j) * SecretCloudShapes.size).toInt()
    return CloudPick(
        wave = i,
        slot = j,
        k = p - lap,
        x = cloudSlots(count)[j] + (trailRandom(seed, key, SALT_X + j) - D.HALF) * D.CLOUD_X_JITTER,
        look = CloudLook(
            style = style.coerceAtMost(SecretCloudShapes.size - 1),
            size = D.CLOUD_SIZE_MIN + (1f - D.CLOUD_SIZE_MIN) * trailRandom(seed, key, SALT_SIZE + j),
            dim = cloudDim(seed, key, j),
        ),
    )
}

/** RF-09: ~40 % das nuvens mais apagadas (alpha × 0,55 a 0,8); sorteio da volta da nuvem, estável na subida. */
internal fun cloudDim(seed: Int, key: Int, slot: Int): Float {
    if (trailRandom(seed, key, SALT_DIM + slot) >= D.CLOUD_DIM_BELOW) return 1f
    return D.CLOUD_DIM_MIN + (D.CLOUD_DIM_MAX - D.CLOUD_DIM_MIN) * trailRandom(seed, key, SALT_DIM_LEVEL + slot)
}

private fun cloudOf(c: CloudPick, seed: Int, t: Float, travel: Float): SecretCloud {
    val swing = sin(t * D.CLOUD_SWING_FREQ + c.wave * D.CLOUD_WAVE_PHASE + c.slot * D.CLOUD_SLOT_PHASE + seed) *
        D.CLOUD_SWING * (D.CLOUD_SWING_BASE + c.k)
    val x = c.x * (1f - D.CLOUD_NARROW * c.k) + swing
    val y = -c.k * travel
    val fadeIn = (c.k * D.CLOUD_FADE_IN).coerceAtMost(1f)
    val fadeOut = if (c.k > D.CLOUD_FADE_OUT_FROM) (1f - c.k) / (1f - D.CLOUD_FADE_OUT_FROM) else 1f
    val half = (D.CLOUD_HALF_START - D.CLOUD_HALF_SHRINK * c.k.pow(D.CLOUD_SHRINK_CURVE)) * c.look.size
    val centreY = y - D.CLOUD_CENTRE_RISE * half
    val index = c.wave * WAVE_MIX + c.slot
    val circles = SecretCloudShapes[c.look.style].mapIndexed { n, shape ->
        val breath = 1f + D.CLOUD_BREATH * sin(t * D.CLOUD_BREATH_FREQ + n * D.CLOUD_BREATH_PHASE + index)
        SecretCircle(x + shape.x * half, centreY + shape.y * half, shape.r * half * breath)
    }
    val thin = D.CLOUD_STROKE_THIN + (1f - D.CLOUD_STROKE_THIN) * (half / D.CLOUD_HALF_START).coerceAtMost(1f)
    return SecretCloud(circles, D.CLOUD_ALPHA * c.look.dim * fadeIn * fadeOut, D.CLOUD_STROKE * thin)
}

private const val SLOT_PAIR = 0.15f
private const val SLOT_TRIO = 0.24f
private const val LAG_MIX = 7
private const val KEY_MIX = 1000
private const val WAVE_MIX = 3
private const val SALT_LAG = 61
private const val SALT_COUNT = 40
private const val SALT_SIZE = 50
private const val SALT_X = 70
private const val SALT_DIM = 90
private const val SALT_DIM_LEVEL = 95
private const val SALT_STYLE = 80
