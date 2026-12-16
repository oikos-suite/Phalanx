package org.phalanx.android.ui.screens.roomlist

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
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

/** At most this many favourites ride the rail; the Favourites chip lists them all. */
internal const val MAX_RAIL_ROOMS = 12

/** The favourites, in the list's own order (latest activity first), up to the rail's limit. */
internal fun railRooms(rooms: List<RoomSummary>): List<RoomSummary> =
    rooms.asSequence().filter { it.isFavourite }.take(MAX_RAIL_ROOMS).toList()

/**
 * The favourite chats as a row of faces above the list, one tap from the top of the screen. A ring
 * in the accent colour says a favourite has something unread; a long press opens the same menu as
 * its row.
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
        contentPadding = PaddingValues(horizontal = 12.dp),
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
    val shape = faceShape(room.isDirect)
    val ring by animateFloatAsState(
        if (room.hasUnread) 1f else 0f,
        MaterialTheme.motionScheme.defaultEffectsSpec()
    )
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
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.matchParentSize().ringBand(shape, colors.primary) { ring })
            MatrixAvatar(
                name = room.name,
                media = room.avatar,
                size = FaceSize,
                shape = shape,
                textStyle = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(RingWidth + RingGap)
            )
        }
        Text(
            text = railLabel(room.name),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (room.hasUnread) FontWeight.Bold else FontWeight.Medium,
            color = if (room.hasUnread) colors.primary else colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { contentDescription = room.name }
        )
    }
}

/**
 * The unread ring: the face's own shape with a smaller copy of itself cut out of its middle. The
 * gap between the band and the face is the screen's ground, so neither a ring nor its absence
 * leaves an outline on the header's glow.
 */
private fun Modifier.ringBand(shape: Shape, color: Color, alpha: () -> Float): Modifier =
    graphicsLayer {
        this.alpha = alpha()
        compositingStrategy = CompositingStrategy.Offscreen
    }.drawWithCache {
        val band = RingWidth.toPx()
        val hole = Size(size.width - band * 2, size.height - band * 2)
        val outer = shape.createOutline(size, layoutDirection, this)
        val inner = shape.createOutline(hole, layoutDirection, this)
        onDrawBehind {
            drawOutline(outer, color)
            translate(band, band) { drawOutline(inner, Color.Black, blendMode = BlendMode.Clear) }
        }
    }

private val FaceSize = 50.dp
private val FaceWidth = 66.dp
private val RingWidth = 4.dp
private val RingGap = 3.dp

/**
 * The name under a face: its first word ("Tom", "Weekend"), which fits the face's width where a
 * whole name would be cut mid-word. The row below the rail and TalkBack keep the full name.
 */
internal fun railLabel(name: String): String =
    name.trim().split(' ', limit = 2).first().trimEnd(',', ':', '-', '·')
