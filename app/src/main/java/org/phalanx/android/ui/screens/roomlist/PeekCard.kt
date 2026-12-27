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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.MatrixAvatar
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.components.stagger
import org.phalanx.android.ui.screens.room.summaryOf
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.Elevation
import org.phalanx.android.ui.theme.card
import org.phalanx.android.ui.theme.control
import org.phalanx.android.ui.theme.faceShape
import org.phalanx.android.ui.theme.senderColor

/**
 * A look into a chat without opening it: its face and name, then its last few messages, each in
 * a bubble of its own.
 */
@Composable
internal fun PeekCard(room: RoomSummary, lines: List<PeekLine>) {
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.card,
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
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        stringResource(R.string.peek_caption),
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
        color = colors.control,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            val sender = line.sender
            if (sender == null || showSender) {
                Text(
                    sender ?: stringResource(R.string.peek_you),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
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

private const val PEEK_FIRST = 160L
private const val PEEK_STEP = 70L
