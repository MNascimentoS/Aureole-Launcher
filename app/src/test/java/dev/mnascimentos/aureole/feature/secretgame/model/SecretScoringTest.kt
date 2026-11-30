package dev.mnascimentos.aureole.feature.secretgame.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameTuning as T

/** RF-01: o rosto pontua no passo em que o centro dele cruza o centro da nave, uma vez só. */
class SecretScoringTest {
    private val layout = SecretGameLayout(aspect = 2.144f, logoX = 0.5f, logoY = 0.425f, logoWidth = 0.33f)
    private val playing = SecretGameState(layout, phase = SecretGamePhase.PLAY, spawnCooldownMs = BIG)
    private val otherLane = (playing.lane + 1) % T.LANE_COUNT

    private fun advance(state: SecretGameState): SecretGameStep = state.stepPlay(STEP, Random(SEED))

    private fun face(y: Float, lane: Int = otherLane, scored: Boolean = false) =
        SecretFace(ID, lane, y, SecretFaceKind.DREAMER, wobble = 0f, scored = scored)

    @Test
    fun `scores in the step the face centre crosses the ship centre`() {
        val before = advance(playing.copy(faces = listOf(face(playing.shipY - FAR))))
        assertEquals(0, before.state.score)
        val crossing = advance(playing.copy(faces = listOf(face(playing.shipY - EPS))))
        assertEquals(T.POINTS_PER_FACE, crossing.state.score)
        assertTrue(crossing.state.faces.single().scored)
    }

    @Test
    fun `a face scores only once while it keeps falling`() {
        var state = advance(playing.copy(faces = listOf(face(playing.shipY - EPS)))).state
        repeat(STEPS_TO_LEAVE) { state = advance(state).state }
        assertEquals(T.POINTS_PER_FACE, state.score)
        assertTrue(state.faces.isEmpty())
    }

    @Test
    fun `passedShip is false before the line and for a scored face`() {
        assertFalse(playing.passedShip(face(playing.shipY - EPS)))
        assertTrue(playing.passedShip(face(playing.shipY)))
        assertFalse(playing.passedShip(face(playing.shipY, scored = true)))
    }

    @Test
    fun `level up comes when the crossing face reaches 100`() {
        val result = advance(playing.copy(score = 90, faces = listOf(face(playing.shipY - EPS))))
        assertEquals(listOf(SecretGameEvent.LevelUp(1)), result.events)
        assertEquals(T.LEVEL_FLASH_MS, result.state.levelFlashMs)
    }

    @Test
    fun `a face hitting the ship in the crossing step does not score`() {
        val result = advance(playing.copy(score = 20, faces = listOf(face(playing.shipY - EPS, lane = playing.lane))))
        assertEquals(SecretGamePhase.EXPLODE, result.state.phase)
        assertEquals(20, result.state.score)
        assertTrue(result.events.contains(SecretGameEvent.GameOver(20)))
    }

    @Test
    fun `a scored face that hits later keeps the points`() {
        val scored = face(playing.shipY, lane = playing.lane, scored = true)
        val result = advance(playing.copy(score = 30, faces = listOf(scored)))
        assertEquals(SecretGamePhase.EXPLODE, result.state.phase)
        assertEquals(30, result.state.score)
        assertTrue(result.events.contains(SecretGameEvent.GameOver(30)))
    }

    private companion object {
        const val SEED = 3
        const val STEP = 16L
        const val ID = 42
        const val BIG = 1_000_000f
        const val EPS = 0.0001f
        const val FAR = 0.2f
        const val STEPS_TO_LEAVE = 400
    }
}
