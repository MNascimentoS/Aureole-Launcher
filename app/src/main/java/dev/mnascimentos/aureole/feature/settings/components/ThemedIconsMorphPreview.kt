package dev.mnascimentos.aureole.feature.settings.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.mnascimentos.aureole.composable.appitem.AureoleAppIcon
import dev.mnascimentos.aureole.composable.appitem.model.AureoleAppIconParams
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AppMotion
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.systemShortcutPackages
import dev.mnascimentos.aureole.feature.settings.model.PreviewAppRef
import dev.mnascimentos.aureole.feature.settings.model.THEMED_ICONS_PREVIEW_TARGETS
import dev.mnascimentos.aureole.feature.settings.model.ThemedIconsPreviewMetrics
import dev.mnascimentos.aureole.feature.settings.model.themedIconsPreviewPackages
import dev.mnascimentos.aureole.feature.settings.model.themedPulseDurationMs
import dev.mnascimentos.aureole.feature.settings.model.themedPulseFade
import dev.mnascimentos.aureole.feature.settings.model.themedPulseScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal const val THEMED_ICONS_PREVIEW_TAG = "themed_icons_preview"

/**
 * The preview of "Themed icons" (general-changes-home RF-05): a row of the user's own [apps] turning themed one
 * after the other when [isThemed] is on, and back when it is off. A change in the middle goes on from where each
 * icon is (RF-06). With [startsSettled] the icons are already at [isThemed], for a still render; with the animations
 * off they swap with no motion.
 */
@Composable
internal fun ThemedIconsMorphPreview(
    apps: List<AppInfo>,
    isThemed: Boolean,
    modifier: Modifier = Modifier,
    startsSettled: Boolean = false
) {
    val target = if (isThemed) 1f else 0f
    val pulses = remember(apps.size) {
        List(apps.size) { Animatable(if (startsSettled) target else 1f - target) }
    }
    val isAnimated = AppMotion.areAnimationsEnabled
    LaunchedEffect(pulses, target, isAnimated) {
        pulses.forEachIndexed { index, pulse ->
            launch {
                if (!isAnimated) {
                    pulse.snapTo(target)
                    return@launch
                }
                delay(index * ThemedIconsPreviewMetrics.STAGGER_MS)
                pulse.animateTo(target, tween(themedPulseDurationMs(pulse.value, target), easing = LinearEasing))
            }
        }
    }
    Row(
        // A sample of what the switch does, read from the switch itself.
        modifier = modifier.testTag(THEMED_ICONS_PREVIEW_TAG).clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(ThemedIconsPreviewMetrics.IconGap)
    ) {
        apps.forEachIndexed { index, app -> MorphingIcon(app = app, progress = { pulses[index].value }) }
    }
}

/** One app at [progress] of its pulse: the original icon under the themed one, as the home draws each. */
@Composable
private fun MorphingIcon(app: AppInfo, progress: () -> Float) {
    val size = ThemedIconsPreviewMetrics.IconSize
    Box(
        modifier = Modifier.size(size).graphicsLayer {
            val scale = themedPulseScale(progress())
            scaleX = scale
            scaleY = scale
        }
    ) {
        AureoleAppIcon(
            app = app,
            size = size,
            modifier = Modifier.graphicsLayer { alpha = 1f - themedPulseFade(progress()) }
        )
        AureoleAppIcon(
            app = app,
            size = size,
            modifier = Modifier.graphicsLayer { alpha = themedPulseFade(progress()) },
            params = AureoleAppIconParams(isThemed = true)
        )
    }
}

/**
 * The apps of the preview out of the installed [apps] (D-06 D): the default Phone, Contacts, Calendar and Camera of
 * this device, found off the main thread while the sheet is open; empty until then. A still render has no time to
 * wait, so it looks them up at once.
 */
@Composable
internal fun rememberThemedIconsPreviewApps(apps: List<AppInfo>): List<AppInfo> {
    val packageManager = LocalContext.current.packageManager
    val resolve = {
        apps.themedIconsPreviewApps(THEMED_ICONS_PREVIEW_TARGETS.map(packageManager::systemShortcutPackages))
    }
    if (LocalInspectionMode.current) return remember(apps) { resolve() }
    val found by produceState(initialValue = emptyList(), apps) {
        value = withContext(Dispatchers.Default) { resolve() }
    }
    return found
}

/** The installed apps the preview shows, for the packages [resolved] answers each shortcut with. */
internal fun List<AppInfo>.themedIconsPreviewApps(resolved: List<List<String>>): List<AppInfo> {
    val byPackage = associateBy { it.packageName }
    return themedIconsPreviewPackages(resolved, map { PreviewAppRef(it.packageName, it.label) })
        .mapNotNull(byPackage::get)
}

@AureolePreview
@Composable
private fun ThemedIconsMorphPreviewPreview() {
    AureoleLauncherTheme {
        ThemedIconsMorphPreview(apps = emptyList(), isThemed = true, startsSettled = true)
    }
}
