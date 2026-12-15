package org.phalanx.android.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * The flash of colour at the top of a screen: two soft radial washes of [tint] behind the title,
 * fading into the surface before the content starts. The tint says where the user is: the room's
 * face in a conversation, the network picked on the home screen, the screen's accent elsewhere.
 *
 * It fades in once and follows a new tint, then stays still: no animation runs while the screen
 * sits idle, so it costs no frames. Applied to the Scaffold, whose own container must then be
 * transparent, so the glow shows under a transparent top bar. Not [opaque], it lays only the washes,
 * for a glass bar that carries the glow over the blur.
 */
@Composable
internal fun Modifier.screenGlow(tint: Color, opaque: Boolean = true): Modifier {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val dark = colors.surface.luminance() < HALF
    val strength = if (dark) DARK_STRENGTH else LIGHT_STRENGTH
    val color by animateColorAsState(tint, motion.slowEffectsSpec())
    val shown = remember { Animatable(0f) }
    LaunchedEffect(Unit) { shown.animateTo(1f, motion.slowEffectsSpec()) }
    return (if (opaque) background(colors.surface) else this).drawWithCache {
        val width = size.width
        val alpha = strength * shown.value
        val main = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), color.copy(alpha = 0f)),
            center = Offset(width * MAIN_X, width * MAIN_Y),
            radius = width * MAIN_RADIUS
        )
        val side = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha * SIDE_SHARE), color.copy(alpha = 0f)),
            center = Offset(width * SIDE_X, 0f),
            radius = width * SIDE_RADIUS
        )
        onDrawBehind {
            drawRect(main)
            drawRect(side)
        }
    }
}

private const val HALF = 0.5f
private const val DARK_STRENGTH = 0.34f
private const val LIGHT_STRENGTH = 0.22f
private const val MAIN_X = 0.24f
private const val MAIN_Y = 0.08f
private const val MAIN_RADIUS = 0.82f
private const val SIDE_X = 0.86f
private const val SIDE_SHARE = 0.6f
private const val SIDE_RADIUS = 0.55f
