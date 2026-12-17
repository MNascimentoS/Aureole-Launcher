package dev.mnascimentos.aureole.feature.settings.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import dev.mnascimentos.aureole.core.designsystem.model.AureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_FADE_OUT_MS
import dev.mnascimentos.aureole.core.designsystem.model.SHEET_PAGE_SLIDE_MS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.settings.model.AppearanceDraft
import dev.mnascimentos.aureole.feature.settings.model.AppearanceDraftSaver
import dev.mnascimentos.aureole.feature.settings.model.AppearancePreviewKind
import dev.mnascimentos.aureole.feature.settings.model.AreaSheetEvents
import dev.mnascimentos.aureole.feature.settings.model.AreaSheetSpec
import dev.mnascimentos.aureole.feature.settings.model.BackgroundDraft
import dev.mnascimentos.aureole.feature.settings.model.BackgroundDraftSaver
import dev.mnascimentos.aureole.feature.settings.model.LockScreenDialog
import dev.mnascimentos.aureole.feature.settings.model.SettingsArea
import dev.mnascimentos.aureole.feature.settings.model.SettingsChildKind
import dev.mnascimentos.aureole.feature.settings.model.SettingsInnerKind
import dev.mnascimentos.aureole.feature.settings.model.SettingsScreenActions
import dev.mnascimentos.aureole.feature.settings.model.SettingsSheetEvent
import dev.mnascimentos.aureole.feature.settings.model.SettingsSheetHostParams
import dev.mnascimentos.aureole.feature.settings.model.SettingsUiState
import dev.mnascimentos.aureole.feature.settings.model.ThemedIconsPreviewMetrics
import dev.mnascimentos.aureole.feature.settings.model.ThemedIconsPreviewState
import dev.mnascimentos.aureole.feature.settings.model.appearancePreviewKind
import dev.mnascimentos.aureole.feature.settings.model.backgroundColorOnLeaving
import dev.mnascimentos.aureole.feature.settings.model.keepsThemedIconsRoom
import dev.mnascimentos.aureole.feature.settings.model.leavingSavesBackground
import dev.mnascimentos.aureole.feature.settings.model.saveOnLeaving
import dev.mnascimentos.aureole.feature.settings.model.shownBackgroundDraft
import dev.mnascimentos.aureole.feature.settings.model.stayOver
import dev.mnascimentos.aureole.feature.settings.model.tapped
import dev.mnascimentos.aureole.feature.settings.model.toBackgroundParams
import kotlinx.coroutines.delay

/**
 * The Appearance sheet. Its list has nothing above it (D-49). The palette, font and background tapped in its pickers
 * stay a draft, drawn live in the sheet and in the preview above the picker (the background picker shows its color or
 * photo there): going back from a picker saves that choice and keeps the sheet; closing the sheet saves what is left,
 * with the usual Undo. The photo editor opens full screen from the background picker and gives it back when it closes.
 */
@Composable
internal fun AppearanceAreaSheet(
    spec: AreaSheetSpec,
    host: SettingsSheetHostParams,
    state: AureoleEditOverlayState,
    dispatch: (SettingsSheetEvent) -> Unit,
    list: @Composable () -> Unit
) {
    val uiState = host.uiState
    var draft by rememberSaveable(spec.area, stateSaver = AppearanceDraftSaver) { mutableStateOf(AppearanceDraft()) }
    var background by rememberSaveable(spec.area, stateSaver = BackgroundDraftSaver) {
        mutableStateOf<BackgroundDraft?>(null)
    }
    var lockDialog by remember { mutableStateOf<LockScreenDialog?>(null) }
    val save: (SettingsInnerKind?) -> Unit = { leaving ->
        draft = applyAppearanceSave(leaving, draft, background, host)
        if (leavingSavesBackground(leaving)) background = null
    }
    val backgroundParams = uiState.toBackgroundParams(host.actions) {
        dispatch(SettingsSheetEvent.OpenChild(SettingsChildKind.WALLPAPER_EDITOR))
    }
    val shownBackground = shownBackgroundDraft(background, uiState.isCustomWallpaperSet, uiState.manualSeedColor)
    val events = AreaSheetEvents(
        onClosed = {
            save(null)
            dispatch(SettingsSheetEvent.CloseArea(spec.area))
        },
        onBackFromInner = {
            save(spec.inner)
            dispatch(SettingsSheetEvent.Back)
        }
    )
    // The sheet goes back to rest as a picker opens, so its preview has room above, and as the list comes back (D-59).
    LaunchedEffect(spec.inner) { state.collapse() }
    val preview = rememberAppearanceAreaPreview(spec.inner, host) { inner ->
        val shown = shownBackground.takeIf { inner == SettingsInnerKind.BACKGROUND }
        BackgroundMiniHome(draft = shown, params = backgroundParams, themedIcons = uiState.isThemedAppIconsEnabled)
    }
    AppearanceDraftTheme(draft = draft) {
        Box {
            AreaSheet(
                spec = spec.copy(draft = draft),
                state = state,
                events = events,
                preview = preview
            ) { inner ->
                AreaSheetContentSwitch(inner = inner, list = list) { kind ->
                    AppearancePicker(kind = kind, uiState = uiState, draft = draft, onDraftChange = { draft = it }) {
                        BackgroundPickerContent(
                            params = backgroundParams,
                            draft = shownBackground,
                            onDraftChange = { background = it },
                            onLockDialog = { lockDialog = it }
                        )
                    }
                }
            }
            LockScreenDialogs(
                dialog = lockDialog,
                option = backgroundParams.lockScreen,
                onDismiss = { lockDialog = null }
            )
        }
    }
}

