package org.phalanx.android.data.repository

import org.phalanx.android.data.model.NotifyMode

/** What can be done to a whole room from the room list or its details, without opening it. */
interface RoomActionsRepository {
    suspend fun setFavourite(roomId: String, favourite: Boolean): Result<Unit>

    /** Unread puts the flag back on; read clears it and sends a read receipt for the latest message. */
    suspend fun setUnread(roomId: String, unread: Boolean): Result<Unit>

    /**
     * Sets how much the room may notify through the account's push rules, so the server stops
     * pushing what it shouldn't; [NotifyMode.All] restores the account's default.
     */
    suspend fun setNotifyMode(roomId: String, mode: NotifyMode): Result<Unit>

    suspend fun leave(roomId: String): Result<Unit>

    /** Archives or restores the room, through the low-priority tag every Matrix client shares. */
    suspend fun setArchived(roomId: String, archived: Boolean): Result<Unit>

    /** The id of the direct chat with [userId]: the existing one, or a new encrypted one inviting them. */
    suspend fun directRoomWith(userId: String): Result<String>
}
