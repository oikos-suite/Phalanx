package org.phalanx.android.ui.screens.search

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import java.text.Normalizer

/** [text] with every occurrence of [query] marked in bold on the accent's tone, ignoring case and accents. */
@Composable
internal fun highlight(text: String, query: String) = buildAnnotatedString {
    val needle = plain(query.trim())
    val searched = plain(text)
    if (needle.isEmpty()) {
        append(text)
        return@buildAnnotatedString
    }
    val mark = SpanStyle(
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        background = MaterialTheme.colorScheme.primaryContainer
    )
    var start = 0
    while (true) {
        val at = searched.indexOf(needle, start)
        if (at < 0) break
        append(text.substring(start, at))
        withStyle(mark) {
            append(text.substring(at, at + needle.length))
        }
        start = at + needle.length
    }
    append(text.substring(start))
}

/** "Sender · Conversation", or just the sender when the conversation is unknown or is them. */
internal fun origin(sender: String, roomName: String?): String =
    listOfNotNull(sender, roomName).distinct().joinToString(" · ")

/** [text] in lower case without its accents, letter for letter, so a place in one is the same place in the other. */
private fun plain(text: String): String = buildString(text.length) {
    text.forEach { append(Normalizer.normalize(it.toString(), Normalizer.Form.NFD).first().lowercaseChar()) }
}
