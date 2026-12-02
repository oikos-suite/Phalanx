package org.phalanx.android.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceSpeedTest {
    @Test
    fun `each tap speeds up, then goes back to normal`() {
        assertEquals(VoiceSpeed.Fast, VoiceSpeed.Normal.next())
        assertEquals(VoiceSpeed.Faster, VoiceSpeed.Fast.next())
        assertEquals(VoiceSpeed.Normal, VoiceSpeed.Faster.next())
    }
}
