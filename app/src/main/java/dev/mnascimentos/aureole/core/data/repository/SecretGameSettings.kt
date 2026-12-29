package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * The hidden game: best score, whether it was ever opened and its sound. It has its own preferences file; the keys
 * came from the old settings file ([SettingsAreaMigration]).
 */
class SecretGameSettings(private val context: Context) {

    internal val prefs: SharedPreferences
        get() = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Best score of the hidden game; only [updateSecretBestScore] raises it. */
    val secretBestScore: Int
        get() = prefs.getInt(KEY_SECRET_BEST_SCORE, 0)

    /** Saves [score] when it beats the stored best; returns whether it did. */
    fun updateSecretBestScore(score: Int): Boolean {
        if (score <= secretBestScore) return false
        prefs.edit { putInt(KEY_SECRET_BEST_SCORE, score) }
        return true
    }

    /** Whether the hidden game was ever opened; anyone with a saved best score counts as having played. */
    var secretGamePlayed: Boolean
        get() = prefs.getBoolean(KEY_SECRET_GAME_PLAYED, secretBestScore > 0)
        set(value) = prefs.edit { putBoolean(KEY_SECRET_GAME_PLAYED, value) }

    /** Sound effects of the hidden game (on by default). */
    var secretSoundOn: Boolean
        get() = prefs.getBoolean(KEY_SECRET_SOUND_ON, true)
        set(value) = prefs.edit { putBoolean(KEY_SECRET_SOUND_ON, value) }

    companion object {
        const val PREFS_NAME = "aureole_secret_game_settings_prefs"
        private const val KEY_SECRET_BEST_SCORE = "secret_game_best_score"
        private const val KEY_SECRET_GAME_PLAYED = "secret_game_played"
        private const val KEY_SECRET_SOUND_ON = "secret_game_sound_on"

        /** Every key this file took over from the old settings file. */
        internal val MIGRATED_KEYS: Set<String> = setOf(
            KEY_SECRET_BEST_SCORE,
            KEY_SECRET_GAME_PLAYED,
            KEY_SECRET_SOUND_ON
        )
    }
}
