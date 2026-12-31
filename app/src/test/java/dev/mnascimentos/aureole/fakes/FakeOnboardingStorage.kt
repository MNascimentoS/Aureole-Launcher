package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.data.model.OnboardingProgress
import dev.mnascimentos.aureole.core.data.repository.OnboardingStorage

/** The onboarding progress and settings in memory; every progress written is kept in [written]. */
class FakeOnboardingStorage(
    var saved: OnboardingProgress? = null,
    var isDefault: Boolean = false,
    override var lastSeenVersionCode: Int = 0,
    override var isSwipeUpAllAppsEnabled: Boolean = false,
    override var isThemedAppIconsEnabled: Boolean = false,
) : OnboardingStorage {
    val written = mutableListOf<OnboardingProgress>()

    override fun readProgress(): OnboardingProgress? = saved

    override fun writeProgress(progress: OnboardingProgress) {
        written += progress
        saved = progress
    }

    override fun isDefaultLauncher(): Boolean = isDefault
}
