package org.phalanx.android.ui.screens.roomlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.OutgoingState
import org.phalanx.android.ui.theme.Symbols

/**
 * This account's last message while it has not reached the server, its state first: a small
 * spinner while it goes, a cloud while it waits for the connection, red when it needs the user.
 */
@Composable
internal fun OutgoingLine(state: OutgoingState, preview: String) {
    val colors = MaterialTheme.colorScheme
    val color = if (state == OutgoingState.Failed) colors.error else colors.onSurfaceVariant
    val label = stringResource(
        when (state) {
            OutgoingState.Waiting -> R.string.roomlist_outgoing_waiting
            OutgoingState.Sending -> R.string.roomlist_outgoing_sending
            OutgoingState.Failed -> R.string.roomlist_outgoing_failed
        }
    )
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        when (state) {
            OutgoingState.Sending -> LoadingIndicator(Modifier.size(16.dp), color = color)
            OutgoingState.Waiting ->
                Icon(Symbols.CloudOff, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            OutgoingState.Failed ->
                Icon(Symbols.ErrorOutline, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        }
        Text(
            text = stringResource(R.string.roomlist_outgoing_line, label, preview),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (state == OutgoingState.Failed) FontWeight.SemiBold else null,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
