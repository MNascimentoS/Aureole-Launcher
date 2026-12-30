package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.repository.GridSource
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.launch.LaunchPlace
import dev.mnascimentos.aureole.core.launch.LaunchRequest
import dev.mnascimentos.aureole.core.launch.LaunchResult
import dev.mnascimentos.aureole.core.launch.LaunchTarget
import dev.mnascimentos.aureole.util.AureoleShortcutItem

/**
 * The notice (no button) the home shows after [request] ended in [result]; null when it opened. A quick button whose
 * app is gone says so, since it stays on the home until the person changes it; anything else names what did not open.
 */
fun launchNoticeFor(request: LaunchRequest, result: LaunchResult): TextResource? = when {
    result == LaunchResult.Opened -> null
    result == LaunchResult.Uninstalled && request.place == LaunchPlace.QuickButton ->
        TextResource.fromResId(R.string.home_launch_app_uninstalled)
    else -> TextResource.fromResId(
        R.string.home_launch_could_not_open,
        request.label ?: TextResource.fromResId(R.string.home_launch_this_app)
    )
}

/** The package to sync at once after [request] ended in [result], so a gone app leaves the home; null otherwise. */
fun packageToSyncAfter(request: LaunchRequest, result: LaunchResult): String? =
    request.target.packageName.takeIf { result == LaunchResult.Uninstalled }

/** Opens one of an app's own shortcuts through [HomeScreenActions.onLaunch], named by its label in the notice. */
fun HomeScreenActions.launchAppShortcut(shortcut: AureoleShortcutItem) = onLaunch(
    LaunchRequest(
        target = LaunchTarget.Shortcut(shortcut.shortcutInfo),
        place = LaunchPlace.AppShortcut,
        label = TextResource.fromString(shortcut.label)
    )
)

/** What a tap on [app] in a list, the drawer, the search or a group opens: its launch screen, named by its label. */
fun homeAppLaunchRequest(app: AppInfo) = LaunchRequest(
    target = LaunchTarget.App(app.packageName),
    place = LaunchPlace.Home,
    label = TextResource.fromString(app.label)
)

/** The notice (no button) for a layout read from [source]; null when the saved layout read well. */
fun gridNoticeFor(source: GridSource): TextResource? = when (source) {
    GridSource.Read -> null
    GridSource.LastGood -> TextResource.fromResId(R.string.home_layout_restored)
    GridSource.Default -> TextResource.fromResId(R.string.home_layout_unreadable)
}
