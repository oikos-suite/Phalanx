package org.phalanx.android.ui.screens.roomlist

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.SectionLabel
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.footBlur
import org.phalanx.android.ui.components.listEntrance
import org.phalanx.android.ui.components.rememberIntro
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.Symbols

/** The loaded rooms under their filter row, each sliding into place as the list changes. */
@Composable
internal fun RoomList(
    state: RoomListUiState.Loaded,
    drafts: Map<String, String>,
    padding: PaddingValues,
    catchUp: CatchUpSummary?,
    onFilter: (RoomFilter) -> Unit,
    onOpenCatchUp: () -> Unit,
    onOpenRoom: (String) -> Unit,
    onLongClick: (RoomSummary) -> Unit,
    liftedId: String? = null,
    onToggleRead: (RoomSummary) -> Unit = {},
    onToggleArchived: (RoomSummary) -> Unit = {},
    /** Null outside Focus mode. */
    focus: FocusActions? = null
) {
    // A new tab or chip is a new list: it starts at the top and its rows rise in again, in order.
    key(state.filter, state.source) {
        RoomListBody(
            state,
            drafts,
            padding,
            catchUp,
            onFilter,
            onOpenCatchUp,
            onOpenRoom,
            onLongClick,
            liftedId,
            onToggleRead,
            onToggleArchived,
            focus
        )
    }
}

@Composable
private fun RoomListBody(
    state: RoomListUiState.Loaded,
    drafts: Map<String, String>,
    padding: PaddingValues,
    catchUp: CatchUpSummary?,
    onFilter: (RoomFilter) -> Unit,
    onOpenCatchUp: () -> Unit,
    onOpenRoom: (String) -> Unit,
    onLongClick: (RoomSummary) -> Unit,
    liftedId: String?,
    onToggleRead: (RoomSummary) -> Unit,
    onToggleArchived: (RoomSummary) -> Unit,
    focus: FocusActions?
) {
    val motion = MaterialTheme.motionScheme
    val rooms = state.rooms
    val rail = remember(rooms) { railRooms(rooms) }
    // In Focus mode the chats waiting on an answer leave the list for the deck above it.
    val focusing = focus != null && state.filter == RoomFilter.All
    val deck = remember(rooms, focus?.later, focusing) {
        if (focusing) focusDeck(rooms, focus?.later.orEmpty()) else emptyList()
    }
    val listed = remember(rooms, deck) {
        val waiting = deck.mapTo(HashSet()) { it.id }
        rooms.filterNot { it.id in waiting }
    }
    // Rows composed in the list's first moments get the staggered entrance; later ones don't.
    val intro = rememberIntro()
    LazyColumn(
        // The chats melt away behind the floating toolbar, and the last one scrolls clear of it.
        modifier = Modifier.fillMaxSize().footBlur(padding.calculateBottomPadding() + HomeToolbarClearance),
        contentPadding = PaddingValues(
            top = padding.calculateTopPadding() + 4.dp,
            bottom = padding.calculateBottomPadding() + HomeToolbarClearance + 8.dp
        ),
    ) {
        if (catchUp != null && state.filter != RoomFilter.Archived) {
            item(key = CATCH_UP_KEY, contentType = CATCH_UP_KEY) {
                CatchUpCard(
                    catchUp,
                    onOpenCatchUp,
                    Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp).animateItem(
                        fadeInSpec = motion.defaultEffectsSpec(),
                        placementSpec = motion.defaultSpatialSpec(),
                        fadeOutSpec = motion.defaultEffectsSpec()
                    )
                )
            }
        }
        if (focus != null && focusing) {
            item(key = FOCUS_KEY, contentType = FOCUS_KEY) {
                FocusDeck(
                    deck,
                    focus,
                    onOpenRoom,
                    Modifier.padding(bottom = 16.dp).animateItem(
                        fadeInSpec = motion.defaultEffectsSpec(),
                        placementSpec = motion.defaultSpatialSpec(),
                        fadeOutSpec = motion.defaultEffectsSpec()
                    )
                )
            }
        } else if (state.filter == RoomFilter.All && rail.isNotEmpty()) {
            item(key = RAIL_KEY, contentType = RAIL_KEY) {
                FavouritesRail(
                    rail,
                    onOpenRoom,
                    onLongClick,
                    Modifier.padding(bottom = 8.dp).animateItem(
                        fadeInSpec = motion.defaultEffectsSpec(),
                        placementSpec = motion.defaultSpatialSpec(),
                        fadeOutSpec = motion.defaultEffectsSpec()
                    )
                )
            }
        }
        item(key = FILTERS_KEY, contentType = FILTERS_KEY) {
            RoomFilterRow(state.filter, state.archivedCount, onFilter, Modifier.padding(bottom = 8.dp))
        }
        if (focusing && deck.isNotEmpty() && listed.isNotEmpty()) {
            item(key = CALM_KEY, contentType = CALM_KEY) {
                SectionLabel(
                    stringResource(R.string.focus_calm),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp).animateItem(
                        fadeInSpec = motion.defaultEffectsSpec(),
                        placementSpec = motion.defaultSpatialSpec(),
                        fadeOutSpec = motion.defaultEffectsSpec()
                    )
                )
            }
        }
        if (rooms.isEmpty()) {
            item(key = EMPTY_KEY, contentType = EMPTY_KEY) {
                Text(
                    text = stringResource(
                        if (state.filter == RoomFilter.All && state.source == RoomSource.All) {
                            R.string.roomlist_empty
                        } else {
                            R.string.roomlist_filter_empty
                        }
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 64.dp).animateItem(
                        fadeInSpec = motion.defaultEffectsSpec(),
                        placementSpec = motion.defaultSpatialSpec(),
                        fadeOutSpec = motion.defaultEffectsSpec()
                    )
                )
            }
        }
        itemsIndexed(listed, key = { _, room -> room.id }, contentType = { _, _ -> ROOM_ROW }) { index, room ->
            RowSwipe(
                start = readSwipe(room, onToggleRead),
                end = archiveSwipe(room, onToggleArchived),
                // A room that gets a new message slides to the top instead of jumping there, and
                // switching filters fades rooms out and in while the rest slide into place.
                modifier = Modifier
                    .animateItem(
                        fadeInSpec = motion.defaultEffectsSpec(),
                        placementSpec = motion.defaultSpatialSpec(),
                        fadeOutSpec = motion.defaultEffectsSpec()
                    )
                    .listEntrance(index, intro)
                    .padding(start = 16.dp, end = 16.dp, bottom = SegmentGap)
                    .clip(segmentedShape(index, listed.size, RowOuterCorner, RowInnerCorner))
            ) {
                RoomRow(
                    room,
                    draft = drafts[room.id],
                    shape = RectangleShape,
                    // Which network each chat is on matters only where networks are mixed.
                    networks = if (state.source == RoomSource.All) {
                        state.bridgesOf[room.id] ?: listOfNotNull(room.bridge)
                    } else {
                        emptyList()
                    },
                    lifted = room.id == liftedId,
                    onClick = { onOpenRoom(room.id) },
                    onLongClick = { onLongClick(room) }
                )
            }
        }
    }
}

