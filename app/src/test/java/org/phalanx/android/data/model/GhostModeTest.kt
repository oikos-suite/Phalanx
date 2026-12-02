package org.phalanx.android.data.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GhostModeTest {
    private val sharing = AppSettings(publicReadReceipts = true, sendTypingNotices = true)

    @Test
    fun `ghost mode hides reads and typing that are otherwise shared`() {
        val ghost = sharing.copy(ghostMode = true)
        assertFalse(ghost.sharesReadReceipts)
        assertFalse(ghost.sharesTyping)
    }

    @Test
    fun `turning ghost mode off brings the user's own choices back`() {
        assertTrue(sharing.sharesReadReceipts)
        assertTrue(sharing.sharesTyping)
        assertFalse(AppSettings().sharesReadReceipts)
        assertFalse(AppSettings().sharesTyping)
    }
}
