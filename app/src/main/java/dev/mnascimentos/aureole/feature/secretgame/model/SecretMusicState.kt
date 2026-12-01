package dev.mnascimentos.aureole.feature.secretgame.model

/** O que a música da partida (`res/raw/secret_music.ogg`) deve estar fazendo agora. */
enum class SecretMusicState { PLAYING, PAUSED, STOPPED }

/**
 * Música da partida (`jogo-secreto-musica` RF-08): toca do VAI da contagem até a batida, pausa na pausa (e com o
 * som desligado) e fica parada no resto (entrada, 3/2/1, explosão, resultado, saída).
 */
fun secretMusicFor(state: SecretGameState, isSoundOn: Boolean): SecretMusicState {
    val running = state.phase == SecretGamePhase.PLAY || state.countdownLabel() == SecretCountdownLabel.GO
    return when {
        running && isSoundOn -> SecretMusicState.PLAYING
        running || state.phase == SecretGamePhase.PAUSED -> SecretMusicState.PAUSED
        else -> SecretMusicState.STOPPED
    }
}
