package dev.mnascimentos.aureole.feature.secretgame.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import dev.mnascimentos.aureole.feature.secretgame.audio.SecretMusicPlayer
import dev.mnascimentos.aureole.feature.secretgame.audio.SecretSoundPlayer
import dev.mnascimentos.aureole.feature.secretgame.model.SecretMusicState
import dev.mnascimentos.aureole.feature.secretgame.model.SecretSound

/** The [SecretSoundPlayer] of this screen: loaded once and released when the screen leaves. */
@Composable
fun rememberSecretSoundPlayer(): SecretSoundPlayer {
    val context = LocalContext.current.applicationContext
    val isPreview = LocalInspectionMode.current
    val player = remember { SecretSoundPlayer(context, isEnabled = !isPreview) }
    DisposableEffect(player) { onDispose { player.release() } }
    return player
}

/** Drives the game music: hands each new [target] (from `secretMusicFor`) to this game's [SecretMusicPlayer]. */
@Composable
fun SecretMusicEffect(target: SecretMusicState) {
    val music = rememberSecretMusicPlayer()
    LaunchedEffect(music, target) { music.apply(target) }
}

/** The [SecretMusicPlayer] of one open game: created with the overlay and released when the game closes. */
@Composable
fun rememberSecretMusicPlayer(): SecretMusicPlayer {
    val context = LocalContext.current.applicationContext
    val isPreview = LocalInspectionMode.current
    val player = remember { SecretMusicPlayer(context, isEnabled = !isPreview) }
    DisposableEffect(player) { onDispose { player.release() } }
    return player
}

/** What happens when the game opens (5 taps or Play in the popup): the open sound, if on, then [onOpened]. */
fun SecretSoundPlayer.onGameOpened(isSoundOn: Boolean, onOpened: () -> Unit): () -> Unit = {
    if (isSoundOn) play(SecretSound.OPEN)
    onOpened()
}
