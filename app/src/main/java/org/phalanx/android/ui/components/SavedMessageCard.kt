package org.phalanx.android.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.card

private const val MAX_TEXT_LINES = 6
private const val STRIKE_ALPHA = 0.7f
private const val STRIKE_DELAY_MILLIS = 250L

/**
 * A message kept aside (a reminder, a saved message, a deleted one) as a card: the [CardHead] of
 * where it was said, then the message under it. [due] says when a reminder goes off, in the accent.
 * [struck] crosses the message out.
 */
@Composable
internal fun SavedMessageCard(
    place: String,
    text: String,
    modifier: Modifier = Modifier,
    face: String = place,
    /** The chat it came from, for its photo and shape; null shows a person's initial. */
    chat: RoomSummary? = null,
    meta: String? = null,
    due: Due? = null,
    action: (@Composable () -> Unit)? = null,
    struck: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val body: @Composable () -> Unit = {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CardHead(
                name = place,
                face = face,
                avatar = chat?.avatar,
                person = chat?.isDirect != false,
                meta = due?.time ?: meta,
                metaColor = if (due != null) colors.primary else colors.onSurfaceVariant,
                metaIcon = Symbols.Schedule.takeIf { due != null },
                ringing = due?.soon == true,
                trailing = action,
                modifier = Modifier.heightIn(min = 48.dp)
            )
            Message(text, struck, Modifier.padding(end = 8.dp))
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

/** When a reminder goes off, and whether that is about to happen. */
@Immutable
internal class Due(val time: String, val soon: Boolean)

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
