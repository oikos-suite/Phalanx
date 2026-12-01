package org.phalanx.android.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.util.lerp
import org.phalanx.android.ui.theme.AvatarShape
import org.phalanx.android.ui.theme.LocalReducedMotion

/**
 * A rounded square that slowly breathes through softer and lopsided forms and back, for a face or a
 * mark that should feel alive. With reduced motion it is the plain avatar shape.
 */
@Composable
internal fun rememberMorphShape(): Shape {
    if (LocalReducedMotion.current) return AvatarShape
    val at by rememberInfiniteTransition(label = "morph").animateFloat(
        initialValue = 0f,
        targetValue = Forms.size.toFloat(),
        // Linear over the whole loop; each step between two forms eases on its own below.
        animationSpec = infiniteRepeatable(tween(MORPH_MILLIS * Forms.size, easing = LinearEasing)),
        label = "form"
    )
    val step = at.toInt().coerceAtMost(Forms.lastIndex)
    val from = Forms[step]
    val to = Forms[(step + 1) % Forms.size]
    val t = FastOutSlowInEasing.transform(at - step)
    fun corner(i: Int) = lerp(from[i].toFloat(), to[i].toFloat(), t).toInt()
    return RoundedCornerShape(
        topStartPercent = corner(TOP_START),
        topEndPercent = corner(TOP_END),
        bottomEndPercent = corner(BOTTOM_END),
        bottomStartPercent = corner(BOTTOM_START)
    )
}

// Each form's corners, in percent: top start, top end, bottom end, bottom start.
private val Forms = listOf(
    intArrayOf(SQUARE, SQUARE, SQUARE, SQUARE),
    intArrayOf(ROUND, ROUND, ROUND, ROUND),
    intArrayOf(TIGHT, ROUND, TIGHT, ROUND),
    intArrayOf(ROUND, TIGHT, ROUND, TIGHT)
)

private const val SQUARE = 40
private const val ROUND = 50
private const val TIGHT = 30

private const val TOP_START = 0
private const val TOP_END = 1
private const val BOTTOM_END = 2
private const val BOTTOM_START = 3
private const val MORPH_MILLIS = 2500
