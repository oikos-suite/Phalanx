package org.phalanx.android.ui.screens.room

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.BridgeDelivery
import org.phalanx.android.data.model.SendState
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.ui.theme.Symbols

/**
 * The mark of one of this account's messages: pending, waiting for the network, failed, sent,
 * delivered by a bridge, or read. [onTap] retries a failure, or explains one that retrying can't fix.
 */
@Composable
internal fun SendStatus(message: TimelineEntry.Message, onTap: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    when (message.sendState) {
        SendState.Sending -> Icon(
            Symbols.Schedule,
            contentDescription = stringResource(R.string.timeline_sending),
            tint = colors.onSurfaceVariant,
            modifier = modifier.size(14.dp)
        )
        SendState.Waiting -> Icon(
            Symbols.CloudOff,
            contentDescription = stringResource(R.string.timeline_waiting),
            tint = colors.onSurfaceVariant,
            modifier = modifier.size(14.dp)
        )
        SendState.Failed -> FailedMark(R.string.timeline_failed, onTap, modifier)
        SendState.Sent -> SentMark(message, onTap, modifier)
    }
}

/**
 * Whether the mark must show beside the bubble at all times: while it is on its way, and when it
 * failed. Sent, delivered and read show only with the time, when the conversation is dragged left.
 */
internal fun TimelineEntry.Message.statusNeedsAttention(): Boolean =
    sendState != SendState.Sent || bridgeDelivery is BridgeDelivery.Failed

/**
 * A sent message always has a mark: read by someone once a receipt reaches it, delivered once a
 * bridge confirms it, and a single check otherwise.
 */
@Composable
private fun SentMark(message: TimelineEntry.Message, onTap: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val bridge = message.bridgeDelivery
    when {
        bridge is BridgeDelivery.Failed -> FailedMark(R.string.timeline_not_bridged, onTap, modifier)
        message.isRead -> Icon(
            Symbols.DoneAll,
            contentDescription = stringResource(R.string.timeline_read),
            tint = colors.primary,
            modifier = modifier.size(14.dp)
        )
        bridge == BridgeDelivery.Delivered -> Icon(
            Symbols.DoneAll,
            contentDescription = stringResource(R.string.timeline_bridged),
            tint = colors.onSurfaceVariant,
            modifier = modifier.size(14.dp)
        )
        else -> Icon(
            Symbols.Check,
            contentDescription = stringResource(R.string.timeline_sent),
            tint = colors.onSurfaceVariant,
            modifier = modifier.size(14.dp)
        )
    }
}

@Composable
private fun FailedMark(@StringRes description: Int, onTap: () -> Unit, modifier: Modifier) {
    Icon(
        Symbols.ErrorOutline,
        contentDescription = stringResource(description),
        tint = MaterialTheme.colorScheme.error,
        modifier = modifier.size(16.dp).clickable(role = Role.Button, onClick = onTap)
    )
}

/**
 * Under the conversation's newest message when it is the user's own, where it stands in a word:
 * read, delivered by the bridge, or sent. The question "have they seen it?" is answered at a
 * glance, without dragging the conversation for its marks; it changes in place and leaves as
 * soon as anyone answers.
 */
@Composable
internal fun ReceiptLine(message: TimelineEntry.Message, newest: Boolean, modifier: Modifier = Modifier) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = newest && message.isOwn && !message.statusNeedsAttention(),
        enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
        exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
        modifier = modifier
    ) {
        val label = when {
            message.isRead -> R.string.timeline_read
            message.bridgeDelivery == BridgeDelivery.Delivered -> R.string.timeline_receipt_delivered
            else -> R.string.timeline_sent
        }
        AnimatedContent(
            targetState = label,
            transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) }
        ) { shown ->
            Text(
                text = stringResource(shown),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, end = 16.dp)
            )
        }
    }
}
