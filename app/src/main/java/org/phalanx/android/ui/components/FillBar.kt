package org.phalanx.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import org.phalanx.android.ui.theme.control

/**
 * A thin rounded bar filling to [progress] in the accent colour, on [track]: one accent per view,
 * so progress never brings a second colour in. On a bubble, [fill] is the bubble's own ink. [alpha]
 * lets a caller make the fill breathe while work is under way.
 */
@Composable
internal fun FillBar(
    progress: Float,
    height: Dp,
    modifier: Modifier = Modifier,
    track: Color = MaterialTheme.colorScheme.control,
    fill: Color = MaterialTheme.colorScheme.primary,
    alpha: () -> Float = { 1f }
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(track)
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(height)
                .graphicsLayer { this.alpha = alpha() }
                .clip(CircleShape)
                .background(fill)
        )
    }
}
