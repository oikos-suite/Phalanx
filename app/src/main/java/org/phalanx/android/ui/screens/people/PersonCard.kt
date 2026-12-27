package org.phalanx.android.ui.screens.people

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.Person
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.MatrixAvatar
import org.phalanx.android.ui.components.PressTextButton
import org.phalanx.android.ui.screens.roomlist.RoomSource
import org.phalanx.android.ui.screens.roomlist.SourceIcon
import org.phalanx.android.ui.screens.roomlist.formatActivity
import org.phalanx.android.ui.screens.roomlist.label
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.card
import org.phalanx.android.ui.theme.control

internal fun sourceOf(chat: RoomSummary): RoomSource = chat.bridge?.let(RoomSource::Network) ?: RoomSource.Matrix

/**
 * A person as one card: their face, their name, a tag for each network they are on (each opening
 * that chat, dotted while it has something unread) and where they were last heard.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PersonCard(
    person: Person,
    onOpenRoom: (String) -> Unit,
    onUnlink: (Person) -> Unit,
    modifier: Modifier = Modifier
) {
    val latest = person.chats.maxBy { it.lastActivityMillis ?: 0L }
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.card,
        modifier = modifier.fillMaxWidth()
    ) {
        // The tags are buttons, each with its own touch height: on a row of their own under the name,
        // they don't push it away from the face.
        Column(Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(end = 4.dp)
            ) {
                MatrixAvatar(
                    name = person.name,
                    media = person.chats.firstNotNullOfOrNull { it.avatar },
                    size = 52.dp
                )
                Column(Modifier.weight(1f)) {
                    Text(person.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    latest.lastActivityMillis?.let { millis ->
                        Text(
                            text = stringResource(
                                R.string.people_latest,
                                stringResource(sourceOf(latest).label),
                                formatActivity(LocalContext.current, millis)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp, end = 4.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    person.chats.forEach { chat -> NetworkTag(chat) { onOpenRoom(chat.id) } }
                }
                // In words: a cross here reads as closing or deleting the person.
                PressTextButton(onClick = { onUnlink(person) }) { Text(stringResource(R.string.people_unlink)) }
            }
        }
    }
}

/** A small pill naming the network, its logo first; with [onClick] it opens that chat. */
@Composable
internal fun NetworkTag(chat: RoomSummary, onClick: (() -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    val source = sourceOf(chat)
    val content: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            BadgedBox(badge = { if (chat.unreadCount > 0) Badge() }) { SourceIcon(source, size = 14.dp) }
            Text(
                stringResource(source.label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
    if (onClick != null) {
        Surface(onClick = onClick, shape = CircleShape, color = colors.control) { content() }
    } else {
        Surface(shape = CircleShape, color = colors.control) { content() }
    }
}
