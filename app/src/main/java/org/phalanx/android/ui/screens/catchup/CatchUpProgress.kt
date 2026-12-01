package org.phalanx.android.ui.screens.catchup

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.theme.LocalReducedMotion

/**
 * How far the catch-up has got: one bar filling from the primary into the tertiary colour as the
 * chats are read, breathing while one is being read, and a short line under it.
 */
@Composable
internal fun CatchUpProgress(cards: List<CatchUpCard>, modifier: Modifier = Modifier) {
    val total = cards.size
    val read = cards.count { it.state is CardState.Done || it.state is CardState.Failed }
    val motion = MaterialTheme.motionScheme
    val colors = MaterialTheme.colorScheme
    val filled by animateFloatAsState(
        if (total == 0) 0f else read.toFloat() / total,
        motion.slowSpatialSpec()
    )
    val reading = cards.any { it.state == CardState.Reading } && !LocalReducedMotion.current
    val alpha = if (reading) {
        val value by rememberInfiniteTransition(label = "reading").animateFloat(
            initialValue = 1f,
            targetValue = PULSE_LOW,
            animationSpec = infiniteRepeatable(tween(PULSE_MILLIS), RepeatMode.Reverse),
            label = "pulse"
        )
        value
    } else {
        1f
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(BarShape)
                .background(colors.surfaceContainerHigh)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(filled.coerceIn(0f, 1f))
                    .height(8.dp)
                    .graphicsLayer { this.alpha = alpha }
                    .clip(BarShape)
                    .background(Brush.horizontalGradient(listOf(colors.primary, colors.tertiary)))
            )
        }
        AnimatedContent(
            targetState = read == total,
            transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.defaultEffectsSpec()) },
            label = "caption"
        ) { done ->
            Text(
                text = if (done) {
                    pluralStringResource(R.plurals.catch_up_all_read, total, total)
                } else {
                    pluralStringResource(R.plurals.catch_up_progress, total, read, total)
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}

private val BarShape = RoundedCornerShape(4.dp)
private const val PULSE_LOW = 0.55f
private const val PULSE_MILLIS = 700
