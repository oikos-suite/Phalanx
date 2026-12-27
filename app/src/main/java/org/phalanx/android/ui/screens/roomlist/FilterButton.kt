package org.phalanx.android.ui.screens.roomlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.withHaptic
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.TileShape
import org.phalanx.android.ui.theme.raised
import org.phalanx.android.ui.theme.tabular

/**
 * What the list is narrowed to, picked from a menu in the title's line. The button fills in while
 * a filter is on, and the title takes the filter's name, so a short list is never a mystery.
 */
@Composable
internal fun FilterButton(selected: RoomFilter, archivedCount: Int, onSelect: (RoomFilter) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val active = selected != RoomFilter.All
    Box {
        IconButton(
            onClick = { open = true },
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = if (active) colors.secondaryContainer else Color.Transparent,
                contentColor = if (active) colors.onSecondaryContainer else colors.onSurface
            )
        ) {
            Icon(Symbols.FilterList, contentDescription = stringResource(R.string.roomlist_filter))
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = TileShape,
            containerColor = colors.raised,
            modifier = Modifier.widthIn(min = 220.dp)
        ) {
            RoomFilter.entries.forEach { filter ->
                FilterItem(filter, filter == selected, archivedCount) {
                    open = false
                    onSelect(filter)
                }
            }
        }
    }
}

@Composable
private fun FilterItem(filter: RoomFilter, isSelected: Boolean, archivedCount: Int, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    DropdownMenuItem(
        text = {
            Text(
                stringResource(filter.label),
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected) colors.primary else colors.onSurface
            )
        },
        leadingIcon = {
            // Its place is kept on every row, so the words line up.
            if (isSelected) {
                Icon(Symbols.Check, contentDescription = null, tint = colors.primary)
            } else {
                Spacer(Modifier.size(24.dp))
            }
        },
        trailingIcon = if (filter == RoomFilter.Archived && archivedCount > 0) {
            {
                Text(
                    archivedCount.toString(),
                    style = MaterialTheme.typography.labelLarge.tabular(),
                    color = colors.onSurfaceVariant
                )
            }
        } else {
            null
        },
        onClick = withHaptic(HapticFeedbackType.SegmentTick, onClick),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = Modifier.semantics { this.selected = isSelected }
    )
}
