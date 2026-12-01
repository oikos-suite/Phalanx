package org.phalanx.android.ui.screens.roomlist

import org.junit.Assert.assertEquals
import org.junit.Test
import org.phalanx.android.data.model.NotifyMode
import org.phalanx.android.data.model.RoomSummary

class FocusDeckTest {
    private fun room(
        id: String,
        unread: Long = 1,
        archived: Boolean = false,
        notify: NotifyMode = NotifyMode.All
    ) = RoomSummary(
        id = id,
        name = id,
        isDirect = true,
        avatar = null,
        preview = null,
        previewIsOwn = false,
        previewSender = null,
        lastActivityMillis = null,
        unreadCount = unread,
        highlightCount = 0,
        isFavourite = false,
        isLowPriority = archived,
        notifyMode = notify
    )

    @Test
    fun `the deck holds the unread chats in the list's order`() {
        val rooms = listOf(room("a"), room("b", unread = 0), room("c"))
        assertEquals(listOf("a", "c"), focusDeck(rooms, emptySet()).map { it.id })
    }

    @Test
    fun `muted, archived and put off chats stay out of the deck`() {
        val rooms = listOf(
            room("muted", notify = NotifyMode.Muted),
            room("archived", archived = true),
            room("later"),
            room("waiting")
        )
        assertEquals(listOf("waiting"), focusDeck(rooms, setOf("later")).map { it.id })
    }

    @Test
    fun `the deck stops at its limit`() {
        val rooms = (1..30).map { room("r$it") }
        assertEquals(MAX_DECK, focusDeck(rooms, emptySet()).size)
    }
}
