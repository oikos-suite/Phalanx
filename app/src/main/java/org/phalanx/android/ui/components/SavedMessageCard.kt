package org.phalanx.android.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.card
import org.phalanx.android.ui.theme.faceShape

private const val MAX_TEXT_LINES = 6
private const val STRIKE_ALPHA = 0.7f
private const val STRIKE_DELAY_MILLIS = 250L

/**
 * A message kept aside (a reminder, a saved message, a deleted one) as a card, the face of the chat
 * it came from beside where it was said. With a [tag] (when a reminder is due) the tag and [action]
 * head the card and the message sits beside the face; without one, the face, [place], [meta] and
 * [action] make a header and the message reads under it. [struck] crosses the message out.
 */
@Composable
internal fun SavedMessageCard(
    face: String,
    place: String,
    text: String,
    modifier: Modifier = Modifier,
    /** The chat it came from, for its photo and shape; null shows a person's initial. */
    chat: RoomSummary? = null,
    meta: String? = null,
    tag: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    struck: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val placeStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
    val shape = faceShape(chat?.isDirect != false)
    val body: @Composable () -> Unit = {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (tag != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    tag()
                    Spacer(Modifier.weight(1f))
                    action?.invoke()
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(end = 8.dp)) {
                    MatrixAvatar(name = face, media = chat?.avatar, size = 36.dp, shape = shape)
                    Column {
                        Text(place, style = placeStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Message(text, struck)
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MatrixAvatar(name = face, media = chat?.avatar, size = 32.dp, shape = shape)
                    Column(Modifier.weight(1f)) {
                        Text(place, style = placeStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        meta?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                    action?.invoke()
                }
                Message(text, struck, Modifier.padding(end = 8.dp))
            }
        }
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = CardShape,
            color = colors.card,
            modifier = modifier.fillMaxWidth()
        ) { body() }
    } else {
        Surface(shape = CardShape, color = colors.card, modifier = modifier.fillMaxWidth()) { body() }
    }
}

/** The message at reading size; [struck], a line in the error colour runs through each line of it. */
@Composable
private fun Message(text: String, struck: Boolean, modifier: Modifier = Modifier) {
    val error = MaterialTheme.colorScheme.error
    val reduced = LocalReducedMotion.current
    val drawn = remember { Animatable(if (!struck || reduced) 1f else 0f) }
    val spring = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    LaunchedEffect(struck) {
        if (struck && drawn.value < 1f) {
            delay(STRIKE_DELAY_MILLIS)
            drawn.animateTo(1f, spring)
        }
    }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        maxLines = MAX_TEXT_LINES,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { layout = it },
        modifier = modifier.drawWithContent {
            drawContent()
            val lines = layout ?: return@drawWithContent
            if (!struck) return@drawWithContent
            for (line in 0 until lines.lineCount) {
                val y = (lines.getLineTop(line) + lines.getLineBottom(line)) / 2
                val start = lines.getLineLeft(line)
                val end = start + (lines.getLineRight(line) - start) * drawn.value.coerceIn(0f, 1f)
                drawLine(error.copy(alpha = STRIKE_ALPHA), Offset(start, y), Offset(end, y), 1.5.dp.toPx())
            }
        }
    )
}

/** A small rounded label over a card, such as when a reminder is due; [ringing] shakes its icon. */
@Composable
internal fun CardTag(icon: ImageVector, text: String, ringing: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = CircleShape, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
        Row(
            modifier = Modifier.height(30.dp).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp).ringing(ringing))
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}
