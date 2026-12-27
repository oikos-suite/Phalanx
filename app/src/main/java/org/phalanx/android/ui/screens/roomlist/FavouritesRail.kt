package org.phalanx.android.ui.screens.roomlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import org.phalanx.android.ui.components.edgeFade
import org.phalanx.android.ui.components.itemMotion
import org.phalanx.android.ui.components.listEntrance
import org.phalanx.android.ui.components.rememberIntro
import org.phalanx.android.ui.theme.faceShape
import org.phalanx.android.ui.theme.page

/** The favourites, in the list's own order (latest activity first). */
internal fun railRooms(rooms: List<RoomSummary>): List<RoomSummary> = rooms.filter { it.isFavourite }

/**
 * The favourite chats as a row of large faces above the list, one tap from the top of the screen. A
 * dot in the accent colour says a favourite has something unread; a long press opens the same menu
 * as its row.
 */
@Composable
internal fun FavouritesRail(
    rooms: List<RoomSummary>,
    onOpenRoom: (String) -> Unit,
    onLongClick: (RoomSummary) -> Unit,
    modifier: Modifier = Modifier
) {
    val label = stringResource(R.string.roomlist_favourites_rail)
    val intro = rememberIntro()
    val listState = rememberLazyListState()
    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        // A face is narrower than its place: the first one starts on the title's own edge.
        contentPadding = PaddingValues(horizontal = 20.dp),
        modifier = modifier.edgeFade(listState).semantics { contentDescription = label }
    ) {
        itemsIndexed(rooms, key = { _, room -> room.id }) { index, room ->
            RailFace(
                room,
                onClick = { onOpenRoom(room.id) },
                onLongClick = { onLongClick(room) },
                modifier = itemMotion().listEntrance(index, intro)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RailFace(room: RoomSummary, onClick: () -> Unit, onLongClick: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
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
        Box {
            MatrixAvatar(
                name = room.name,
                media = room.avatar,
                size = FaceSize,
                shape = faceShape(room.isDirect),
                textStyle = MaterialTheme.typography.titleLarge
            )
            RailDot(room.hasUnread, Modifier.align(Alignment.TopEnd))
        }
        Text(
            text = railLabel(room.name),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (room.hasUnread) FontWeight.SemiBold else null,
            color = if (room.hasUnread) colors.onSurface else colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { contentDescription = room.name }
        )
    }
}

/** Something unread, as a dot set into the face's edge by a rim of the page's own colour. */
@Composable
private fun RailDot(visible: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
        exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
        modifier = modifier
    ) {
        Box(
            Modifier
                .size(DotSize)
                .background(colors.page, CircleShape)
                .padding(DotRim)
                .background(colors.primary, CircleShape)
        )
    }
}

private val FaceSize = 64.dp
private val FaceWidth = 72.dp
private val DotSize = 20.dp
private val DotRim = 4.dp

/**
 * The name under a face: its first word ("Tom", "Weekend"), which fits the face's width where a
 * whole name would be cut mid-word. The row below the rail and TalkBack keep the full name.
 */
internal fun railLabel(name: String): String =
    name.trim().split(' ', limit = 2).first().trimEnd(',', ':', '-', '·')
