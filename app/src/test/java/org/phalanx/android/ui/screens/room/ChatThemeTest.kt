package org.phalanx.android.ui.screens.room

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChatThemeTest {
    @Test
    fun `a stored key gives its theme back`() {
        ChatTheme.entries.forEach { assertEquals(it, ChatTheme.of(it.key)) }
    }

    @Test
    fun `no key or an unknown one wears the avatar colour`() {
        assertNull(ChatTheme.of(null))
        assertNull(ChatTheme.of("retired-theme"))
    }

    @Test
    fun `keys are unique`() {
        assertEquals(ChatTheme.entries.size, ChatTheme.entries.map { it.key }.toSet().size)
    }
}
