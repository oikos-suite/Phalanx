package org.phalanx.android.ui.components

import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import org.phalanx.android.ui.theme.LocalReducedMotion

/**
 * A bell or clock that rings now and then: a short shake, then still for most of the beat, so it
 * draws the eye without nagging. Off, or with reduced motion, it does nothing.
 */
@Composable
internal fun Modifier.ringing(on: Boolean): Modifier {
    if (!on || LocalReducedMotion.current) return this
    val angle by rememberInfiniteTransition(label = "ringing").animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = RING_MILLIS
                0f at 0
                -SWING at SWING_LEFT
                SWING at SWING_RIGHT
                -SWING / 2 at SWING_BACK
                0f at SWING_STILL
            },
            initialStartOffset = StartOffset(SWING_RIGHT)
        ),
        label = "angle"
    )
    return graphicsLayer { rotationZ = angle }
}

private const val RING_MILLIS = 2400
private const val SWING_LEFT = 80
private const val SWING_RIGHT = 160
private const val SWING_BACK = 240
private const val SWING_STILL = 320
private const val SWING = 14f
