package dev.mnascimentos.aureole.feature.secretgame.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameDrawing as D
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameTuning as T

/** RF-04/RF-05: geometria pura da nuvem, do código e da máscara, em larguras do rosto a partir da base. */
class SecretTrailEffectsTest {
    private val layout = SecretGameLayout(aspect = 2.144f, logoX = 0.5f, logoY = 0.425f, logoWidth = 0.33f)
    private val length = SecretGameState(layout, phase = SecretGamePhase.PLAY).faceTrail() / T.FACE_SIZE

    @Test
    fun `the mask is full on the hair and zero above the trail and below the eyes`() {
        val mask = secretTrailMask(D.TRAIL_MASK_CLOUD, length)
        assertEquals(1f, mask.alphaAt(0f, 0f), 0f)
        assertEquals(0f, mask.last().alpha, 0f)
        assertEquals(0f, mask.alphaAt(0f, -length - D.TRAIL_MASK_CLOUD), 0f)
        assertEquals(0f, mask.alphaAt(0f, D.TRAIL_MASK_CLOUD), 0f)
        assertEquals(D.TRAIL_MASK_STEPS + 1, mask.size)
    }

    @Test
    fun `the mask column follows the trail length and narrows`() {
        val mask = secretTrailMask(D.TRAIL_MASK_CODE, length)
        assertEquals(-length, mask.last().dy, EPS)
        assertEquals(D.TRAIL_MASK_CODE * (1f - D.TRAIL_MASK_NARROW), mask.last().radius, EPS)
    }

    @Test
    fun `clouds rise from the hair up the trail and fade at the top`() {
        repeat(SAMPLES) { step ->
            val clouds = secretCloudTrail(SEED, step * STEP_S, length)
            assertTrue(clouds.isNotEmpty())
            clouds.forEach { cloud ->
                assertTrue(cloud.circles.size >= MIN_CIRCLES)
                assertTrue(cloud.alpha in 0f..1f)
                assertTrue(cloud.circles.all { it.y < D.CLOUD_HALF_START && it.y > -length - 1f })
            }
        }
    }

    @Test
    fun `clouds rise at the average speed of the code drops`() {
        assertEquals(CODE_RISE, secretCodeRiseSpeed(), EPS_RISE)
        val fastest = secretFallSpeed(MAX_LEVEL) * T.TRAIL_SPEED + T.TRAIL_BASE
        listOf(length, fastest).forEach { trail ->
            val travel = trail + D.CLOUD_TRAVEL_EXTRA
            val rise = (secretCloudLaps(TIME_S + 1f, trail) - secretCloudLaps(TIME_S, trail)) * travel
            assertEquals(secretCodeRiseSpeed(), rise, EPS_RISE)
        }
    }

    @Test
    fun `a cloud climbs the trail at the code speed`() {
        val start = secretCloudTrail(SEED, 0f, length)
        val later = secretCloudTrail(SEED, SMALL_DT_S, length)
        val lowStart = start.minOf { c -> c.circles.minOf { it.y } }
        val lowLater = later.minOf { c -> c.circles.minOf { it.y } }
        val climbed = lowStart - lowLater
        assertEquals(secretCodeRiseSpeed() * SMALL_DT_S, climbed, secretCodeRiseSpeed() * SMALL_DT_S * CLIMB_TOLERANCE)
    }

    @Test
    fun `clouds shrink as they rise and are drawn from the back`() {
        val clouds = secretCloudTrail(SEED, TIME_S, length)
        val tops = clouds.map { c -> c.circles.maxOf { it.y } }
        assertTrue(tops.zipWithNext().all { (back, front) -> back <= front + EPS_ORDER })
        val low = clouds.last()
        val high = clouds.first()
        assertTrue(low.stroke >= high.stroke)
    }

    @Test
    fun `four waves of two or three clouds with a lighter stroke`() {
        repeat(SAMPLES) { step ->
            val clouds = secretCloudTrail(SEED + step, step * STEP_S, length)
            assertTrue(clouds.size in D.CLOUD_WAVES * 2..D.CLOUD_WAVES * D.CLOUD_MAX_PER_WAVE)
            clouds.forEach {
                assertTrue(it.stroke <= D.CLOUD_STROKE + EPS)
                assertTrue(it.stroke >= D.CLOUD_STROKE * D.CLOUD_STROKE_THIN - EPS)
            }
        }
        assertEquals(0.013f, D.CLOUD_STROKE, 0f)
        assertEquals(4, D.CLOUD_WAVES)
        assertEquals(D.CLOUD_MAX_PER_WAVE, 3)
    }

