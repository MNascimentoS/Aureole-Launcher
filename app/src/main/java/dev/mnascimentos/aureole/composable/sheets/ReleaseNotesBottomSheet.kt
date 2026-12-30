package dev.mnascimentos.aureole.composable.sheets

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.actions.AureolePrimaryActionButton
import dev.mnascimentos.aureole.composable.menu.AureoleMenuSheet
import dev.mnascimentos.aureole.composable.menu.model.MenuSheetParams
import dev.mnascimentos.aureole.composable.sheets.model.VersionChips
import dev.mnascimentos.aureole.composable.sheets.model.currentReleaseVersionName
import dev.mnascimentos.aureole.composable.sheets.model.initialReleaseVersionName
import dev.mnascimentos.aureole.composable.sheets.model.resolveReleaseVersion
import dev.mnascimentos.aureole.core.data.model.ReleaseNoteVersion
import dev.mnascimentos.aureole.core.data.repository.ReleaseNotesRepository
import dev.mnascimentos.aureole.core.designsystem.components.AureoleText
import dev.mnascimentos.aureole.core.designsystem.components.AureoleTextFormatParams
import dev.mnascimentos.aureole.core.designsystem.model.OverlayHostSpec
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview

private const val CHIP_ALPHA = 0.5f
private val LANDSCAPE_BUTTON_MIN_WIDTH = 140.dp

/**
 * "What's new": the notes of one version as cards, with the version chips and the "Understood" button in the
 * bottom bar, within reach of the thumb. Opens on the current version, the newest note not above
 * [installedVersionName] (marked "Current"), else on the newest; tapping a chip swaps the cards and scrolls
 * them back to the top. In landscape the sheet rests tall (90% of the safe height) whoever opens it, home or settings,
 * so the cards are not squeezed into a short sheet.
 */
@Composable
fun ReleaseNotesBottomSheet(
    installedVersionName: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    host: OverlayHostSpec = OverlayHostSpec(),
    allVersions: List<ReleaseNoteVersion> = remember { ReleaseNotesRepository.getReleaseNotes() }
) {
    var selectedName by remember { mutableStateOf(initialReleaseVersionName(allVersions, installedVersionName)) }
    val selected = resolveReleaseVersion(allVersions, selectedName, installedVersionName) ?: return
    val currentName = remember(allVersions, installedVersionName) {
        currentReleaseVersionName(allVersions, installedVersionName)
    }

    AureoleMenuSheet(
        title = stringResource(R.string.settings_advanced_release_notes_whats_new),
        onDismiss = onDismissRequest,
        modifier = modifier,
        params = MenuSheetParams(
            host = host.copy(isTallInLandscape = true),
            contentKey = selected.versionName,
            bottomBar = {
                ReleaseNotesBottomBar(
                    versions = allVersions,
                    chips = VersionChips(selected = selected.versionName, current = currentName),
                    onSelect = { selectedName = it.versionName },
                    onUnderstood = onDismissRequest
                )
            }
        )
    ) {
        ReleaseNotesBody(version = selected)
    }
}

@Composable
private fun ReleaseNotesBottomBar(
    versions: List<ReleaseNoteVersion>,
    chips: VersionChips,
    onSelect: (ReleaseNoteVersion) -> Unit,
    onUnderstood: () -> Unit,
    modifier: Modifier = Modifier
) {
    val understood: @Composable (Modifier) -> Unit = {
        AureolePrimaryActionButton(
            label = stringResource(R.string.core_common_understood),
            onClick = onUnderstood,
            modifier = it
        )
    }
    if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        // Landscape has little height: the chips and the button share one line, so the notes get the room.
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val hasChips = versions.size > 1
            if (hasChips) {
                VersionChipsRow(
                    versions = versions,
                    chips = chips,
                    onSelect = onSelect,
                    modifier = Modifier.weight(1f)
                )
            }
            understood(if (hasChips) Modifier.widthIn(min = LANDSCAPE_BUTTON_MIN_WIDTH) else Modifier.weight(1f))
        }
        return
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AureoleDS.dimens.small)
    ) {
        if (versions.size > 1) {
            VersionChipsRow(versions = versions, chips = chips, onSelect = onSelect)
        }
        understood(Modifier.fillMaxWidth())
    }
}

@Composable
private fun VersionChipsRow(
    versions: List<ReleaseNoteVersion>,
    chips: VersionChips,
    onSelect: (ReleaseNoteVersion) -> Unit,
    modifier: Modifier = Modifier
) {
    val inset = sheetContentInset()
    LazyRow(
        modifier = modifier.fillMaxWidth().edgeToEdgeRow(inset).padding(vertical = AureoleDS.dimens.xxSmall),
        contentPadding = edgeToEdgeRowPadding(inset),
        horizontalArrangement = Arrangement.spacedBy(AureoleDS.dimens.small)
    ) {
        items(items = versions, key = { it.versionName }, contentType = { "version_chip" }) { version ->
            VersionChip(
                version = version,
                isCurrent = version.versionName == chips.current,
                isSelected = version.versionName == chips.selected,
                onSelect = { onSelect(version) }
            )
        }
    }
}

@Composable
private fun VersionChip(
    version: ReleaseNoteVersion,
    isCurrent: Boolean,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = if (isCurrent) {
        stringResource(R.string.settings_advanced_release_notes_version_current, version.versionName)
    } else {
        stringResource(R.string.settings_advanced_release_notes_version_past, version.versionName)
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(AureoleDS.dimens.radiusMediumLarge))
            .background(
                if (isSelected) {
                    AureoleDS.colors.onSurfaceHigh
                } else {
                    AureoleDS.colors.surfaceVariant.copy(
                        alpha = CHIP_ALPHA
                    )
                }
            )
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onSelect)
            .padding(horizontal = AureoleDS.dimens.medium, vertical = AureoleDS.dimens.xSmall)
    ) {
        AureoleText(
            text = label,
            color = if (isSelected) AureoleDS.colors.surface else AureoleDS.colors.onSurfaceMedium,
            format = AureoleTextFormatParams(
                style = AureoleDS.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        )
    }
}

@AureolePreview
@Composable
private fun ReleaseNotesBottomSheetPreview() {
    AureoleLauncherTheme {
        ReleaseNotesBottomSheet(installedVersionName = "0.9.38.1", onDismissRequest = {})
    }
}
