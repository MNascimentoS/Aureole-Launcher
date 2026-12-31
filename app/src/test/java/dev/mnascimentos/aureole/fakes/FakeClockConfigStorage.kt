package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.data.repository.ClockConfigStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/** The own clock looks in memory, with every save and delete recorded in call order. */
class FakeClockConfigStorage(var default: ClockConfig = ClockConfig()) : ClockConfigStorage {
    private val saved = MutableStateFlow<Map<String, ClockConfig>>(emptyMap())
    override val configs: StateFlow<Map<String, ClockConfig>> = saved

    val saves = mutableListOf<Pair<String, ClockConfig>>()
    val removes = mutableListOf<String>()
    var migrations = 0
        private set

    override fun defaultConfig(): ClockConfig = default

    override suspend fun ensureMigrated() {
        migrations++
    }

    override suspend fun save(itemId: String, config: ClockConfig) {
        saves += itemId to config
        saved.update { it + (itemId to config) }
    }

    override suspend fun remove(itemId: String) {
        removes += itemId
        saved.update { it - itemId }
    }

    /** Puts [configs] in the store as if another part of the app had saved them. */
    fun emit(configs: Map<String, ClockConfig>) {
        saved.value = configs
    }
}
