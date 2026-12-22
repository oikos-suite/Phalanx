package org.phalanx.android.ui.screens.roomlist

import org.junit.Assert.assertEquals
import org.junit.Test
import org.phalanx.android.data.model.RoomSummary

class FavouritesRailTest {
    private fun room(id: String, favourite: Boolean) = RoomSummary(
        id = id,
        name = id,
        isDirect = true,
        avatar = null,
        preview = null,
        previewIsOwn = false,
        previewSender = null,
        lastActivityMillis = null,
        unreadCount = 0,
        highlightCount = 0,
        isFavourite = favourite
    )

    @Test
    fun `the rail holds the favourites in the list's order`() {
        val rooms = listOf(room("a", false), room("b", true), room("c", false), room("d", true))
        assertEquals(listOf("b", "d"), railRooms(rooms).map { it.id })
    }

    @Test
    fun `a face is labelled with the first word of its name`() {
        assertEquals("Weekend", railLabel("Weekend à Lyon"))
        assertEquals("Tom", railLabel(" Tom Rivière"))
        assertEquals("Maman", railLabel("Maman"))
        assertEquals("Équipe", railLabel("Équipe: projet"))
    }
}
