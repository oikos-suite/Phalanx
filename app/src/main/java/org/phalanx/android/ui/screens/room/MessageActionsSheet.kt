package org.phalanx.android.ui.screens.room

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.phalanx.android.R
import org.phalanx.android.data.model.CustomEmote
import org.phalanx.android.data.model.MessageBody
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.ui.components.InlineConfirm
import org.phalanx.android.ui.components.MenuAction
import org.phalanx.android.ui.components.PlainMenuItem
import org.phalanx.android.ui.theme.Symbols

/**
 * What a long press on a message offers, under the lifted message: the everyday choices as a row
 * of round icons, then only the rest this message calls for, and blocking or deleting apart at the
 * foot in the error colour, asking in place.
 */
@Composable
internal fun MessageActionsContent(
    message: TimelineEntry.Message,
    onReact: (String) -> Unit,
    /** The room's custom emoji, offered as reactions; the quick ones are over the message. */
    emotes: List<CustomEmote>,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    /** Null hides translating: AI is off, the message is not text, or it is in the phone's language. */
    onTranslate: (() -> Unit)?,
    /** Null hides summing the message up: AI is off, or the message is short or not text. */
    onSummarize: (() -> Unit)?,
    onCopyLink: (String) -> Unit,
    onShareLink: (String) -> Unit,
    /** Null when the message can't be edited (any more: a bridged network's edit window passed). */
    onEdit: (() -> Unit)?,
    /** Null when the message's versions are not offered: not edited, or the setting is off. */
    onShowVersions: (() -> Unit)?,
    onForward: () -> Unit,
    /** Null when the message can't be reminded of yet: it is still being sent. */
    onRemind: (() -> Unit)?,
    pinned: Boolean,
    onTogglePin: () -> Unit,
    bookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onDelete: () -> Unit,
    onBlock: () -> Unit
) {
    val live = message.body != MessageBody.Redacted
    val sent = live && message.eventId != null
    if (sent && emotes.isNotEmpty()) EmoteReactions(message, emotes, onReact)
    // The everyday four go in one row of round icons; whatever a message can't do is left out.
    val quick = buildList {
        if (message.canReply) add(QuickAction(Symbols.Reply, R.string.action_reply, R.string.action_reply, onReply))
        if (message.body is MessageBody.Text) {
            add(QuickAction(Symbols.ContentCopy, R.string.action_copy_short, R.string.action_copy, onCopy))
        }
        if (sent && message.body.isForwardable()) {
            add(QuickAction(Symbols.Forward, R.string.action_forward, R.string.action_forward, onForward))
        }
        if (sent) {
            add(
                QuickAction(
                    if (bookmarked) Symbols.BookmarkFilled else Symbols.Bookmark,
                    R.string.action_bookmark_short,
                    if (bookmarked) R.string.action_unbookmark else R.string.action_bookmark,
                    onToggleBookmark
                )
            )
        }
    }
    // Under them, only what this message calls for: the reading aids lead when they apply.
    val actions = buildList {
        if (onEdit != null && message.body is MessageBody.Text) {
            add(MenuAction(Symbols.Edit, R.string.action_edit, onEdit))
        }
        onTranslate?.let { add(MenuAction(Symbols.Translate, R.string.action_translate, it)) }
        onSummarize?.let { add(MenuAction(Symbols.Summarize, R.string.action_summarize_message, it)) }
        onShowVersions?.let { add(MenuAction(Symbols.History, R.string.action_edit_history, it)) }
        if (sent) {
            add(MenuAction(Symbols.PushPin, if (pinned) R.string.action_unpin else R.string.action_pin, onTogglePin))
        }
        if (live) onRemind?.let { add(MenuAction(Symbols.AlarmOn, R.string.action_remind, it)) }
    }
    val style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp)
    Column(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
        if (quick.isNotEmpty()) MessageQuickBar(quick, Modifier.padding(bottom = 4.dp))
        actions.forEach {
            PlainMenuItem(
                it.icon,
                stringResource(it.label),
                it.onClick,
                height = 46.dp,
                inset = 18.dp,
                iconSize = 20.dp,
                style = style
            )
        }
        LinkActions(remember(message.body) { linksOf(message.body) }, onCopyLink, onShareLink)
        if (!message.isOwn || live) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
        when {
            !message.isOwn -> InlineConfirm(
                icon = Symbols.Block,
                label = stringResource(R.string.action_block),
                question = stringResource(R.string.block_title, message.senderName),
                body = stringResource(R.string.block_body),
                confirmLabel = stringResource(R.string.action_block),
                onConfirm = onBlock,
                shape = RectangleShape,
                plain = true
            )
            live -> InlineConfirm(
                icon = Symbols.Delete,
                label = stringResource(R.string.action_delete),
                question = stringResource(R.string.delete_title),
                body = stringResource(R.string.delete_body),
                confirmLabel = stringResource(R.string.action_delete),
                onConfirm = onDelete,
                shape = RectangleShape,
                plain = true
            )
        }
    }
}

/** Messages proper; a poll, a gallery or a message that can't be read has nothing to send on. */
private fun MessageBody.isForwardable(): Boolean = when (this) {
    is MessageBody.Text, is MessageBody.Image, is MessageBody.Video, is MessageBody.Audio,
    is MessageBody.File, is MessageBody.Location -> true
    is MessageBody.Poll, is MessageBody.Unsupported, MessageBody.Redacted, MessageBody.Undecryptable -> false
}
