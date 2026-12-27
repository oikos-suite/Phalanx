package org.phalanx.android.ui.components

import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.runtime.Composable
import org.phalanx.android.ui.theme.raised

/**
 * Filter chips as tones, never outlines: a chip at rest is a step up from the ground like the tab
 * track above it, and a picked one takes the secondary container. Pass `border = null` with these.
 */
@Composable
internal fun tonalFilterChipColors(): SelectableChipColors {
    val colors = MaterialTheme.colorScheme
    return FilterChipDefaults.filterChipColors(
        containerColor = colors.raised,
        labelColor = colors.onSurfaceVariant,
        iconColor = colors.onSurfaceVariant,
        selectedContainerColor = colors.secondaryContainer,
        selectedLabelColor = colors.onSecondaryContainer,
        selectedLeadingIconColor = colors.onSecondaryContainer
    )
}
