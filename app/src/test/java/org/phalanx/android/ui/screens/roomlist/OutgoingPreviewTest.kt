package org.phalanx.android.ui.screens.roomlist

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.phalanx.android.data.model.ConnectionState
import org.phalanx.android.data.model.OutgoingState
import org.phalanx.android.data.model.RoomSummary

class OutgoingPreviewTest {
    private fun room(outgoing: OutgoingState?) = RoomSummary(
        id = "r",
        name = "r",
        isDirect = true,
        avatar = null,
        preview = null,
        previewIsOwn = true,
        previewSender = null,
        previewOutgoing = outgoing,
        lastActivityMillis = null,
        unreadCount = 0,
        highlightCount = 0,
        isFavourite = false
    )

    private fun shown(outgoing: OutgoingState?, connection: ConnectionState) =
        room(outgoing).withConnection(connection).previewOutgoing

    @Test
    fun `online, a message shows as the SDK says`() {
        assertEquals(OutgoingState.Sending, shown(OutgoingState.Sending, ConnectionState.Online))
        assertEquals(OutgoingState.Failed, shown(OutgoingState.Failed, ConnectionState.Online))
    }

    @Test
    fun `without a connection, sending and stuck messages both wait`() {
        assertEquals(OutgoingState.Waiting, shown(OutgoingState.Sending, ConnectionState.Offline))
        assertEquals(OutgoingState.Waiting, shown(OutgoingState.Failed, ConnectionState.Connecting))
    }

    @Test
    fun `a sent message stays plain`() = assertNull(shown(null, ConnectionState.Offline))
}
