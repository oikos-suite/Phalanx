package org.phalanx.android.ui.screens.roomlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.edgeFade
import org.phalanx.android.ui.components.tonalFilterChipColors
import org.phalanx.android.ui.components.withHaptic
import org.phalanx.android.ui.theme.ChipShape
import org.phalanx.android.ui.theme.Symbols

/**
 * One chip per [RoomFilter] but All, which is what no chip picked means: tapping the picked chip
 * again goes back to it. The archives open from the side panel; in them, their chip stands alone
 * with how many chats they hold, as the way back out.
 */
@Composable
internal fun RoomFilterRow(
    selected: RoomFilter,
    archivedCount: Int,
    onSelect: (RoomFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val filters = if (selected == RoomFilter.Archived) {
        listOf(RoomFilter.Archived)
    } else {
        listOf(RoomFilter.Unread, RoomFilter.People, RoomFilter.Groups)
    }
    LazyRow(
        state = listState,
        modifier = modifier.edgeFade(listState),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(filters, key = { it.name }) { filter ->
            val isSelected = filter == selected
            FilterChip(
                selected = isSelected,
                onClick = withHaptic(HapticFeedbackType.SegmentTick) {
                    onSelect(if (isSelected) RoomFilter.All else filter)
                },
                shape = ChipShape,
                colors = tonalFilterChipColors(),
                border = null,
                label = {
                    Text(
                        if (filter == RoomFilter.Archived) {
                            stringResource(R.string.roomlist_filter_archived_count, archivedCount)
                        } else {
                            stringResource(filter.label)
                        }
                    )
                },
                leadingIcon = if (isSelected) {
                    {
                        Icon(
                            Symbols.Check,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else {
                    null
                }
            )
        }
    }
}