/**
 * What goes above the Appearance sheet: [pickerPreview] while a picker ([inner]) is open; on the list, the icons of
 * "Themed icons" for a moment after its switch changes (general-changes-home RF-05); else nothing (D-49).
 */
@Composable
private fun rememberAppearanceAreaPreview(
    inner: SettingsInnerKind?,
    host: SettingsSheetHostParams,
    pickerPreview: @Composable (SettingsInnerKind?) -> Unit
): (@Composable BoxScope.() -> Unit)? {
    // Fading out, the preview of a picker still shows what the picker that left did.
    val lastInner = remember { arrayOf(inner) }
    if (inner != null) lastInner[0] = inner
    val isThemed = host.uiState.isThemedAppIconsEnabled
    val themedIcons = rememberThemedIconsPreview(isThemed, host.initialThemedIconsPreview)
    val previewApps = rememberThemedIconsPreviewApps(host.uiState.allApps)
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val shown = rememberAppearancePreview(kind = appearancePreviewKind(inner, themedIcons, isLandscape)) { kind ->
        when (kind) {
            AppearancePreviewKind.THEMED_ICONS -> ThemedIconsMorphPreview(
                apps = previewApps,
                isThemed = isThemed,
                // Shown from the first frame, there was no tap to animate from.
                startsSettled = themedIcons.taps == 0
            )
            AppearancePreviewKind.PICKER -> pickerPreview(lastInner[0])
        }
    }
    val windowHeightPx = LocalWindowInfo.current.containerSize.height
    val screenHeightDp = with(LocalDensity.current) { windowHeightPx.toDp() }.value.toInt()
    return shown ?: ThemedIconsRoom.takeIf { keepsThemedIconsRoom(inner, isLandscape, screenHeightDp) }
}

/** The room of the icons of "Themed icons" with nothing in it: the sheet stays where it is as they come and go. */
private val ThemedIconsRoom: @Composable BoxScope.() -> Unit = {
    Spacer(modifier = Modifier.height(ThemedIconsPreviewMetrics.IconSize))
}

/**
 * Whether the preview of "Themed icons" is up: it shows each time the switch ([isThemed]) changes and leaves on its
 * own a moment later; a new change starts that moment over (general-changes-home RF-05, D-04 A). [initiallyShown]
 * has it up, and staying, from the first frame.
 */
@Composable
private fun rememberThemedIconsPreview(isThemed: Boolean, initiallyShown: Boolean): ThemedIconsPreviewState {
    var preview by remember { mutableStateOf(ThemedIconsPreviewState(isShown = initiallyShown)) }
    val seen = remember { booleanArrayOf(isThemed) }
    LaunchedEffect(isThemed) {
        if (seen[0] != isThemed) {
            seen[0] = isThemed
            preview = preview.tapped()
        }
    }
    LaunchedEffect(preview.taps) {
        val tap = preview.taps
        if (tap > 0) {
            delay(ThemedIconsPreviewMetrics.STAY_MS)
            preview = preview.stayOver(tap)
        }
    }
    return preview
}

/**
 * The preview [kind] above the sheet, fading in and out. Null for no [kind]: the list has nothing above it (D-49).
 */
@Composable
private fun rememberAppearancePreview(
    kind: AppearancePreviewKind?,
    content: @Composable (AppearancePreviewKind) -> Unit
): (@Composable BoxScope.() -> Unit)? {
    val visible = remember { MutableTransitionState(kind != null) }.apply { targetState = kind != null }
    // Fading out, it still shows the preview that left.
    val last = remember { arrayOf(kind) }
    if (kind != null) last[0] = kind
    if (visible.isIdle && !visible.currentState) return null
    return {
        AnimatedVisibility(
            visibleState = visible,
            modifier = Modifier.align(Alignment.Center),
            enter = fadeIn(tween(SHEET_PAGE_SLIDE_MS)),
            exit = fadeOut(tween(SHEET_PAGE_FADE_OUT_MS))
        ) {
            last[0]?.let { content(it) }
        }
    }
}

/**
 * Saves what leaving [leaving] keeps: the palette and font of [draft] and the background of [background], through
 * the settings actions of [host]. Returns what is left of the draft.
 */
private fun applyAppearanceSave(
    leaving: SettingsInnerKind?,
    draft: AppearanceDraft,
    background: BackgroundDraft?,
    host: SettingsSheetHostParams
): AppearanceDraft {
    val uiState = host.uiState
    val saved = draft.saveOnLeaving(leaving, uiState.selectedThemeName, uiState.selectedFontName)
    saved.paletteName?.let(host.actions.onSelectTheme)
    saved.fontName?.let(host.actions.onSelectFont)
    backgroundColorOnLeaving(leaving, background, uiState.isCustomWallpaperSet, uiState.manualSeedColor)
        ?.let(host.actions.onSelectBackgroundColor)
    return saved.rest
}

@AureolePreview
@Composable
private fun AppearanceAreaSheetBackgroundPreview() {
    AureoleLauncherTheme {
        AppearanceAreaSheet(
            spec = AreaSheetSpec(
                area = SettingsArea.APPEARANCE,
                inner = SettingsInnerKind.BACKGROUND,
                isVisible = true
            ),
            host = SettingsSheetHostParams(
                uiState = SettingsUiState(),
                actions = SettingsScreenActions(),
                onNavigateToLicenses = {}
            ),
            state = remember { AureoleEditOverlayState() },
            dispatch = {},
            list = {}
        )
    }
}
