package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.data.repository.HomeTogglePrefs

/** The settings the home menus toggle, in memory. */
class FakeHomeTogglePrefs(
    override var isLeftHandedMode: Boolean = false,
    override var isContainerEnabled: Boolean = false,
    override var containerPosition: String = "",
    override var homeButtonOpensAllApps: Boolean = false,
) : HomeTogglePrefs
