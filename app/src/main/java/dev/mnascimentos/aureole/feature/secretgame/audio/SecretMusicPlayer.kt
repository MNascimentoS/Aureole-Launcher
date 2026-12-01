package dev.mnascimentos.aureole.feature.secretgame.audio

import android.content.ContentResolver
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.feature.secretgame.model.SecretMusicState

/** Saída da música na batida (`jogo-secreto-musica` D-03). */
internal const val MUSIC_FADE_OUT_MS = 300L
internal const val MUSIC_FADE_STEPS = 10
private const val SILENT = 0f

/** Endereço do `res/raw/secret_music.ogg` para o [MediaPlayer]. */
internal fun secretMusicUri(context: Context): Uri = Uri.Builder()
    .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
    .authority(context.packageName)
    .appendPath(R.raw.secret_music.toString())
    .build()

/**
 * Música da partida num [MediaPlayer] em loop (`jogo-secreto-musica` RF-09). [apply] recebe o alvo de
 * `secretMusicFor` e só age quando ele muda: PLAYING começa (do início, depois de uma parada) ou continua; PAUSED
 * pausa na posição; STOPPED sai em fade de [MUSIC_FADE_OUT_MS] e volta para o início. Volume cheio: o equilíbrio
 * com os efeitos está no arquivo. Com [isEnabled] falso (previews) ou se o arquivo falhar, fica mudo sem erro.
 * Quem cria chama [release] ao fechar o jogo.
 */
class SecretMusicPlayer(context: Context, isEnabled: Boolean = true) {
    internal var player: MediaPlayer? = if (isEnabled) buildPlayer(context) else null
        private set
    internal var target = SecretMusicState.STOPPED
        private set
    private val handler = Handler(Looper.getMainLooper())
    private var fade: Runnable? = null

    fun apply(next: SecretMusicState) {
        if (next == target) return
        target = next
        val media = player ?: return
        finishFade(media)
        when (next) {
            SecretMusicState.PLAYING -> media.start()
            SecretMusicState.PAUSED -> if (media.isPlaying) media.pause()
            SecretMusicState.STOPPED -> if (media.isPlaying) fadeOut(media) else media.seekTo(0)
        }
    }

    fun release() {
        fade?.let(handler::removeCallbacks)
        fade = null
        player?.release()
        player = null
    }

    private fun fadeOut(media: MediaPlayer) {
        val stepMs = MUSIC_FADE_OUT_MS / MUSIC_FADE_STEPS
        var step = 0
        val tick = object : Runnable {
            override fun run() {
                step++
                if (step >= MUSIC_FADE_STEPS) {
                    finishFade(media)
                } else {
                    val volume = FULL_VOLUME - FULL_VOLUME * step / MUSIC_FADE_STEPS
                    media.setVolume(volume, volume)
                    handler.postDelayed(this, stepMs)
                }
            }
        }
        fade = tick
        handler.postDelayed(tick, stepMs)
    }

    /** Termina um fade em andamento na hora: pausa, volta para o início e devolve o volume cheio. */
    private fun finishFade(media: MediaPlayer) {
        val running = fade ?: return
        handler.removeCallbacks(running)
        fade = null
        media.setVolume(SILENT, SILENT)
        if (media.isPlaying) media.pause()
        media.seekTo(0)
        media.setVolume(FULL_VOLUME, FULL_VOLUME)
    }

    private fun buildPlayer(context: Context): MediaPlayer? {
        val media = MediaPlayer()
        val ready = runCatching {
            media.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            media.setDataSource(context, secretMusicUri(context))
            media.isLooping = true
            media.setVolume(FULL_VOLUME, FULL_VOLUME)
            media.prepare()
        }.isSuccess
        if (!ready) {
            media.release()
            return null
        }
        media.setOnErrorListener { _, _, _ ->
            release()
            true
        }
        return media
    }
}
