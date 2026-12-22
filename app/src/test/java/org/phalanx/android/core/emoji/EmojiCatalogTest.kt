package org.phalanx.android.core.emoji

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmojiCatalogTest {
    private val list = File("src/main/assets/emoji.txt")
    private val all = parseEmoji(list.bufferedReader()) { true }

    @Test
    fun `the shipped list has every group and no emoji twice`() {
        assertEquals(EmojiGroup.entries, all.keys.toList())
        val emoji = all.values.flatten().map { it.emoji }
        assertEquals(emoji.size, emoji.toSet().size)
        assertTrue(emoji.size > 1_500)
    }

    @Test
    fun `finds an emoji in French and in English, accents or not`() {
        listOf("cœur rouge", "coeur rouge", "Red heart").forEach { query ->
            assertEquals(query, "❤️", all.matching(query).first().emoji)
        }
        assertEquals("🎂", all.matching("gâteau").first { it.emoji == "🎂" }.emoji)
    }

    @Test
    fun `an emoji named by the word comes before one that only starts so`() {
        assertEquals("🔥", all.matching("feu").first().emoji)
        assertTrue(all.matching("chat").first().name.startsWith("chat"))
    }

    @Test
    fun `nothing typed or an unknown word finds nothing`() {
        assertTrue(all.matching(" ").isEmpty())
        assertTrue(all.matching("zzzz").isEmpty())
    }

    @Test
    fun `an emoji the phone cannot draw is left out`() {
        val drawn = parseEmoji(list.bufferedReader()) { it != "😀" }
        assertTrue(drawn.getValue(EmojiGroup.Smileys).none { it.emoji == "😀" })
    }
}
