package org.phalanx.android.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class RoomSummary(
    val id: String,
    val name: String,
    val isDirect: Boolean,
    /** The room's avatar, or for a DM the other person's. */
    val avatar: MediaRef?,
    /** The latest message; null when the room has none that can be shown. */
    val preview: MessageBody?,
    /** Whether [preview] was sent by this account, so the row can prefix it. */
    val previewIsOwn: Boolean,
    /** Who sent [preview], for group chats. */
    val previewSender: String?,
    /** Set while [preview] is this account's and has not reached the server yet. */
    val previewOutgoing: OutgoingState? = null,
    val lastActivityMillis: Long?,
    /** Unread messages, counted on the device so encrypted and mentions-only rooms count too. */
    val unreadCount: Long,
    val highlightCount: Long,
    val isFavourite: Boolean,
    /** Marked unread by hand, here or on another device; shown like a room with new messages. */
    val isMarkedUnread: Boolean = false,
    /** The other person's Matrix ID in a one-to-one chat, so they can be blocked from it. */
    val dmUserId: String? = null,
    /** Who a one-to-one chat could be with, when the user's own bridged account is in it too. */
    val dmCandidates: List<String> = emptyList(),
    val topic: String? = null,
    val memberCount: Long = 0,
    val isEncrypted: Boolean = false,
    /** Archived by hand (Matrix's low-priority tag), so other clients file it away too. */
    val isLowPriority: Boolean = false,
    /** Events pinned in the room, as every member's client shows them. */
    val pinnedEventIds: Set<String> = emptySet(),
    /** The network the room is bridged to; null for a Matrix-only room. */
    val bridge: Bridge? = null,
    /** How much the room may notify, here and on any device sharing the account's push rules. */
    val notifyMode: NotifyMode = NotifyMode.All
) {
    val hasUnread: Boolean
        get() = unreadCount > 0 || isMarkedUnread

    /** Nothing notifies, mentions included. */
    val isMuted: Boolean
        get() = notifyMode == NotifyMode.Muted

    /** Muted, or down to mentions: the user chose not to hear of everything said there. */
    val isQuiet: Boolean
        get() = notifyMode != NotifyMode.All
}
