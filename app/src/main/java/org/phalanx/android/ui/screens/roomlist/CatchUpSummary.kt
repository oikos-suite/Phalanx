package org.phalanx.android.ui.screens.roomlist

import androidx.compose.runtime.Immutable
import org.phalanx.android.core.ai.roomsToCatchUp
import org.phalanx.android.data.model.RoomSummary

/** What a catch-up would read: [unread] messages in [chats], most worth reading first, [mentions] naming the user. */
@Immutable
data class CatchUpSummary(val unread: Long, val chats: List<RoomSummary>, val mentions: Long)

/** Null while there is too little unread for summing it up to be quicker than reading it. */
internal fun catchUpOf(rooms: List<RoomSummary>): CatchUpSummary? {
    val toRead = roomsToCatchUp(rooms, System.currentTimeMillis())
    val unread = toRead.sumOf { it.unreadCount }
    if (unread < WORTH_SUMMING_UP) return null
    return CatchUpSummary(unread = unread, chats = toRead, mentions = toRead.sumOf { it.highlightCount })
}

/** Below this many unread messages, opening the chats is faster than waiting for their summary. */
internal const val WORTH_SUMMING_UP = 5L
