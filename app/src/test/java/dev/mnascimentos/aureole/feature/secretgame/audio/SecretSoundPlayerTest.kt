package dev.mnascimentos.aureole.feature.secretgame.audio

import dev.mnascimentos.aureole.feature.secretgame.model.SecretSound
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class SecretSoundPlayerTest {

    @Test
    fun `when playing every sound and releasing, should not fail`() {
        val player = SecretSoundPlayer(RuntimeEnvironment.getApplication())

        SecretSound.entries.forEach(player::play)
        player.release()
    }

    @Test
    fun `every sound plays at full volume, the balance lives in the files`() {
        val player = SecretSoundPlayer(RuntimeEnvironment.getApplication())
        val pool = checkNotNull(player.pool)

        SecretSound.entries.forEach(player::play)

        SecretSound.entries.forEach { sound ->
            val playback = shadowOf(pool).getResourcePlaybacks(sound.rawRes()).single()
            assertEquals(FULL_VOLUME, playback.leftVolume, 0f)
            assertEquals(FULL_VOLUME, playback.rightVolume, 0f)
        }
        player.release()
    }

    @Test
    fun `when disabled, should ignore play and release`() {
        val player = SecretSoundPlayer(RuntimeEnvironment.getApplication(), isEnabled = false)
        assertNull(player.pool)

        SecretSound.entries.forEach(player::play)
        player.release()
    }
}
