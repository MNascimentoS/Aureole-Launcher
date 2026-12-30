package dev.mnascimentos.aureole.core.launch

import android.content.pm.ShortcutInfo
import dev.mnascimentos.aureole.core.designsystem.model.TextResource

/** What a tap that opens something ended in. */
enum class LaunchResult {
    Opened,

    /** The app is not on the device anymore. */
    Uninstalled,

    /** The app is there but did not open (disabled, blocked, no screen to start). */
    Failed,
}

/** Where the tap came from; only this and the kind of error go to the crash report, never a name. */
enum class LaunchPlace(val key: String) {
    Home("home"),
    Folder("folder"),
    QuickButton("quick_button"),
    AppShortcut("app_shortcut"),
    Clock("clock"),
}

/** The kind of error a failed opening had, for the crash report. */
enum class LaunchError(val key: String) {
    NoIntent("no_intent"),
    NotFound("activity_not_found"),
    Security("security"),
    IllegalState("illegal_state"),
}

/** What a tap opens. */
sealed interface LaunchTarget {
    /** The app's package, when there is one: the one to check and sync when it does not open. */
    val packageName: String?

    /** An app: its [activityName] when known, else its launch screen. */
    data class App(override val packageName: String, val activityName: String? = null) : LaunchTarget

    /** One of the app's own shortcuts (long press menu). */
    data class Shortcut(val info: ShortcutInfo) : LaunchTarget {
        override val packageName: String get() = info.`package`
    }

    /** The voice assistant of the device. */
    data object Assistant : LaunchTarget {
        override val packageName: String? = null
    }

    /** A system shortcut ("Calendar", "Wi-Fi Settings"...) of the quick button or the clock. */
    data class SystemIntent(val target: String) : LaunchTarget {
        override val packageName: String? = null
    }
}

/** A tap that opens [target] from [place]; [label] is the name the notice shows when it does not open. */
data class LaunchRequest(
    val target: LaunchTarget,
    val place: LaunchPlace,
    val label: TextResource? = null,
)
