package dev.mnascimentos.aureole.feature.settings.extensions

import dev.mnascimentos.aureole.feature.settings.SettingsViewModel

/** Saves the hidden game's score when it is a new best and publishes the best score. */
fun SettingsViewModel.onSecretGameOver(score: Int) {
    secretGameSettings.updateSecretBestScore(score)
    updateUiState { it.copy(secretBestScore = secretGameSettings.secretBestScore) }
}

/** The hidden game was opened (5th tap): remembers it, so the "Muito obrigado!" shine stops. */
fun SettingsViewModel.onSecretGameOpened() {
    secretGameSettings.secretGamePlayed = true
    updateUiState { it.copy(secretGamePlayed = true) }
}

/** Flips the game's sound on/off and saves it. */
fun SettingsViewModel.onSecretSoundToggled() {
    secretGameSettings.secretSoundOn = !secretGameSettings.secretSoundOn
    updateUiState { it.copy(secretSoundOn = secretGameSettings.secretSoundOn) }
}
