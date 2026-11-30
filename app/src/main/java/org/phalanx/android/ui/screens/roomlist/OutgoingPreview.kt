package org.phalanx.android.ui.screens.roomlist

import org.phalanx.android.data.model.ConnectionState
import org.phalanx.android.data.model.OutgoingState
import org.phalanx.android.data.model.RoomSummary

/**
 * The SDK only knows whether a message is sending or stuck. Without a connection both just wait:
 * the queue is turned back on once the server answers, so nothing needs the user yet.
 */
internal fun RoomSummary.withConnection(connection: ConnectionState): RoomSummary {
    val outgoing = previewOutgoing ?: return this
    val waiting = connection != ConnectionState.Online && outgoing != OutgoingState.Waiting
    return if (waiting) copy(previewOutgoing = OutgoingState.Waiting) else this
}
