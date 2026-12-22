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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.MatrixAvatar
import org.phalanx.android.ui.components.pressSink
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.faceShape

/**
 * The way into the catch-up, on one quiet line over the chats: whose messages it would read, how
 * many, and a chevron. It is a shortcut, so it never outweighs the chats under it.
 */
@Composable
internal fun CatchUpCard(summary: CatchUpSummary, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onOpen,
        shape = CardShape,
        color = colors.secondaryContainer,
        contentColor = colors.onSecondaryContainer,
        interactionSource = interaction,
        modifier = modifier.fillMaxWidth().pressSink(interaction)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)
        ) {
            Faces(summary.chats.take(MAX_FACES), ground = colors.secondaryContainer)
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.catch_up_title),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = summaryLine(summary),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Symbols.KeyboardArrowRight, contentDescription = null)
        }
    }
}

/** The chats it would read, each face overlapping the one before with a rim of the card's [ground] between. */
@Composable
private fun Faces(chats: List<RoomSummary>, ground: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(-FaceOverlap)) {
        chats.forEach { chat ->
            val shape = faceShape(chat.isDirect)
            Box(Modifier.size(FaceSize).background(ground, shape), contentAlignment = Alignment.Center) {
                MatrixAvatar(
                    name = chat.name,
                    media = chat.avatar,
                    size = FaceSize - FaceRim * 2,
                    shape = shape,
                    textStyle = MaterialTheme.typography.labelMedium
                )
            }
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

private const val MAX_FACES = 3
private val FaceSize = 36.dp
private val FaceRim = 2.dp
private val FaceOverlap = 12.dp
