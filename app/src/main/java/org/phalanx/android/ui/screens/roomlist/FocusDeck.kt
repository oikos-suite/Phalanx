package org.phalanx.android.ui.screens.roomlist

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.PressButton
import org.phalanx.android.ui.components.PressTonalButton
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.Symbols

/** At most this many chats wait in the deck; the rest are in the list as usual. */
internal const val MAX_DECK = 20

/**
 * The chats that wait on the user, for the Focus deck: unread, not muted, not archived and not
 * put off for this visit, in the list's own order (latest activity first).
 */
internal fun focusDeck(rooms: List<RoomSummary>, later: Set<String>): List<RoomSummary> =
    rooms.asSequence()
        .filter { it.hasUnread && !it.isMuted && !it.isLowPriority && it.id !in later }
        .take(MAX_DECK)
        .toList()

/** What the deck needs from the screen: the top card's last messages, and what its buttons do. */
internal class FocusActions(
    val later: Set<String>,
    val lines: List<PeekLine>,
    val onPeek: (String) -> Unit,
    val onRead: (RoomSummary) -> Unit,
    val onLater: (RoomSummary) -> Unit
)

/**
 * Focus mode's head of the list: the chats waiting on an answer as a deck, worked through one at a
 * time. The top card shows its last messages without marking them read; fling it left to mark it
 * read, right to put it off, or tap it to open the chat. The next card rises into its place.
 */
@Composable
internal fun FocusDeck(
    deck: List<RoomSummary>,
    focus: FocusActions,
    onOpenRoom: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val top = deck.firstOrNull()
    LaunchedEffect(top?.id) { top?.let { focus.onPeek(it.id) } }
    // The buttons throw the top card as a fling would: 1 to the right (later), -1 to the left (read).
    var thrown by remember(top?.id) { mutableIntStateOf(0) }
    val motion = MaterialTheme.motionScheme
    Column(modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // The count rolls over as a card leaves: the old line lifts away, the new one rises.
        AnimatedContent(
            targetState = deck.size,
            transitionSpec = {
                val enter = slideInVertically(motion.defaultSpatialSpec()) { it / 2 } +
                    fadeIn(motion.defaultEffectsSpec())
                val exit = slideOutVertically(motion.fastSpatialSpec()) { -it / 2 } +
                    fadeOut(motion.fastEffectsSpec())
                enter togetherWith exit
            }
        ) { waiting ->
            Text(
                text = if (waiting == 0) {
                    stringResource(R.string.focus_clear)
                } else {
                    pluralStringResource(R.plurals.focus_waiting, waiting, waiting)
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
        }
        if (top == null) return@Column
        AnimatedContent(
            targetState = top,
            contentKey = { it.id },
            transitionSpec = {
                (scaleIn(motion.defaultSpatialSpec(), initialScale = NEXT_SCALE) + fadeIn(motion.defaultEffectsSpec()))
                    .togetherWith(fadeOut(motion.fastEffectsSpec()))
                    .using(SizeTransform(clip = false))
            }
        ) { room ->
            Box {
                if (deck.size > 1) NextCard()
                FlingCard(
                    onFlingRight = { focus.onLater(room) },
                    onFlingLeft = { focus.onRead(room) },
                    onClick = { onOpenRoom(room.id) },
                    thrown = if (room.id == top.id) thrown else 0
                ) {
                    PeekCard(
                        room,
                        focus.lines,
                        subtitle = peekMeta(room),
                        container = MaterialTheme.colorScheme.surfaceContainer
                    )
                }
            }
        }
        // One filled button, the one most taps go to; the two ways to set the card aside are tonal
        // and compact, and the row runs the card's full width.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PressTonalButton(onClick = { thrown = 1 }, contentPadding = CompactPadding) {
                ButtonLabel(Symbols.Schedule, R.string.focus_later)
            }
            PressTonalButton(onClick = { thrown = -1 }, contentPadding = CompactPadding) {
                ButtonLabel(Symbols.MarkChatRead, R.string.focus_read)
            }
            PressButton(onClick = { onOpenRoom(top.id) }, modifier = Modifier.weight(1f)) {
                ButtonLabel(Symbols.Chat, R.string.focus_open)
            }
        }
    }
}

/** The edge of the next card, peeking out under the top one so the deck reads as a pile. */
@Composable
private fun BoxScope.NextCard() {
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .matchParentSize()
            .offset(y = NextOffset)
            .graphicsLayer {
                scaleX = NEXT_SCALE
                scaleY = NEXT_SCALE
            }
    ) {}
}

@Composable
private fun ButtonLabel(icon: ImageVector, @StringRes label: Int) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
    Text(stringResource(label), modifier = Modifier.padding(start = ButtonDefaults.IconSpacing))
}

private val CompactPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
private val NextOffset = 12.dp
private const val NEXT_SCALE = 0.94f
