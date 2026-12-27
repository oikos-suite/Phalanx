package org.phalanx.android.ui.screens.room

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.phalanx.android.R
import org.phalanx.android.data.model.MediaRef
import org.phalanx.android.data.model.MessageBody
import org.phalanx.android.data.model.VoiceSpeed
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.page
import org.phalanx.android.ui.theme.tabular

private const val PROGRESS_TICK_MILLIS = 100L
private const val MIN_BAR = 0.08f
private const val BARS = 40
private const val FLAT_LEVEL = 0.25f

/** Play/pause, the waveform filling up as it plays, and the duration. */
@Composable
internal fun AudioContent(
    entryId: String,
    body: MessageBody.Audio,
    resolve: suspend (MediaRef, String, String?) -> Uri?,
    modifier: Modifier = Modifier,
    speeds: VoiceSpeedViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playing by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    val chain = LocalVoiceChain.current
    // Only voice messages change speed; music and other audio always play as recorded.
    val chosenSpeed by speeds.speed.collectAsStateWithLifecycle()
    val speed by rememberUpdatedState(if (body.isVoice) chosenSpeed else VoiceSpeed.Normal)
    LaunchedEffect(speed) { player?.applySpeed(speed) }

    DisposableEffect(Unit) { onDispose { player?.release() } }
    // Only ticks while sound is actually playing.
    LaunchedEffect(playing) {
        while (playing) {
            player?.let { if (it.duration > 0) progress = it.currentPosition.toFloat() / it.duration }
            delay(PROGRESS_TICK_MILLIS)
        }
    }

    fun toggle() {
        val current = player
        when {
            current != null && playing -> current.pause().also { playing = false }
            current != null -> {
                current.start()
                current.applySpeed(speed)
                playing = true
            }
            !loading -> scope.launch {
                loading = true
                val uri = resolve(body.media, body.filename, body.mimeType)
                player = uri?.let {
                    prepare(context, it, body.isVoice, onReady = { ready ->
                        ready.applySpeed(speed)
                        playing = true
                    }, onDone = {
                        playing = false
                        progress = 0f
                        if (body.isVoice) chain?.ended(entryId)
                    })
                }
                loading = false
            }
        }
    }

    // The previous voice message ended: this one's turn.
    if (chain?.pending == entryId) {
        LaunchedEffect(Unit) {
            chain.pending = null
            if (!playing) toggle()
        }
    }

    // Once a voice message has started, the speed chip takes the duration's place.
    val speedChip: (@Composable () -> Unit)? =
        if (body.isVoice && player != null) { { VoiceSpeedChip(speed, speeds::next) } } else null
    AudioPlayerRow(::toggle, loading, playing, progress, body, speedChip, modifier)
}

@Composable
private fun AudioPlayerRow(
    onToggle: () -> Unit,
    loading: Boolean,
    playing: Boolean,
    progress: Float,
    body: MessageBody.Audio,
    speedChip: (@Composable () -> Unit)?,
    modifier: Modifier
) {
    // The bubble's accent fills the play disc, and the bubble's colour cuts the icon out of it.
    val accent = LocalBubbleAccent.current.takeOrElse { LocalContentColor.current }
    val ground = LocalBubbleColor.current.takeOrElse { MaterialTheme.colorScheme.page }
    Row(
        modifier = modifier.padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(onClick = onToggle, shape = CircleShape, color = accent, contentColor = ground) {
            Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                val icon = Modifier.size(18.dp)
                when {
                    loading -> LoadingIndicator(icon, color = ground)
                    playing -> Icon(Symbols.Pause, stringResource(R.string.timeline_pause), icon)
                    else -> Icon(Symbols.PlayArrow, stringResource(R.string.timeline_play), icon)
                }
            }
        }
        // Every audio message gets the same bars; senders that include no waveform get a flat one,
        // so a message looks the same whichever client sent it.
        val bars = remember(body.waveform) {
            body.waveform?.takeIf { it.isNotEmpty() }?.let { downsample(it, BARS) } ?: List(BARS) { FLAT_LEVEL }
        }
        Waveform(bars, progress, Modifier.width(140.dp).height(22.dp), played = accent)
        if (speedChip != null) {
            speedChip()
        } else {
            Text(
                text = body.durationMillis?.let(::formatDuration) ?: stringResource(kindLabel(body)),
                style = MaterialTheme.typography.labelMedium.tabular()
            )
        }
    }
}

/** Starts playing as soon as it is ready. Null when the file cannot be read. */
private fun prepare(
    context: Context,
    uri: Uri,
    speech: Boolean,
    onReady: (MediaPlayer) -> Unit,
    onDone: () -> Unit
): MediaPlayer? {
    val player = MediaPlayer()
    return try {
        player.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(if (speech) AudioAttributes.CONTENT_TYPE_SPEECH else AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        player.setDataSource(context, uri)
        player.setOnPreparedListener {
            it.start()
            onReady(it)
        }
        player.setOnCompletionListener { onDone() }
        player.prepareAsync()
        player
    } catch (_: IOException) {
        player.release()
        null
    }
}

@Composable
internal fun Waveform(
    samples: List<Float>,
    progress: Float,
    modifier: Modifier = Modifier,
    played: Color = LocalContentColor.current
) {
    val rest = LocalContentColor.current.copy(alpha = 0.35f)
    Canvas(modifier) {
        val gap = 2.dp.toPx()
        val count = samples.size
        val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(1f)
        samples.forEachIndexed { index, sample ->
            val barHeight = size.height * sample.coerceAtLeast(MIN_BAR)
            val x = index * (barWidth + gap)
            drawRoundRect(
                color = if (index.toFloat() / count < progress) played else rest,
                topLeft = Offset(x, (size.height - barHeight) / 2),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2)
            )
        }
    }
}

/** Senders may send hundreds of samples; the bubble has room for [count] bars, each the loudest of its slice. */
private fun downsample(samples: List<Float>, count: Int): List<Float> {
    if (samples.size <= count) return samples
    return List(count) { bar ->
        val from = bar * samples.size / count
        val to = ((bar + 1) * samples.size / count).coerceAtLeast(from + 1)
        samples.subList(from, to).max()
    }
}
