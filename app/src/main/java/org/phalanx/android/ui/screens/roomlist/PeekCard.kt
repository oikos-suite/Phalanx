package org.phalanx.android.ui.screens.roomlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.MatrixAvatar
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.components.stagger
import org.phalanx.android.ui.screens.people.sourceOf
import org.phalanx.android.ui.screens.room.summaryOf
import org.phalanx.android.ui.theme.Elevation
import org.phalanx.android.ui.theme.faceShape
import org.phalanx.android.ui.theme.senderColor

/**
 * A look into a chat without opening it: its face and name, then its last few messages, each in
 * a bubble of its own. [subtitle] sits under the name; [container] is the card's own tone.
 */
@Composable
internal fun PeekCard(
    room: RoomSummary,
    lines: List<PeekLine>,
    subtitle: String = stringResource(R.string.peek_caption),
    container: Color = MaterialTheme.colorScheme.surfaceContainerLow
) {
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = container,
        shadowElevation = Elevation.Lifted,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 2.dp)
            ) {
                MatrixAvatar(name = room.name, media = room.avatar, size = 44.dp, shape = faceShape(room.isDirect))
                Column(Modifier.weight(1f)) {
                    Text(
                        room.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            lines.forEachIndexed { index, line ->
                PeekBubble(line, showSender = !room.isDirect, Modifier.riseIn(stagger(index, PEEK_FIRST, PEEK_STEP)))
            }
        }
    }
}

/** One message, across the card: the sender's name in their colour, then what they said. */
@Composable
private fun PeekBubble(line: PeekLine, showSender: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            val sender = line.sender
            if (sender == null || showSender) {
                Text(
                    sender ?: stringResource(R.string.peek_you),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (sender == null) colors.primary else senderColor(sender)
                )
            }
            Text(
                summaryOf(line.body),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** "{network} · {n} unread", or "· marked unread" for a chat marked by hand: under a Focus card. */
@Composable
internal fun peekMeta(room: RoomSummary): String {
    val network = stringResource(sourceOf(room).label)
    val unread = room.unreadCount.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    return when {
        unread > 0 -> stringResource(
            R.string.catch_up_card_meta,
            network,
            pluralStringResource(R.plurals.catch_up_unread, unread, unread)
        )
        room.isMarkedUnread -> stringResource(
            R.string.catch_up_card_meta,
            network,
            stringResource(R.string.peek_marked_unread)
        )
        else -> network
    }
}

private const val PEEK_FIRST = 160L
private const val PEEK_STEP = 70L
