package org.phalanx.android.core.emoji

import android.content.Context
import android.graphics.Paint
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.BufferedReader
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.phalanx.android.core.contacts.nameKey

/** One [emoji], its French [name] and every word that finds it, French or English, without accents or capitals. */
data class NamedEmoji(val emoji: String, val name: String, val words: List<String>)

/** The groups every emoji keyboard shows, in its order; [key] is the group's name in the asset. */
enum class EmojiGroup(val key: String) {
    Smileys("smileys"),
    People("people"),
    Nature("nature"),
    Food("food"),
    Travel("travel"),
    Activities("activities"),
    Objects("objects"),
    Symbols("symbols"),
    Flags("flags")
}

/** Every emoji this phone can draw, read once from the app's own list (see tools/emoji-list). */
@Singleton
class EmojiCatalog @Inject constructor(@ApplicationContext private val context: Context) {
    private val lock = Mutex()
    private var read: Map<EmojiGroup, List<NamedEmoji>>? = null

    suspend fun groups(): Map<EmojiGroup, List<NamedEmoji>> = lock.withLock {
        read ?: withContext(Dispatchers.IO) {
            val pen = Paint()
            // An emoji newer than the phone's font would show as an empty box.
            parseEmoji(context.assets.open(ASSET).bufferedReader()) { pen.hasGlyph(it) }
        }.also { read = it }
    }

    private companion object {
        const val ASSET = "emoji.txt"
    }
}

internal fun parseEmoji(list: BufferedReader, drawable: (String) -> Boolean): Map<EmojiGroup, List<NamedEmoji>> {
    val groups = LinkedHashMap<EmojiGroup, MutableList<NamedEmoji>>()
    var current = mutableListOf<NamedEmoji>()
    list.useLines { lines ->
        lines.filterNot { it.startsWith("!") }.forEach { line ->
            if (line.startsWith("# ")) {
                val group = EmojiGroup.entries.first { it.key == line.drop(2) }
                current = groups.getOrPut(group) { mutableListOf() }
                return@forEach
            }
            val (emoji, name, others) = line.split('\t')
            if (drawable(emoji)) current += NamedEmoji(emoji, name, name.split(' ') + others.split(' '))
        }
    }
    return groups
}

/**
 * The emoji whose words start with every word of [query]: the one named exactly that first ("feu"
 * finds a fire before a traffic light), then those whose name starts so, then those only tagged with it.
 */
internal fun Map<EmojiGroup, List<NamedEmoji>>.matching(query: String): List<NamedEmoji> {
    val typed = nameKey(query).replace("œ", "oe")
    if (typed.isEmpty()) return emptyList()
    val starts = typed.split(' ')
    return values.flatten()
        .filter { emoji -> starts.all { start -> emoji.words.any { it.startsWith(start) } } }
        .sortedBy {
            when {
                it.name == typed -> 0
                it.name.startsWith(typed) -> 1
                else -> 2
            }
        }
}
