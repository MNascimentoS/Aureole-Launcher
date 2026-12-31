package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.data.repository.ClockLookStorage

/** The clock look of the settings in memory; a reset brings the factory look. */
class FakeClockLookStorage(var look: ClockConfig = ClockConfig()) : ClockLookStorage {
    val savedLooks = mutableListOf<ClockConfig>()
    var resets = 0
        private set
    var isSaveHintDismissed = false
        private set

    override fun saveClockLook(config: ClockConfig) {
        savedLooks += config
        look = config
    }

    override fun resetClockLook(): ClockConfig {
        resets++
        look = ClockConfig()
        return look
    }

    override fun dismissClockSaveHint() {
        isSaveHintDismissed = true
    }
}
