package org.phalanx.android.ui.screens.room

import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.Member
import org.phalanx.android.ui.components.MatrixAvatar
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.raised

/**
 * Who is typing, as at the foot of the conversation: their faces, then a bubble of three dots
 * bobbing in turn, as their next message will land there. Still under reduced motion. The words
 * ("Léa is typing…") are read out, and shown in the title bar.
 */
@Composable
internal fun TypingIndicator(typers: List<Member>, isGroupChat: Boolean, modifier: Modifier = Modifier) {
    val label = typingText(typers, isGroupChat)
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = label
            liveRegion = LiveRegionMode.Polite
        }
    ) {
        Row {
            typers.take(MAX_AVATARS).forEachIndexed { i, typer ->
                MatrixAvatar(typer.name, typer.avatar, 28.dp, Modifier.offset(x = (-10 * i).dp))
            }
        }
        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.raised) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                repeat(DOTS) { BobbingDot(it) }
            }
        }
    }
}

/** "Léa is typing…", "Léa and Tom are typing…", or a plain "typing…" in a one-to-one chat. */
@Composable
internal fun typingText(typers: List<Member>, isGroupChat: Boolean): String =
    if (isGroupChat) typingLabel(typers.map { it.name }) else stringResource(R.string.typing_dm)

@Composable
private fun BobbingDot(index: Int) {
    val reduced = LocalReducedMotion.current
    val lift = with(LocalDensity.current) { DotLift.toPx() }
    val bob = if (reduced) {
        null
    } else {
        rememberInfiniteTransition(label = "typing").animateFloat(
            initialValue = 0f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                keyframes {
                    durationMillis = BOB_MILLIS
                    1f at TOP_MILLIS
                    0f at LANDED_MILLIS
                },
                initialStartOffset = StartOffset(index * DOT_DELAY_MILLIS)
            ),
            label = "dot"
        )
    }
    Box(
        Modifier
            .size(6.dp)
            .graphicsLayer {
                val up = bob?.value ?: 1f
                translationY = -up * lift
                alpha = REST_ALPHA + (1f - REST_ALPHA) * up
            }
            .background(MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
    )
}

private const val DOTS = 3
private const val BOB_MILLIS = 1200
private const val TOP_MILLIS = 360
private const val LANDED_MILLIS = 720
private const val DOT_DELAY_MILLIS = 150
private const val REST_ALPHA = 0.45f
private val DotLift = 3.dp
private const val MAX_AVATARS = 3

@Composable
private fun typingLabel(names: List<String>): String = when (names.size) {
    1 -> stringResource(R.string.typing_one, names[0])
    2 -> stringResource(R.string.typing_two, names[0], names[1])
    else -> pluralStringResource(R.plurals.typing_many, names.size - 1, names[0], names.size - 1)
}
