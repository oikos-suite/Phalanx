package org.phalanx.android.ui.screens.roomlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.GlassSurface
import org.phalanx.android.ui.components.LocalPageGlass
import org.phalanx.android.ui.components.glassControlColor
import org.phalanx.android.ui.components.withHaptic
import org.phalanx.android.ui.components.withToggleHaptic
import org.phalanx.android.ui.theme.Elevation
import org.phalanx.android.ui.theme.Symbols

/**
 * The home screen's floating toolbar, at thumb height: the search as a wide pill, then Focus mode,
 * lit while it is on so the way back out is where it was turned on. Frosted glass over the chats
 * like the bar at the top, solid with its shadow when glass is off.
 */
@Composable
internal fun HomeToolbar(
    focusing: Boolean,
    enabled: Boolean,
    onSearch: () -> Unit,
    onFocus: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val glass = LocalPageGlass.current
    GlassSurface(
        state = glass,
        shape = CircleShape,
        color = colors.surfaceContainerHigh,
        shadowElevation = Elevation.Floating,
        modifier = modifier
    ) {
        HorizontalFloatingToolbar(
            expanded = true,
            // The surface around it draws the ground, glass or solid.
            colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                toolbarContainerColor = Color.Transparent
            ),
            expandedShadowElevation = 0.dp,
            collapsedShadowElevation = 0.dp
        ) {
            Surface(
                onClick = withHaptic(HapticFeedbackType.ContextClick, onSearch),
                shape = CircleShape,
                color = if (glass != null) glassControlColor() else colors.surfaceContainerLowest,
                contentColor = colors.onSurfaceVariant,
                modifier = Modifier.width(SearchWidth).height(SearchHeight)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Icon(Symbols.Search, contentDescription = null)
                    Text(stringResource(R.string.search_open), style = MaterialTheme.typography.bodyLarge)
                }
            }
            IconToggleButton(
                checked = focusing,
                onCheckedChange = withToggleHaptic(onFocus),
                enabled = enabled,
                colors = IconButtonDefaults.iconToggleButtonColors(
                    checkedContainerColor = colors.primaryContainer,
                    checkedContentColor = colors.onPrimaryContainer
                ),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Icon(
                    Symbols.Stacks,
                    contentDescription = stringResource(
                        if (focusing) R.string.focus_mode_off else R.string.focus_mode_on
                    )
                )
            }
        }
    }
}

/** What the foot of the list leaves clear, so the last chat scrolls out from behind the toolbar. */
internal val HomeToolbarClearance = 88.dp

private val SearchWidth = 220.dp
private val SearchHeight = 48.dp
