package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.model.OnboardingProgress

/**
 * What the onboarding of the home reads and writes outside its own state: the saved progress
 * ([OnboardingPreferences]), the home app role, the last build seen ([SystemSettings]) and the two settings the tour
 * switches on ([DrawerSettings], [AppearanceSettings]).
 */
interface OnboardingStorage {
    /** The saved progress, or null on a fresh install that never resolved it. */
    fun readProgress(): OnboardingProgress?

    /** Saves [progress]. */
    fun writeProgress(progress: OnboardingProgress)

    /** Whether this launcher is the home app now. */
    fun isDefaultLauncher(): Boolean

    /** The build whose release notes were seen last; 0 on a fresh install. */
    val lastSeenVersionCode: Int

    /** The swipe up that opens the apps list. */
    var isSwipeUpAllAppsEnabled: Boolean

    /** The themed app icons. */
    var isThemedAppIconsEnabled: Boolean
}

/** [OnboardingStorage] over the real [settings], [system], [drawer] and [appearance] settings. */
class OnboardingSettingsStorage(
    private val settings: SettingsRepository,
    private val system: SystemSettings,
    private val drawer: DrawerSettings,
    private val appearance: AppearanceSettings,
) : OnboardingStorage {
    override fun readProgress(): OnboardingProgress? = settings.onboarding.read()

    override fun writeProgress(progress: OnboardingProgress) = settings.onboarding.write(progress)

    override fun isDefaultLauncher(): Boolean = settings.checkDefaultLauncher()

    override val lastSeenVersionCode: Int
        get() = system.lastSeenVersionCode

    override var isSwipeUpAllAppsEnabled: Boolean
        get() = drawer.isSwipeUpAllAppsEnabled
        set(value) {
            drawer.isSwipeUpAllAppsEnabled = value
        }

    override var isThemedAppIconsEnabled: Boolean
        get() = appearance.isThemedAppIconsEnabled
        set(value) {
            appearance.isThemedAppIconsEnabled = value
        }
}
