package org.phalanx.android.ui.screens.room

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.core.format.EntityAction
import org.phalanx.android.core.format.FoundEntity
import org.phalanx.android.data.model.MessageBody
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.components.stagger
import org.phalanx.android.ui.theme.Elevation
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.TileShape

private val QuickReactions = listOf("👍", "❤️", "😂", "😮", "😢", "🙏")

/**
 * The long-pressed message, lifted above the dimmed timeline on its own side: who sent it and when,
 * the quick reactions over it, the message itself a size up with what was found in it underlined,
 * and what can be done with those finds right under it.
 */
@Composable
internal fun MessageLiftStage(
    message: TimelineEntry.Message,
    pinned: Boolean,
    bookmarked: Boolean,
    found: List<FoundEntity>,
    onReact: (String) -> Unit,
    onMoreReactions: () -> Unit,
    onReactWithMix: (() -> Unit)?,
    onEntityAction: (EntityAction) -> Unit,
    /** What can be done with it: a card under the message, unfolding from its corner. */
    menu: @Composable () -> Unit
) {
    val align = if (message.isOwn) Alignment.End else Alignment.Start
    Column(Modifier.fillMaxWidth(), horizontalAlignment = align, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            metaOf(message, pinned, bookmarked),
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = META_ALPHA),
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        if (message.body != MessageBody.Redacted && message.eventId != null) {
            ReactionPill(message, onReact, onMoreReactions, onReactWithMix)
        }
        LiftedBubble(message, found)
        SmartChips(found, onEntityAction)
        Surface(
            shape = TileShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
            shadowElevation = Elevation.Lifted,
            modifier = Modifier
                .width(MenuWidth)
                .riseIn(MENU_DELAY, 0.dp, MENU_FROM, TransformOrigin(if (message.isOwn) 1f else 0f, 0f))
        ) {
            Column(Modifier.padding(top = 8.dp)) { menu() }
        }
    }
}

@Composable
private fun metaOf(message: TimelineEntry.Message, pinned: Boolean, bookmarked: Boolean): String {
    val parts = buildList {
        add(if (message.isOwn) stringResource(R.string.summary_you) else message.senderName)
        add(remember(message.timestampMillis) { formatTime(message.timestampMillis) })
        if (pinned) add(stringResource(R.string.message_pinned))
        if (bookmarked) add(stringResource(R.string.message_bookmarked))
    }
    return parts.joinToString(" · ")
}

@Composable
private fun ReactionPill(
    message: TimelineEntry.Message,
    onReact: (String) -> Unit,
    onMore: () -> Unit,
    onMix: (() -> Unit)?
) {
    val colors = MaterialTheme.colorScheme
    // The mix button leaves each a little less room on a narrow phone.
    val size = if (onMix != null) 36.dp else 40.dp
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = colors.surfaceContainer,
        shadowElevation = Elevation.Floating,
        modifier = Modifier.riseIn(0L, rise = 10.dp, from = BAR_FROM)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            QuickReactions.forEachIndexed { index, key ->
                val mine = message.reactions.any { it.key == key && it.byMe }
                // Each face pops from nothing a beat after the one before it.
                Surface(
                    onClick = { onReact(key) },
                    shape = CircleShape,
                    color = if (mine) colors.secondaryContainer else Color.Transparent,
                    modifier = Modifier.size(size).riseIn(stagger(index, REACT_FIRST, REACT_STEP), 0.dp, from = 0f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(key, style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }
            Surface(
                onClick = onMore,
                shape = CircleShape,
                color = colors.surfaceContainerHighest,
                modifier = Modifier.size(size)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Symbols.Add,
                        contentDescription = stringResource(R.string.reaction_more),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            onMix?.let { onClick ->
                Surface(
                    onClick = onClick,
                    shape = MaterialShapes.Puffy.toShape(),
                    color = colors.tertiaryContainer,
                    contentColor = colors.onTertiaryContainer,
                    modifier = Modifier.size(size)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Symbols.Sticker, contentDescription = stringResource(R.string.kitchen_react))
                    }
                }
            }
        }
    }
}

@Composable
private fun LiftedBubble(message: TimelineEntry.Message, found: List<FoundEntity>) {
    val colors = MaterialTheme.colorScheme
    val own = message.isOwn
    val tint = LocalRoomTint.current.takeOrElse { colors.primary }
    // Tertiary on the user's own tinted bubble would hardly show: their underline is the text colour.
    val highlight = if (own) inkOn(tint) else colors.tertiary
    val text = when (val body = message.body) {
        is MessageBody.Text -> remember(body.text, found, highlight) { underlined(body.text, found, highlight) }
        else -> AnnotatedString(summaryOf(body))
    }
    // The message itself, its tail still pointing at its sender, held a little bigger.
    val foot = TransformOrigin(if (own) 1f else 0f, 1f)
    val shape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (own) 20.dp else 6.dp,
        bottomEnd = if (own) 6.dp else 20.dp
    )
    Surface(
        shape = shape,
        color = if (own) tint else colors.surfaceContainerHigh,
        contentColor = if (own) inkOn(tint) else colors.onSurface,
        shadowElevation = Elevation.Lifted,
        modifier = Modifier
            .widthIn(max = 320.dp)
            .graphicsLayer {
                scaleX = LIFT_SCALE
                scaleY = LIFT_SCALE
                transformOrigin = foot
            }
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = MAX_LINES,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

/** [text] with each thing the phone found in it underlined, where the chips under it act on. */
private fun underlined(text: String, found: List<FoundEntity>, color: Color): AnnotatedString = buildAnnotatedString {
    append(text)
    val style = SpanStyle(color = color, fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline)
    found.forEach { entity ->
        val at = text.indexOf(entity.text)
        if (at >= 0) addStyle(style, at, at + entity.text.length)
    }
}

// The meta line sits on the scrim, which is dark in both themes.
private const val META_ALPHA = 0.85f
private const val MAX_LINES = 8
private const val REACT_FIRST = 80L
private const val REACT_STEP = 40L
private const val BAR_FROM = 0.8f
private const val MENU_DELAY = 120L
private const val MENU_FROM = 0.85f
private const val LIFT_SCALE = 1.04f
private val MenuWidth = 300.dp