private const val ROOM_ROW = 0

// The chats are one card cut into strips, as M3 Expressive groups a list.
private val RowOuterCorner = 28.dp
private val RowInnerCorner = 8.dp
private const val FILTERS_KEY = "filters"
private const val RAIL_KEY = "favourites_rail"
private const val FOCUS_KEY = "focus_deck"
private const val CALM_KEY = "focus_calm"
private const val CATCH_UP_KEY = "catch_up"
private const val EMPTY_KEY = "empty"

/** Swiping right marks the chat read, or unread when nothing waits in it. */
@Composable
private fun readSwipe(room: RoomSummary, onToggleRead: (RoomSummary) -> Unit): SwipeAction {
    val colors = MaterialTheme.colorScheme
    val read = room.hasUnread
    return SwipeAction(
        icon = if (read) Symbols.MarkChatRead else Symbols.MarkChatUnread,
        label = if (read) R.string.roomlist_swipe_read else R.string.roomlist_swipe_unread,
        container = colors.primaryContainer,
        content = colors.onPrimaryContainer,
        perform = { onToggleRead(room) }
    )
}

/** Swiping left archives the chat, or brings it back when it already is. */
@Composable
private fun archiveSwipe(room: RoomSummary, onToggleArchived: (RoomSummary) -> Unit): SwipeAction {
    val colors = MaterialTheme.colorScheme
    val archived = room.isLowPriority
    return SwipeAction(
        icon = if (archived) Symbols.Unarchive else Symbols.Archive,
        label = if (archived) R.string.roomlist_swipe_unarchive else R.string.roomlist_swipe_archive,
        container = colors.tertiaryContainer,
        content = colors.onTertiaryContainer,
        perform = { onToggleArchived(room) }
    )
}
