package dev.mnascimentos.aureole.feature.secretgame.model

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.random.Random
import dev.mnascimentos.aureole.feature.secretgame.model.SecretGameTuning as T

class SecretMusicTest {
    private val layout = SecretGameLayout(aspect = 2.144f, logoX = 0.5f, logoY = 0.425f, logoWidth = 0.33f)
    private val engine = SecretGameEngine(Random(SEED))

    private fun music(state: SecretGameState, isSoundOn: Boolean = true) = secretMusicFor(state, isSoundOn)

    private fun countdownAt(label: SecretCountdownLabel) =
        SecretGameState(layout = layout, phase = SecretGamePhase.COUNTDOWN, phaseMs = T.COUNT_STEP_MS * label.ordinal)

    @Test
    fun `silent in 3, 2, 1 and starts on GO`() {
        assertEquals(SecretMusicState.STOPPED, music(countdownAt(SecretCountdownLabel.THREE)))
        assertEquals(SecretMusicState.STOPPED, music(countdownAt(SecretCountdownLabel.TWO)))
        assertEquals(SecretMusicState.STOPPED, music(countdownAt(SecretCountdownLabel.ONE)))
        assertEquals(SecretMusicState.PLAYING, music(countdownAt(SecretCountdownLabel.GO)))
    }

    @Test
    fun `each phase maps to the table of RF-08`() {
        val expected = mapOf(
            SecretGamePhase.ENTER to SecretMusicState.STOPPED,
            SecretGamePhase.INTIMIDATE to SecretMusicState.STOPPED,
            SecretGamePhase.PLAY to SecretMusicState.PLAYING,
            SecretGamePhase.PAUSED to SecretMusicState.PAUSED,
            SecretGamePhase.EXPLODE to SecretMusicState.STOPPED,
            SecretGamePhase.RESULT to SecretMusicState.STOPPED,
            SecretGamePhase.EXIT to SecretMusicState.STOPPED,
            SecretGamePhase.DONE to SecretMusicState.STOPPED,
        )
        expected.forEach { (phase, music) ->
            assertEquals(phase.name, music, music(SecretGameState(layout = layout, phase = phase)))
        }
    }

    @Test
    fun `sound off keeps the music paused where it would play`() {
        val play = SecretGameState(layout = layout, phase = SecretGamePhase.PLAY)
        assertEquals(SecretMusicState.PAUSED, music(play, isSoundOn = false))
        assertEquals(SecretMusicState.PAUSED, music(countdownAt(SecretCountdownLabel.GO), isSoundOn = false))
        assertEquals(SecretMusicState.PAUSED, music(play.copy(phase = SecretGamePhase.PAUSED), isSoundOn = false))
        assertEquals(SecretMusicState.STOPPED, music(countdownAt(SecretCountdownLabel.ONE), isSoundOn = false))
    }

    @Test
    fun `a run plays from GO, pauses, resumes and stops on the crash`() {
        val targets = mutableListOf<SecretMusicState>()
        fun record(state: SecretGameState) {
            val target = music(state)
            if (targets.lastOrNull() != target) targets += target
        }
        var state = engine.start(layout, bestScore = 0)
        record(state)
        while (state.phase != SecretGamePhase.PLAY) {
            state = engine.step(state, STEP).state
            record(state)
        }
        state = engine.onBack(state).state
        record(state)
        state = engine.onTap(state)
        record(state)
        state = engine.onLifecyclePause(state)
        record(state)
        state = engine.onTap(state).copy(spawnCooldownMs = BIG)
        record(state)
        val face = SecretFace(id = 9, lane = state.lane, y = state.shipY, kind = SecretFaceKind.DREAMER, wobble = 0f)
        state = engine.step(state.copy(faces = listOf(face)), STEP).state
        record(state)

        assertEquals(SecretGamePhase.EXPLODE, state.phase)
        val expected = listOf(
            SecretMusicState.STOPPED,
            SecretMusicState.PLAYING,
            SecretMusicState.PAUSED,
            SecretMusicState.PLAYING,
            SecretMusicState.PAUSED,
            SecretMusicState.PLAYING,
            SecretMusicState.STOPPED,
        )
        assertEquals(expected, targets)
    }

    @Test
    fun `back while paused exits and stops`() {
        var state = engine.start(layout, bestScore = 0)
        while (state.phase != SecretGamePhase.PLAY) state = engine.step(state, STEP).state
        val paused = engine.onBack(state).state
        assertEquals(SecretMusicState.PAUSED, music(paused))
        assertEquals(SecretMusicState.STOPPED, music(engine.onBack(paused).state))
    }

    private companion object {
        const val SEED = 5
        const val STEP = 16L
        const val BIG = 1_000_000f
    }
}
