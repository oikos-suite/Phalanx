package org.phalanx.android.ui.screens.roomlist

import org.junit.Assert.assertEquals
import org.junit.Test
import org.phalanx.android.R

class GreetingTest {
    @Test
    fun `each part of the day has its greeting`() {
        assertEquals(R.string.roomlist_greeting_night, greetingFor(4))
        assertEquals(R.string.roomlist_greeting_morning, greetingFor(5))
        assertEquals(R.string.roomlist_greeting_morning, greetingFor(11))
        assertEquals(R.string.roomlist_greeting_afternoon, greetingFor(12))
        assertEquals(R.string.roomlist_greeting_evening, greetingFor(18))
        assertEquals(R.string.roomlist_greeting_evening, greetingFor(22))
        assertEquals(R.string.roomlist_greeting_night, greetingFor(23))
        assertEquals(R.string.roomlist_greeting_night, greetingFor(0))
    }
}
