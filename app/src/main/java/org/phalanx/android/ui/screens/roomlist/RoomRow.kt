package org.phalanx.android.ui.screens.roomlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SharedTransitionScope.SharedContentState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.Bridge
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.MatrixAvatar
import org.phalanx.android.ui.components.icon
import org.phalanx.android.ui.navigation.faceTravelling
import org.phalanx.android.ui.navigation.rememberFace
import org.phalanx.android.ui.navigation.sharedFace
import org.phalanx.android.ui.theme.faceShape
import org.phalanx.android.ui.theme.tabular

/** One chat. Unread ones stand out in weight and colour; a long press opens its menu. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun RoomRow(
    room: RoomSummary,
    draft: String?,
    shape: Shape,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    networks: List<Bridge> = emptyList(),
    /** Picked up into its menu: drawn as a gap until the menu closes. */
    lifted: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val unread = room.hasUnread
    val interaction = remember { MutableInteractionSource() }
    val container by animateColorAsState(
        // A strip of the list's card; an unread chat sits one tone higher.
        if (unread) colors.surfaceContainerHigh else colors.surfaceContainer,
        MaterialTheme.motionScheme.defaultEffectsSpec()
    )
    val presence by animateFloatAsState(if (lifted) 0f else 1f, MaterialTheme.motionScheme.fastEffectsSpec())
    Surface(
        modifier = modifier.pressSink(interaction).graphicsLayer { alpha = presence },
        shape = shape,
        color = container
    ) {
        Row(
            modifier = Modifier
                .combinedClickable(
                    interactionSource = interaction,
                    indication = ripple(),
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val face = rememberFace(room.id)
            Box {
                RoomAvatar(room, face)
                FootBadges(
                    networks,
                    ring = container,
                    shown = !faceTravelling(face),
                    modifier = Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = room.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (unread) FontWeight.Bold else FontWeight.Medium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    NameMarks(room)
                }
                RowPreview(room, draft, unread)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                room.lastActivityMillis?.let { millis ->
                    val stamp = remember(millis) { formatActivity(context, millis) }
                    val style = MaterialTheme.typography.labelMedium
                    Text(
                        text = stamp,
                        // Tabular for a clock time only: the feature would widen the space of a date.
                        style = if (stamp.any(Char::isWhitespace)) style else style.tabular(),
                        color = if (unread) colors.primary else colors.onSurfaceVariant
                    )
                }
                val motion = MaterialTheme.motionScheme
                AnimatedVisibility(
                    visible = room.unreadCount > 0 || room.isMarkedUnread,
                    enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                    exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
                ) {
                    if (room.unreadCount > 0) {
                        // A mention stands out unless the room is muted outright, where none reaches the user.
                        UnreadBadge(
                            room.unreadCount,
                            mention = room.highlightCount > 0 && !room.isMuted,
                            muted = room.isQuiet
                        )
                    } else {
                        UnreadDot()
                    }
                }
            }
        }
    }
}

/** A small mark after the name when the chat is muted or mentions only; favourites show on the rail. */
@Composable
private fun NameMarks(room: RoomSummary) {
    if (room.isQuiet) {
        Icon(
            room.notifyMode.icon,
            contentDescription = stringResource(
                if (room.isMuted) R.string.roomlist_muted else R.string.roomlist_mentions_only
            ),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

/**
 * The flying face is drawn above everything: the badges at its foot leave before it takes off and
 * come back once it has landed, instead of being covered on the way.
 */
@Composable
private fun FootBadges(networks: List<Bridge>, ring: Color, shown: Boolean, modifier: Modifier) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = shown,
        modifier = modifier,
        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
        exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
    ) {
        NetworkBadges(networks, ring)
    }
}

@Composable
private fun RoomAvatar(room: RoomSummary, face: SharedContentState?) {
    MatrixAvatar(
        name = room.name,
        media = room.avatar,
        size = 52.dp,
        modifier = Modifier.sharedFace(face),
        shape = faceShape(room.isDirect),
        textStyle = MaterialTheme.typography.titleMedium
    )
}
