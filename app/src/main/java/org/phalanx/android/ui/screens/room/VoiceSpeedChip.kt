package org.phalanx.android.ui.screens.room

import android.media.MediaPlayer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import org.phalanx.android.R
import org.phalanx.android.data.model.VoiceSpeed
import org.phalanx.android.ui.components.withHaptic
import org.phalanx.android.ui.theme.ChipShape

/** "1×", "1,5×", "2×": a tap moves to the next speed. Takes the duration's place once playback has begun. */
@Composable
internal fun VoiceSpeedChip(speed: VoiceSpeed, onNext: () -> Unit, modifier: Modifier = Modifier) {
    val ink = LocalContentColor.current
    val label = stringResource(R.string.voice_speed_label, NumberFormat.getInstance().format(speed.factor))
    val description = stringResource(R.string.voice_speed_change, label)
    Surface(
        onClick = withHaptic(HapticFeedbackType.SegmentTick, onNext),
        shape = ChipShape,
        color = ink.copy(alpha = 0.16f),
        contentColor = ink,
        modifier = modifier.semantics { contentDescription = description }
    ) {
        Box(Modifier.defaultMinSize(minWidth = 40.dp).padding(horizontal = 8.dp, vertical = 4.dp), Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

/**
 * Plays [player] at [speed]. Setting a speed starts a paused player on its own, so a paused one
 * is left alone: [MediaPlayer.start] is then followed by this call when it resumes.
 */
internal fun MediaPlayer.applySpeed(speed: VoiceSpeed) {
    if (!isPlaying) return
    playbackParams = playbackParams.setSpeed(speed.factor)
}
