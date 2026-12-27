package org.phalanx.android.ui.screens.roomlist

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.TileShape
import org.phalanx.android.ui.theme.card

/**
 * The way into the catch-up, as one row over the chats, drawn as they are: its mark where they
 * have a face, how much it would read and from whom. It is a shortcut, so it never outweighs them.
 */
@Composable
internal fun CatchUpCard(summary: CatchUpSummary, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onOpen,
        shape = TileShape,
        color = colors.card,
        interactionSource = interaction,
        modifier = modifier.fillMaxWidth().pressSink(interaction)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Box(
                Modifier.size(MarkSize).background(colors.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Symbols.Summarize, contentDescription = null, tint = colors.onPrimaryContainer)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.catch_up_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = summaryLine(summary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Symbols.KeyboardArrowRight, contentDescription = null, tint = colors.onSurfaceVariant)
        }
    }
}

/** "1 mention · 7 unread · Mum, Weekend in Lyon": what matters first, so the names are what gets cut. */
@Composable
private fun summaryLine(summary: CatchUpSummary): String {
    val unread = summary.unread.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    val mentions = summary.mentions.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    val parts = buildList {
        if (mentions > 0) add(pluralStringResource(R.plurals.catch_up_card_mentions, mentions, mentions))
        add(pluralStringResource(R.plurals.catch_up_unread, unread, unread))
        add(summary.chats.joinToString { it.name })
    }
    return parts.joinToString(" ${stringResource(R.string.dot_separator)} ")
}

/** As wide as a chat's face, so the names line up down the page. */
private val MarkSize = 52.dp
