package org.phalanx.android.core.matrix

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import org.matrix.rustcomponents.sdk.RoomListException
import org.matrix.rustcomponents.sdk.RoomListLoadingState
import org.matrix.rustcomponents.sdk.RoomListLoadingStateListener
import org.matrix.rustcomponents.sdk.SyncService
import org.phalanx.android.data.model.RoomSummary

/**
 * The rooms, or null while the SDK has neither a stored list nor its first answer from the server.
 * Without this a new sign-in, or a phone that lost its cache, would say "no conversations" for the
 * moment before the list arrives, instead of showing it is still loading.
 */
internal fun SyncService.roomsOnceLoaded(rooms: Flow<List<RoomSummary>>): Flow<List<RoomSummary>?> =
    combine(rooms, listLoaded()) { list, loaded -> list.takeIf { it.isNotEmpty() || loaded } }

private fun SyncService.listLoaded(): Flow<Boolean> = callbackFlow {
    val roomList = roomListService().allRooms()
    val listener = object : RoomListLoadingStateListener {
        override fun onUpdate(state: RoomListLoadingState) {
            trySend(state is RoomListLoadingState.Loaded)
        }
    }
    val result = try {
        roomList.loadingState(listener)
    } catch (_: RoomListException) {
        // The SDK can't say: show the list as it comes, as before there was a loading state.
        null
    }
    send(result?.state?.let { it is RoomListLoadingState.Loaded } ?: true)
    try {
        awaitClose()
    } finally {
        result?.stateStream?.cancel()
        result?.stateStream?.destroy()
        roomList.destroy()
    }
}.distinctUntilChanged()
