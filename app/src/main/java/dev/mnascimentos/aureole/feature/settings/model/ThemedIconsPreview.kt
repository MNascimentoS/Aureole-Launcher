package dev.mnascimentos.aureole.feature.settings.model

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt

/** Sizes and times of the preview of "Themed icons" (general-changes-home RF-05, D-03 to D-05). */
object ThemedIconsPreviewMetrics {
    val IconSize: Dp = 56.dp
    val IconGap: Dp = 20.dp
    const val COUNT = 4

    /** One icon starts this long after the one before it. */
    const val STAGGER_MS = 80L

    /** A whole pulse, from the original icon to the themed one. */
    const val PULSE_MS = 600

    /** From the tap to the preview leaving on its own. */
    const val STAY_MS = 3000L

    const val SHRINK_SCALE = 0.84f
    const val BOUNCE_SCALE = 1.06f
    const val SHRINK_AT = 0.4f
    const val BOUNCE_AT = 0.8f
    const val FADE_START = 0.25f
    const val FADE_END = 0.55f
}

/**
 * System shortcuts whose apps the preview shows, in order: the four every device has, then the ones that fill in
 * for a missing one (D-06 D). The names are the targets of the quick button shortcuts.
 */
val THEMED_ICONS_PREVIEW_TARGETS: List<String> =
    listOf("Dialer", "Contacts", "Calendar", "Camera", "Messages", "Settings", "Clock", "Browser")

/** An installed app as the choice of the preview sees it. */
data class PreviewAppRef(val packageName: String, val label: String)

/**
 * The apps of the preview, by package: for each shortcut of [resolved] (the packages that answer it, the default
 * first) the first one that is [installed], in order, then the first of the list from A to Z; never one twice, at
 * most [count], fewer when the device has fewer.
 */
fun themedIconsPreviewPackages(
    resolved: List<List<String>>,
    installed: List<PreviewAppRef>,
    count: Int = ThemedIconsPreviewMetrics.COUNT
): List<String> {
    val installedPackages = installed.mapTo(HashSet()) { it.packageName }
    val fromShortcuts = resolved.mapNotNull { candidates -> candidates.firstOrNull { it in installedPackages } }
    val alphabetical = installed.sortedBy { it.label.lowercase() }.map { it.packageName }
    return (fromShortcuts + alphabetical).distinct().take(count)
}

/**
 * Whether the preview of "Themed icons" is up. It shows on a tap of the switch and leaves on its own; [taps] tells
 * the taps apart, so the wait of an older tap does not hide what a newer one is showing.
 */
data class ThemedIconsPreviewState(val isShown: Boolean = false, val taps: Int = 0)

/** The switch changed: the preview shows, and its stay starts over. */
fun ThemedIconsPreviewState.tapped(): ThemedIconsPreviewState =
    ThemedIconsPreviewState(isShown = true, taps = taps + 1)

/** The stay of the tap number [tap] is over: the preview leaves, unless a newer tap restarted it. */
fun ThemedIconsPreviewState.stayOver(tap: Int): ThemedIconsPreviewState =
    if (tap == taps) copy(isShown = false) else this

/** What sits above the Appearance sheet. */
enum class AppearancePreviewKind { PICKER, THEMED_ICONS }

/**
 * The preview above the Appearance sheet, or null for none (D-49): the one of the open picker [inner]; on the list,
 * the icons of "Themed icons" while [themedIcons] is shown. In landscape a preview moves the sheet to the side, so
 * the list gets none there and stays where it is (D-08).
 */
fun appearancePreviewKind(
    inner: SettingsInnerKind?,
    themedIcons: ThemedIconsPreviewState,
    isLandscape: Boolean
): AppearancePreviewKind? = when {
    inner != null -> AppearancePreviewKind.PICKER
    themedIcons.isShown && !isLandscape -> AppearancePreviewKind.THEMED_ICONS
    else -> null
}

/**
 * Whether the list of Appearance keeps the room of the icons of "Themed icons" above the sheet while they are not
 * shown: the sheet stops below a preview, so without the room it would move each time they come and go. Only where
 * they show at all: on the list ([inner] null), and not in landscape. A short screen ([screenHeightDp] under
 * [THEMED_ICONS_ROOM_MIN_SCREEN_DP]) has no room to spare: there the rows take most of it, and the sheet keeps the
 * height it has in the Customize (D-53).
 */
fun keepsThemedIconsRoom(inner: SettingsInnerKind?, isLandscape: Boolean, screenHeightDp: Int): Boolean =
    inner == null && !isLandscape && screenHeightDp >= THEMED_ICONS_ROOM_MIN_SCREEN_DP

/** The shortest screen, in dp, on which the list of Appearance keeps the room of the icons of "Themed icons". */
const val THEMED_ICONS_ROOM_MIN_SCREEN_DP = 720

private const val SMOOTH_STEP_A = 3f
private const val SMOOTH_STEP_B = 2f

/** Smooth step of [t] in 0..1 (3t² - 2t³): slow at both ends. */
private fun ease(t: Float): Float = t * t * (SMOOTH_STEP_A - SMOOTH_STEP_B * t)

private fun lerp(from: Float, to: Float, t: Float): Float = from + (to - from) * ease(t.coerceIn(0f, 1f))

/**
 * Scale of an icon at [progress] of its pulse (0 the original icon, 1 the themed one): it shrinks, then comes back a
 * little over its size and settles (D-05 A).
 */
fun themedPulseScale(progress: Float): Float {
    val m = ThemedIconsPreviewMetrics
    return when {
        progress <= m.SHRINK_AT -> lerp(1f, m.SHRINK_SCALE, progress / m.SHRINK_AT)
        progress <= m.BOUNCE_AT ->
            lerp(m.SHRINK_SCALE, m.BOUNCE_SCALE, (progress - m.SHRINK_AT) / (m.BOUNCE_AT - m.SHRINK_AT))
        else -> lerp(m.BOUNCE_SCALE, 1f, (progress - m.BOUNCE_AT) / (1f - m.BOUNCE_AT))
    }
}

/** How much of the themed icon shows at [progress]: the swap fades while the icon is small. */
fun themedPulseFade(progress: Float): Float {
    val m = ThemedIconsPreviewMetrics
    return ((progress - m.FADE_START) / (m.FADE_END - m.FADE_START)).coerceIn(0f, 1f)
}

/** Time to go [from] one point of the pulse [to] another: a tap in the middle only runs what is left (RF-06). */
fun themedPulseDurationMs(from: Float, to: Float): Int =
    (ThemedIconsPreviewMetrics.PULSE_MS * abs(to - from)).roundToInt()
