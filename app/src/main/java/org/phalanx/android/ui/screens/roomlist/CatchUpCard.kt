package org.phalanx.android.ui.screens.roomlist

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.theme.Symbols

/**
 * The first thing in the list when there is something to catch up on, as a hero card in Wanda's
 * manner: what it is, how much is waiting, and a large cookie-shaped arrow that turns and sinks
 * while the card is pressed. In the primary container so it reads as the way in, not a chat.
 */
@Composable
internal fun CatchUpCard(summary: CatchUpSummary, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(32.dp),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        interactionSource = interaction,
        modifier = modifier.fillMaxWidth().pressSink(interaction)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(start = 20.dp, end = 14.dp, top = 18.dp, bottom = 18.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.catch_up_card_eyebrow),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )
                Text(
                    text = stringResource(R.string.catch_up_open),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = summaryLine(summary),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CookieArrow(interaction)
        }
    }
}

/** The card's arrow on a nine-sided cookie that a press turns a little and sinks, then springs back. */
@Composable
private fun CookieArrow(interaction: InteractionSource) {
    val colors = MaterialTheme.colorScheme
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 1f else 0f, MaterialTheme.motionScheme.fastSpatialSpec())
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(CookieSize)
            .graphicsLayer {
                rotationZ = press * PRESSED_TURN
                scaleX = 1f - press * PRESSED_SINK
                scaleY = 1f - press * PRESSED_SINK
            }
            .background(colors.primary, MaterialShapes.Cookie9Sided.toShape())
    ) {
        Icon(
            Symbols.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.onPrimary,
            modifier = Modifier.size(32.dp).graphicsLayer { rotationZ = -press * PRESSED_TURN }
        )
    }
}

private val CookieSize = 72.dp
private const val PRESSED_TURN = 40f
private const val PRESSED_SINK = 0.08f

@Composable
private fun summaryLine(summary: CatchUpSummary): String {
    val unread = summary.unread.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    val mentions = summary.mentions.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    val messages = pluralStringResource(R.plurals.catch_up_card_unread, summary.chats, unread, summary.chats)
    if (mentions == 0) return messages
    return stringResource(
        R.string.catch_up_card_with_mentions,
        messages,
        pluralStringResource(R.plurals.catch_up_card_mentions, mentions, mentions)
    )
}
