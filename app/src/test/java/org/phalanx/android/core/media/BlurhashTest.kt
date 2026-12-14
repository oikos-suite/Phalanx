package org.phalanx.android.core.media

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BlurhashTest {
    private fun opaque(rgb: Int) = 0xFF000000.toInt() or rgb

    @Test
    fun `decodes the reference hash as the reference implementation does`() {
        val pixels = Blurhash.decode("LEHV6nWB2yk8pyo0adR*.7kCMdnj", 3, 2)
        val expected = intArrayOf(0x87A4B1, 0xACB1AF, 0xAAAFAC, 0x7894A2, 0x96807D, 0x96877D).map(::opaque)
        assertArrayEquals(expected.toIntArray(), pixels)
    }

    @Test
    fun `encodes a flat colour as the reference implementation does`() {
        val pixels = IntArray(4 * 3) { opaque(0xC8285A) }
        assertEquals("L\$M_Ai]VfQ]V||w|fQw|fQfQfQfQ", Blurhash.encode(pixels, 4, 3))
    }

    @Test
    fun `the hash says how many components it holds`() {
        val pixels = IntArray(10 * 10) { opaque(it * 0x010203) }
        val hash = Blurhash.encode(pixels, 10, 10, componentsX = 2, componentsY = 5)
        assertEquals('b', hash.first())
        assertEquals(4 + 2 * 2 * 5, hash.length)
        assertEquals(36, Blurhash.decode(hash, 6, 6)?.size)
    }

    @Test
    fun `rejects what isn't a hash`() {
        assertNull(Blurhash.decode("bad", 3, 2))
        assertNull(Blurhash.decode("LEHV6nWB2yk8pyo0adR*.7kCMdn", 3, 2))
        assertNull(Blurhash.decode("LEHV6nWB2yk8pyo0adR*.7kCMdn!", 3, 2))
        assertNull(Blurhash.decode("LEHV6nWB2yk8pyo0adR*.7kCMdnj", 0, 2))
    }
}