    @Test
    fun `about 40 percent of the clouds are dimmed and the rest full`() {
        val dims = (0 until DIM_SAMPLES).map { cloudDim(SEED, it, it % D.CLOUD_MAX_PER_WAVE) }
        val dimmed = dims.filter { it < 1f }
        assertTrue(dimmed.all { it in D.CLOUD_DIM_MIN..D.CLOUD_DIM_MAX })
        assertTrue(dims.filter { it >= 1f }.all { it == 1f })
        val share = dimmed.size.toFloat() / dims.size
        assertTrue(share in DIM_SHARE_MIN..DIM_SHARE_MAX)
    }

    @Test
    fun `a cloud keeps its dim while it rises`() {
        val key = KEY
        assertEquals(cloudDim(SEED, key, 1), cloudDim(SEED, key, 1), 0f)
        val alphas = (0 until SAMPLES).map { step -> secretCloudTrail(SEED, step * STEP_S, length).map { it.alpha } }
        assertTrue(alphas.flatten().any { it > 0f && it <= D.CLOUD_ALPHA * D.CLOUD_DIM_MAX })
        assertTrue(alphas.flatten().any { it > D.CLOUD_ALPHA * D.CLOUD_DIM_MAX })
    }

    @Test
    fun `code has six columns rising from the crown and never over the face`() {
        val cells = secretCodeCells(SEED, TIME_S, length)
        val columns = cells.map { cellColumn(it) }.toSet()
        assertEquals(SecretCodeColumns.size, columns.size)
        cells.forEach { cell ->
            val column = SecretCodeColumns[cellColumn(cell)]
            assertTrue(cell.y <= secretCrownY(column.x) + column.size * (D.CODE_START_MIN + D.CODE_START_RANGE))
            assertTrue(cell.glyph in D.CODE_GLYPHS.indices)
            assertTrue(cell.alpha in 0f..1f)
        }
        assertTrue(cells.any { it.isHead })
    }

    @Test
    fun `same id and time draw the same, other ids draw differently`() {
        assertEquals(secretCloudTrail(SEED, TIME_S, length), secretCloudTrail(SEED, TIME_S, length))
        assertEquals(secretCodeCells(SEED, TIME_S, length), secretCodeCells(SEED, TIME_S, length))
        assertNotEquals(secretCloudTrail(SEED, TIME_S, length), secretCloudTrail(OTHER, TIME_S, length))
        assertNotEquals(secretCodeCells(SEED, TIME_S, length), secretCodeCells(OTHER, TIME_S, length))
    }

    @Test
    fun `faces carry their id and the game clock, and no trail outside the fall`() {
        val face = SecretFace(ID, 0, 0.5f, SecretFaceKind.DREAMER, wobble = 0f)
        val playing = SecretGameState(layout, phase = SecretGamePhase.PLAY, clockMs = CLOCK_MS)
        val sprite = playing.faceSprite(face, 1f)
        assertEquals(ID, sprite.id)
        assertEquals(CLOCK_MS, sprite.timeMs)
        assertEquals(length * T.FACE_SIZE, sprite.trail, EPS)
        assertEquals(0f, playing.copy(phase = SecretGamePhase.COUNTDOWN).faceSprite(face, 1f).trail, 0f)
    }

    @Test
    fun `the hash is deterministic and spread in 0 to 1`() {
        val values = (0 until SAMPLES).map { trailRandom(SEED, it, 1) }
        assertTrue(values.all { it in 0f..1f })
        assertTrue(values.toSet().size > SAMPLES / 2)
        assertEquals(trailHash(1, 2, 3), trailHash(1, 2, 3))
    }

    private fun cellColumn(cell: SecretCodeCell): Int =
        SecretCodeColumns.indices.minBy { kotlin.math.abs(SecretCodeColumns[it].x - cell.x) }

    private companion object {
        const val SEED = 3
        const val OTHER = 8
        const val ID = 5
        const val TIME_S = 2.4f
        const val STEP_S = 0.37f
        const val SAMPLES = 40
        const val CLOCK_MS = 1234L
        const val MIN_CIRCLES = 3
        const val EPS = 0.0001f
        const val EPS_ORDER = 0.3f
        const val DIM_SAMPLES = 2000
        const val DIM_SHARE_MIN = 0.35f
        const val DIM_SHARE_MAX = 0.45f
        const val KEY = 4001
        const val CODE_RISE = 0.79f
        const val EPS_RISE = 0.01f
        const val MAX_LEVEL = 40
        const val SMALL_DT_S = 0.01f
        const val CLIMB_TOLERANCE = 0.5f
    }
}
