package dev.mnascimentos.aureole.feature.secretgame.model

import kotlin.math.floor
import kotlin.math.sin
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameDrawing as D

/** Uma coluna da chuva de código, em larguras do rosto: [x], [height] (fração do rastro), letra e velocidade. */
data class SecretCodeColumn(val x: Float, val height: Float, val size: Float, val speed: Float)

/** Uma letra da chuva: centro ([x], [y]) a partir da base, [cell] = passo da coluna, [size] = corpo da letra. */
data class SecretCodeCell(
    val x: Float,
    val y: Float,
    val cell: Float,
    val size: Float,
    val glyph: Int,
    val alpha: Float,
    val isHead: Boolean,
)

/** As 6 colunas desalinhadas do RF-05 (D-07 = A). */
val SecretCodeColumns = listOf(
    SecretCodeColumn(x = -0.34f, height = 0.58f, size = 0.10f, speed = 6.4f),
    SecretCodeColumn(x = -0.21f, height = 1.02f, size = 0.15f, speed = 4.1f),
    SecretCodeColumn(x = -0.07f, height = 0.80f, size = 0.12f, speed = 5.3f),
    SecretCodeColumn(x = 0.05f, height = 1.32f, size = 0.19f, speed = 3.0f),
    SecretCodeColumn(x = 0.18f, height = 0.92f, size = 0.14f, speed = 4.7f),
    SecretCodeColumn(x = 0.32f, height = 0.55f, size = 0.09f, speed = 7.0f),
)

/**
 * Velocidade média de subida das pontas do código, em larguras do rosto por segundo (~0,79): linhas/s × passo
 * médio da linha, sobre as colunas e as [SecretGameDrawing.CODE_DROPS] gotas de cada. As nuvens do Aislan sobem
 * nela (`jogo-secreto-play-nuvens` RF-03, D-03 = A).
 */
fun secretCodeRiseSpeed(): Float = CODE_RISE_SPEED

private val CODE_RISE_SPEED: Float = run {
    val cell = D.CODE_CELL_MIN + D.CODE_CELL_RANGE * D.HALF
    val speeds = SecretCodeColumns.flatMap { column ->
        (0 until D.CODE_DROPS).map { j -> column.speed * column.size * cell * (1f + D.CODE_DROP_FASTER * j) }
    }
    speeds.sum() / speeds.size
}

/**
 * Chuva de código do Mateus (RF-05): cada coluna nasce no arco do topo da cabeça ([secretCrownY]) e sobe com duas
 * gotas; a ponta (em cima) é a mais forte, a cauda fica embaixo e as células paradas ficam fracas. [seed] = id do
 * rosto, [timeS] = relógio do jogo em segundos, [length] = rastro em larguras do rosto.
 */
fun secretCodeCells(seed: Int, timeS: Float, length: Float): List<SecretCodeCell> =
    SecretCodeColumns.flatMapIndexed { c, column -> columnCells(seed, timeS, length, c, column) }

/** Uma gota da coluna: [head] = célula da ponta (sobe com o tempo), [tail] = células de cauda abaixo dela. */
private class CodeDrop(val head: Float, val tail: Float)

private fun columnCells(seed: Int, t: Float, length: Float, c: Int, column: SecretCodeColumn): List<SecretCodeCell> {
    val start = D.CODE_START_MIN + D.CODE_START_RANGE * trailRandom(seed, c, SALT_START)
    val bottom = secretCrownY(column.x) + column.size * start
    val cell = column.size * (D.CODE_CELL_MIN + D.CODE_CELL_RANGE * trailRandom(seed, c, SALT_CELL))
    val rows = maxOf(D.CODE_MIN_ROWS, floor(length * column.height / cell).toInt())
    val drops = (0 until D.CODE_DROPS).map { j -> codeDrop(DropSeed(seed, c, j), t, rows, column.speed) }
    val sway = sin(t * D.CODE_SWAY_FREQ + c * D.CODE_SWAY_PHASE) * D.CODE_SWAY
    return (0 until rows).map { r ->
        val lit = drops.maxOf { dropAlpha(it, r) }
        val isHead = drops.any { r <= it.head && it.head - r < 1f }
        val idle = D.CODE_IDLE_ALPHA + D.CODE_IDLE_RANGE * trailRandom(c, r, SALT_IDLE)
        val flickRate = if (isHead) D.CODE_FLICK_HEAD else D.CODE_FLICK
        val flick = floor(t * flickRate * (D.CODE_FLICK_MIN + trailRandom(c, r, SALT_FLICK))).toInt()
        val fadeIn = ((r + D.CODE_FADE_SHIFT) / D.CODE_FADE_SPAN).coerceAtMost(1f)
        SecretCodeCell(
            x = column.x + sway + (trailRandom(c, r, SALT_JITTER) - D.HALF) * cell * D.CODE_JITTER,
            y = bottom - r * cell - cell * D.HALF,
            cell = cell,
            size = cell * (D.CODE_SIZE_MIN + D.CODE_SIZE_RANGE * trailRandom(c, r, SALT_SIZE)),
            glyph = (trailHash(seed * SEED_MIX + c, r, flick) % D.CODE_GLYPHS.length).toInt(),
            alpha = (if (isHead) 1f else maxOf(idle, lit)) * fadeIn,
            isHead = isHead,
        )
    }
}

/** Quem é a gota: rosto ([seed]), coluna [c] e gota [j] da coluna. */
private class DropSeed(val seed: Int, val c: Int, val j: Int)

private fun codeDrop(key: DropSeed, t: Float, rows: Int, speed: Float): CodeDrop {
    val (seed, c, j) = Triple(key.seed, key.c, key.j)
    val tail = rows * (D.CODE_TAIL_MIN + D.CODE_TAIL_RANGE * trailRandom(seed, c, SALT_TAIL + j))
    val travel = t * speed * (1f + D.CODE_DROP_FASTER * j) + trailRandom(seed, c, SALT_DROP + j) * rows * 2
    val loop = rows + tail + rows * D.CODE_DROP_GAP * j
    return CodeDrop(head = travel % loop, tail = tail)
}

private fun dropAlpha(drop: CodeDrop, row: Int): Float {
    val d = drop.head - row
    return if (d >= 0f && d < drop.tail) D.CODE_TAIL_ALPHA * (1f - d / drop.tail) else 0f
}

private const val SEED_MIX = 31
private const val SALT_START = 11
private const val SALT_CELL = 12
private const val SALT_TAIL = 20
private const val SALT_DROP = 9
private const val SALT_JITTER = 13
private const val SALT_IDLE = 14
private const val SALT_FLICK = 3
private const val SALT_SIZE = 5
