package dev.mnascimentos.aureole.feature.secretgame.audio

import android.media.MediaPlayer
import android.os.Looper
import dev.mnascimentos.aureole.feature.secretgame.model.SecretMusicState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.ShadowMediaPlayer.State
import org.robolectric.shadows.util.DataSource
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
class SecretMusicPlayerTest {
    private val context = RuntimeEnvironment.getApplication()
    private lateinit var music: SecretMusicPlayer

    @Before
    fun setUp() {
        ShadowMediaPlayer.addMediaInfo(
            DataSource.toDataSource(context, secretMusicUri(context)),
            ShadowMediaPlayer.MediaInfo(TRACK_MS, 0),
        )
        music = SecretMusicPlayer(context)
    }

    @After
    fun tearDown() {
        music.release()
    }

    private val media: MediaPlayer get() = checkNotNull(music.player)

    private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    @Test
    fun `starts stopped, looping and at full volume`() {
        assertEquals(State.PREPARED, shadowOf(media).state)
        assertTrue(media.isLooping)
        assertEquals(FULL_VOLUME, shadowOf(media).leftVolume, 0f)
    }

    @Test
    fun `playing starts and pausing keeps the position`() {
        music.apply(SecretMusicState.PLAYING)
        assertEquals(State.STARTED, shadowOf(media).state)
        idle(PLAYED_MS)
        music.apply(SecretMusicState.PAUSED)
        assertEquals(State.PAUSED, shadowOf(media).state)
        val at = media.currentPosition
        assertTrue("position $at", at >= PLAYED_MS)

        music.apply(SecretMusicState.PLAYING)
        assertEquals(State.STARTED, shadowOf(media).state)
        assertTrue(media.currentPosition >= at)
    }

    @Test
    fun `stopping fades out, pauses and goes back to the start`() {
        music.apply(SecretMusicState.PLAYING)
        idle(PLAYED_MS)
        music.apply(SecretMusicState.STOPPED)
        idle(MUSIC_FADE_OUT_MS / 2)
        assertEquals(State.STARTED, shadowOf(media).state)
        assertTrue(shadowOf(media).leftVolume < FULL_VOLUME)

        idle(MUSIC_FADE_OUT_MS)
        assertEquals(State.PAUSED, shadowOf(media).state)
        assertEquals(0, media.currentPosition)
        assertEquals(FULL_VOLUME, shadowOf(media).leftVolume, 0f)
    }

    @Test
    fun `playing during the fade restarts from the beginning at full volume`() {
        music.apply(SecretMusicState.PLAYING)
        idle(PLAYED_MS)
        music.apply(SecretMusicState.STOPPED)
        idle(MUSIC_FADE_OUT_MS / 2)
        music.apply(SecretMusicState.PLAYING)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(State.STARTED, shadowOf(media).state)
        assertTrue(media.currentPosition < PLAYED_MS)
        assertEquals(FULL_VOLUME, shadowOf(media).leftVolume, 0f)
        idle(MUSIC_FADE_OUT_MS)
        assertEquals(State.STARTED, shadowOf(media).state)
    }

    @Test
    fun `stopping from pause goes back to the start without playing`() {
        music.apply(SecretMusicState.PLAYING)
        idle(PLAYED_MS)
        music.apply(SecretMusicState.PAUSED)
        music.apply(SecretMusicState.STOPPED)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(State.PAUSED, shadowOf(media).state)
        assertEquals(0, media.currentPosition)
    }

    @Test
    fun `the same target twice does nothing and paused before playing never starts`() {
        music.apply(SecretMusicState.PAUSED)
        assertEquals(State.PREPARED, shadowOf(media).state)
        music.apply(SecretMusicState.PLAYING)
        idle(PLAYED_MS)
        val at = media.currentPosition
        music.apply(SecretMusicState.PLAYING)
        assertEquals(at, media.currentPosition)
        assertEquals(SecretMusicState.PLAYING, music.target)
    }

    @Test
    fun `release frees the player and later calls are ignored`() {
        music.apply(SecretMusicState.PLAYING)
        music.apply(SecretMusicState.STOPPED)
        music.release()
        assertNull(music.player)
        music.apply(SecretMusicState.PLAYING)
        idle(MUSIC_FADE_OUT_MS)
        music.release()
    }

    @Test
    fun `when disabled, creates nothing and ignores every call`() {
        val disabled = SecretMusicPlayer(context, isEnabled = false)
        assertNull(disabled.player)
        SecretMusicState.entries.forEach(disabled::apply)
        disabled.release()
    }

    @Test
    fun `a file that fails to load leaves the music silent`() {
        ShadowMediaPlayer.resetStaticState()
        val broken = SecretMusicPlayer(context)
        broken.apply(SecretMusicState.PLAYING)
        broken.release()
    }

    private companion object {
        const val TRACK_MS = 144_120
        const val PLAYED_MS = 2_000L
    }
}
