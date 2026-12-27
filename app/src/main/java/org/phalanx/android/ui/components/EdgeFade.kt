package org.phalanx.android.ui.components

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Fades a horizontal row out at an edge it can still scroll past, so a row that runs off the
 * screen reads as "more this way" instead of a word cut in half. Only what comes after this
 * modifier fades: a track or a pill drawn before it stays whole.
 */
internal fun Modifier.edgeFade(state: ScrollableState): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val width = FadeWidth.toPx().coerceAtMost(size.width / 2)
            if (width <= 0f) return@drawWithContent
            if (state.canScrollBackward) {
                drawRect(
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Black), startX = 0f, endX = width),
                    blendMode = BlendMode.DstIn
                )
            }
            if (state.canScrollForward) {
                drawRect(
                    Brush.horizontalGradient(
                        listOf(Color.Black, Color.Transparent),
                        startX = size.width - width,
                        endX = size.width
                    ),
                    blendMode = BlendMode.DstIn
                )
            }
        }

private val FadeWidth = 32.dp
