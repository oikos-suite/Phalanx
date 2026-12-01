package org.phalanx.android.ui.screens.roomlist

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.MatrixAvatar

/** At most this many favourites ride the rail; the Favourites chip lists them all. */
internal const val MAX_RAIL_ROOMS = 12

/** The favourites, in the list's own order (latest activity first), up to the rail's limit. */
internal fun railRooms(rooms: List<RoomSummary>): List<RoomSummary> =
    rooms.asSequence().filter { it.isFavourite }.take(MAX_RAIL_ROOMS).toList()

/**
 * The favourite chats as a row of faces above the list, one tap from the top of the screen. A
 * ring in the primary colour says a favourite has something unread; a long press opens the same
 * menu as its row.
 */
@Composable
internal fun FavouritesRail(
    rooms: List<RoomSummary>,
    onOpenRoom: (String) -> Unit,
    onLongClick: (RoomSummary) -> Unit,
    modifier: Modifier = Modifier
) {
    val label = stringResource(R.string.roomlist_favourites_rail)
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(horizontal = 4.dp),
        modifier = modifier.semantics { contentDescription = label }
    ) {
        items(rooms, key = { it.id }) { room ->
            RailFace(room, onClick = { onOpenRoom(room.id) }, onLongClick = { onLongClick(room) })
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RailFace(room: RoomSummary, onClick: () -> Unit, onLongClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val shape = if (room.isDirect) MaterialShapes.Cookie9Sided.toShape() else MaterialShapes.Cookie4Sided.toShape()
    val ring by animateColorAsState(
        if (room.hasUnread) colors.primary else Color.Transparent,
        MaterialTheme.motionScheme.defaultEffectsSpec()
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .width(FaceWidth)
            .pressSink(interaction)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp)
    ) {
        Box(Modifier.border(RingWidth, ring, shape).padding(RingGap)) {
            MatrixAvatar(
                name = room.name,
                media = room.avatar,
                size = FaceSize,
                shape = shape,
                container = if (room.isDirect) colors.tertiaryContainer else colors.primaryContainer,
                content = if (room.isDirect) colors.onTertiaryContainer else colors.onPrimaryContainer,
                textStyle = MaterialTheme.typography.titleLarge
            )
        }
        Text(
            text = room.name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (room.hasUnread) FontWeight.Bold else FontWeight.Medium,
            color = if (room.hasUnread) colors.onSurface else colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private val FaceSize = 56.dp
private val FaceWidth = 72.dp
private val RingWidth = 2.5.dp
private val RingGap = 4.dp
