package dev.mnascimentos.aureole.core.designsystem.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalInspectionMode

/**
 * False in previews and with the animations off, in the app or in the system ([AppMotion]). Compose animations already
 * follow that scale, but they still jump to the end: what must not move at all (a press pose, a spinning
 * ring) checks this and stays still.
 */
@Composable
@ReadOnlyComposable
fun areAnimationsEnabled(): Boolean = !LocalInspectionMode.current && AppMotion.areAnimationsEnabled
