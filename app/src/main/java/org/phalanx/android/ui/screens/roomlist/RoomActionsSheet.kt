package org.phalanx.android.ui.screens.roomlist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RectangleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.NotifyMode
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.ConnectedToggleGroup
import org.phalanx.android.ui.components.InlineConfirm
import org.phalanx.android.ui.components.PlainMenuItem
import org.phalanx.android.ui.components.choiceLabel
import org.phalanx.android.ui.theme.Symbols

/**
 * What a long press on a chat offers, under its peek: its notifications as three choices on one
 * track, then a plain list. Read, favourite and notifications change in place and the menu stays,
 * so several can be set in one go; archiving files the chat away and closes it.
 */
@Composable
internal fun RoomActions(
    room: RoomSummary,
    onToggleRead: () -> Unit,
    onToggleFavourite: () -> Unit,
    onNotifyMode: (NotifyMode) -> Unit,
    onArchive: () -> Unit,
    onDetails: () -> Unit,
    onLeave: () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Text(
            stringResource(R.string.notify_section),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
        )
        ConnectedToggleGroup(
            options = NotifyMode.entries,
            selected = room.notifyMode,
            label = { stringResource(it.choiceLabel) },
            onSelect = onNotifyMode,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 10.dp)
        )
        PlainMenuItem(
            if (room.isFavourite) Symbols.Star else Symbols.StarOutline,
            stringResource(if (room.isFavourite) R.string.menu_unfavorite else R.string.menu_favorite),
            onToggleFavourite
        )
        if (room.hasUnread) {
            PlainMenuItem(Symbols.MarkChatRead, stringResource(R.string.menu_mark_read), onToggleRead)
        } else {
            PlainMenuItem(Symbols.MarkChatUnread, stringResource(R.string.menu_mark_unread), onToggleRead)
        }
        if (room.isLowPriority) {
            PlainMenuItem(Symbols.Unarchive, stringResource(R.string.menu_unarchive), onArchive)
        } else {
            PlainMenuItem(Symbols.Archive, stringResource(R.string.menu_archive), onArchive)
        }
        PlainMenuItem(Symbols.Info, stringResource(R.string.room_action_details), onDetails)
        InlineConfirm(
            icon = Symbols.Logout,
            label = stringResource(R.string.room_action_leave),
            question = stringResource(R.string.leave_title, room.name),
            body = stringResource(R.string.leave_body),
            confirmLabel = stringResource(R.string.room_action_leave),
            onConfirm = onLeave,
            shape = RectangleShape,
            plain = true
        )
    }
}
