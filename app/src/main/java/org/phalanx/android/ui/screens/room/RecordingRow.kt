package org.phalanx.android.ui.screens.room

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.LocalUiSounds
import org.phalanx.android.ui.components.UiSound
import org.phalanx.android.ui.components.withHaptic
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.tabular

// Must match the recorder's sampling interval: one level per tenth of a second.
private const val MILLIS_PER_SAMPLE = 100L
private const val VISIBLE_BARS = 40
private const val DOT_MILLIS = 500
private const val DOT_DIM = 0.3f
private const val DISC = 0.16f
private val PillHeight = 56.dp

/**
 * While a voice message is recorded the mic grows leftwards into a bar of the chat's colour, over
 * the field: discard, a beating dot, the time and the live waveform, and the mic itself to send.
 * With a speech model, the recording can be written out as text instead.
 */
@Composable
internal fun RecordingRow(levels: List<Float>, onCancel: () -> Unit, onSend: () -> Unit, onDictate: (() -> Unit)?) {
    val tint = LocalRoomTint.current.takeOrElse { MaterialTheme.colorScheme.primary }
    val ink = inkOn(tint)
    val recording = stringResource(R.string.composer_recording)
    val reduced = LocalReducedMotion.current
    val grow = remember { Animatable(if (reduced) 1f else 0f) }
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(Unit) { grow.animateTo(1f, spring) }
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            shape = CardShape,
            color = tint,
            contentColor = ink,
            modifier = Modifier
                .widthIn(min = PillHeight)
                .fillMaxWidth(grow.value.coerceIn(0f, 1f))
                .height(PillHeight)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                // The contents show once the bar has room for them.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer { alpha = (grow.value * 2f - 1f).coerceIn(0f, 1f) }
                        .semantics { contentDescription = recording }
                ) {
                    RoundAction(
                        Symbols.Delete,
                        R.string.composer_record_cancel,
                        ink,
                        withHaptic(HapticFeedbackType.Reject, onCancel)
                    )
                    RecordingDot()
                    Text(
                        formatDuration(levels.size * MILLIS_PER_SAMPLE),
                        style = MaterialTheme.typography.labelLarge.tabular(),
                        fontWeight = FontWeight.Medium
                    )
                    // The newest samples on the right; older ones scroll off the left as it grows.
                    Waveform(
                        samples = levels.takeLast(VISIBLE_BARS).ifEmpty { listOf(0f) },
                        progress = 1f,
                        modifier = Modifier.weight(1f).height(26.dp)
                    )
                    onDictate?.let {
                        RoundAction(Symbols.SpeechToText, R.string.composer_record_dictate, ink, it)
                    }
                }
                val sounds = LocalUiSounds.current
                val send = withHaptic(HapticFeedbackType.ContextClick) {
                    sounds.play(UiSound.Sent)
                    onSend()
                }
                Surface(onClick = send, shape = CircleShape, color = Color.Transparent, contentColor = ink) {
                    Box(Modifier.size(PillHeight), contentAlignment = Alignment.Center) {
                        Icon(Symbols.Send, contentDescription = stringResource(R.string.composer_record_send))
                    }
                }
            }
        }
    }
}

/** A soft disc on the bar, a shade of its own [ink]: the send button at the end stays the main way out. */
@Composable
private fun RoundAction(
    icon: ImageVector,
    @StringRes label: Int,
    ink: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = ink.copy(alpha = DISC),
        contentColor = ink,
        modifier = Modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = stringResource(label), modifier = Modifier.size(20.dp))
        }
    }
}

/** Beats while the microphone is open. */
@Composable
private fun RecordingDot() {
    val reduced = LocalReducedMotion.current
    val beat by rememberInfiniteTransition(label = "recording").animateFloat(
        initialValue = 1f,
        targetValue = if (reduced) 1f else DOT_DIM,
        animationSpec = infiniteRepeatable(tween(DOT_MILLIS), RepeatMode.Reverse),
        label = "dot"
    )
    Box(
        Modifier
            .size(8.dp)
            .graphicsLayer { alpha = beat }
            .background(MaterialTheme.colorScheme.error, CircleShape)
    )
}
