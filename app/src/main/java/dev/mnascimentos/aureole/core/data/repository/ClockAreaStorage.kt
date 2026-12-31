package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.model.ClockConfig
import kotlinx.coroutines.flow.StateFlow

/** What the clock area of the home reads and writes of the own looks of the clocks ([ClockConfigRepository]). */
interface ClockConfigStorage {
    /** Every saved clock config by grid item id. */
    val configs: StateFlow<Map<String, ClockConfig>>

    /** The look a new clock starts with. */
    fun defaultConfig(): ClockConfig

    /** Copies the old single clock look to the clocks of the layouts, once per install. */
    suspend fun ensureMigrated()

    /** Saves the config of the clock [itemId]. */
    suspend fun save(itemId: String, config: ClockConfig)

    /** Deletes the config of the clock [itemId]. */
    suspend fun remove(itemId: String)
}

/** What the clock area of the home reads and writes of the clock look of the settings ([ClockSettings]). */
interface ClockLookStorage {
    /** Writes [config] as the clock look of the settings, the look of every clock without a config of its own. */
    fun saveClockLook(config: ClockConfig)

    /** Puts the factory look back on the settings clock look and returns the look now saved. */
    fun resetClockLook(): ClockConfig

    /** Hides the onboarding notice of the clock editor for good. */
    fun dismissClockSaveHint()
}
