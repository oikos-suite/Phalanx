package org.phalanx.android.ui.screens.roomlist

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.phalanx.android.data.model.RoomSummary

class CatchUpSummaryTest {
    private fun room(id: String, unread: Long, mentions: Long = 0) = RoomSummary(
        id = id,
        name = id,
        isDirect = false,
        avatar = null,
        preview = null,
        previewIsOwn = false,
        previewSender = null,
        lastActivityMillis = null,
        unreadCount = unread,
        highlightCount = mentions,
        isFavourite = false
    )

    @Test
    fun `a few unread messages are quicker to read than to sum up`() {
        assertNull(catchUpOf(listOf(room("a", WORTH_SUMMING_UP - 1), room("b", 0))))
    }

    @Test
    fun `from the threshold on, it counts every chat with something unread`() {
        val summary = catchUpOf(listOf(room("a", 2), room("b", WORTH_SUMMING_UP, mentions = 1), room("c", 0)))
        assertEquals(WORTH_SUMMING_UP + 2, summary?.unread)
        assertEquals(listOf("b", "a"), summary?.chats?.map { it.id })
        assertEquals(1L, summary?.mentions)
    }
}
