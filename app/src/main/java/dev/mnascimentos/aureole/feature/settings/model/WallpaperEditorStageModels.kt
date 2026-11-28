package dev.mnascimentos.aureole.feature.settings.model

/**
 * Whether the editor stage paints the opaque background color. Only a preview or screenshot render without a photo
 * leaves it clear, so the blurred background picker behind shows through (settings-preview D-05); on a device it
 * always paints.
 */
fun stageIsOpaque(isInspection: Boolean, hasPhoto: Boolean): Boolean = !isInspection || hasPhoto
