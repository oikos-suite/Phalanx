package org.phalanx.android.ui.screens.room

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomTintTest {
    private val white = 0xFFFFFFFF.toInt()
    private val black = 0xFF000000.toInt()
    private val grey = 0xFF808080.toInt()
    private val red = 0xFFE53935.toInt()
    private val blue = 0xFF1E88E5.toInt()

    @Test
    fun `a picture without colour has no tint`() {
        assertNull(dominantColor(intArrayOf(white, black, grey, white)))
        assertNull(dominantColor(IntArray(0)))
    }

    @Test
    fun `a red logo on white reads red`() {
        val pixels = IntArray(100) { if (it < 10) red else white }
        assertClose(red, dominantColor(pixels))
    }

    @Test
    fun `the most present colour wins`() {
        val pixels = IntArray(30) { if (it < 20) blue else red }
        assertClose(blue, dominantColor(pixels))
    }

    @Test
    fun `transparent pixels are left out`() {
        val clearRed = red and 0x00FFFFFF
        val pixels = IntArray(30) { if (it < 20) clearRed else blue }
        assertClose(blue, dominantColor(pixels))
    }

    // Averaging in floats can land a unit short on a channel.
    private fun assertClose(expected: Int, actual: Int?) {
        assertNotNull(actual)
        val value = requireNotNull(actual)
        for (shift in intArrayOf(16, 8, 0)) {
            val e = expected shr shift and 0xFF
            val a = value shr shift and 0xFF
            assertTrue("channel at $shift: $e vs $a", abs(e - a) <= 1)
        }
        assertEquals(expected ushr 24, value ushr 24)
    }
}
