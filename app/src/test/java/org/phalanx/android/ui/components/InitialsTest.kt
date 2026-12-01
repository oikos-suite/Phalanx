package org.phalanx.android.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test
import org.phalanx.android.ui.theme.avatarTone

class InitialsTest {
    @Test
    fun `first and last words give two letters`() {
        assertEquals("WL", initialsOf("Weekend à Lyon"))
        assertEquals("TR", initialsOf("Tom Rivière"))
    }

    @Test
    fun `one word gives one letter`() {
        assertEquals("M", initialsOf("Maman"))
    }

    @Test
    fun `matrix sigils are skipped`() {
        assertEquals("K", initialsOf("@k:exemple.org"))
        assertEquals("GJ", initialsOf("#grimpe jeudi"))
    }

    @Test
    fun `a name with no letter falls back to a hash`() {
        assertEquals("#", initialsOf("  "))
        assertEquals("#", initialsOf(""))
    }

    @Test
    fun `a name keeps its tone`() {
        assertEquals(avatarTone("Léa Dubois"), avatarTone("Léa Dubois"))
    }
}
