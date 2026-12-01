package org.phalanx.android.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import org.phalanx.android.ui.theme.LocalReducedMotion

/**
 * Something calm and alive, such as a shield that guards: it swells by [by] and settles, slowly and
 * for ever. With reduced motion it stays still.
 */
@Composable
internal fun Modifier.breathing(by: Float = BREATH): Modifier {
    if (LocalReducedMotion.current) return this
    val scale by rememberInfiniteTransition(label = "breathing").animateFloat(
        initialValue = 1f,
        targetValue = 1f + by,
        // A breath is a slow ease in and out; a spring would bounce, which a breath never does.
        animationSpec = infiniteRepeatable(tween(BREATH_MILLIS), RepeatMode.Reverse),
        label = "scale"
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

private const val BREATH = 0.06f
private const val BREATH_MILLIS = 1500
