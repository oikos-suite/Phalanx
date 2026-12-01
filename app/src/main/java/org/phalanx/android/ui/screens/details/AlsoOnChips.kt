package org.phalanx.android.ui.screens.details

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.screens.people.sourceOf
import org.phalanx.android.ui.screens.roomlist.SourceIcon
import org.phalanx.android.ui.screens.roomlist.label
import org.phalanx.android.ui.theme.ChipShape
import org.phalanx.android.ui.theme.Symbols

/**
 * The same person's or group's chats on other networks, each a chip that opens it. [onLink], when
 * given, ends the row with an outlined chip to link one more, outlined as it is not a chat yet.
 */
@Composable
internal fun AlsoOnChips(
    chats: List<RoomSummary>,
    onOpen: (roomId: String) -> Unit,
    onLink: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        chats.forEach { chat ->
            val source = sourceOf(chat)
            NetworkChip(stringResource(source.label), onClick = { onOpen(chat.id) }) {
                SourceIcon(source, size = 16.dp)
            }
        }
        onLink?.let { link ->
            NetworkChip(
                stringResource(R.string.details_link_chat),
                onClick = link,
                container = Color.Transparent,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) { Icon(Symbols.Link, contentDescription = null, modifier = Modifier.size(16.dp)) }
        }
    }
}

@Composable
private fun NetworkChip(
    label: String,
    onClick: () -> Unit,
    container: Color = MaterialTheme.colorScheme.surfaceContainer,
    border: BorderStroke? = null,
    leading: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = ChipShape,
        color = container,
        border = border,
        modifier = Modifier.heightIn(min = 36.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            leading()
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}
