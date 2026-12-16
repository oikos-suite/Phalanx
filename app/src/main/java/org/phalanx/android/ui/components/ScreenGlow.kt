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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.MeshGradientPainter
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * The flash of colour at the top of a screen: a mesh gradient of [tint] behind the title, strongest
 * in the top corner the title sits in, drifting towards the theme's primary on the far side and
 * fading into the surface before the content starts. The tint says where the user is: the room's
 * face in a conversation, the network picked on the home screen, the screen's accent elsewhere.
 *
 * It fades in once and follows a new tint, then stays still: no animation runs while the screen
 * sits idle, so it costs no frames. Applied to the Scaffold, whose own container must then be
 * transparent, so the glow shows under a transparent top bar. Not [opaque], it lays only the wash,
 * for a glass bar that carries the glow over the blur.
 */
@Composable
internal fun Modifier.screenGlow(tint: Color, opaque: Boolean = true): Modifier {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val dark = colors.surface.luminance() < HALF
    val strength = if (dark) DARK_STRENGTH else LIGHT_STRENGTH
    val color by animateColorAsState(tint, motion.slowEffectsSpec())
    val primary = colors.primary
    val shown = remember { Animatable(0f) }
    LaunchedEffect(Unit) { shown.animateTo(1f, motion.slowEffectsSpec()) }
    // The colours are read while drawing, so the fade and a new tint redraw without recomposing.
    val mesh = remember(strength, primary) {
        MeshGradientPainter(rows = MESH.size - 1, columns = MESH.first().size - 1, hasBicubicColor = true) {
            val near = color
            val far = lerp(near, primary, FAR_MIX)
            MESH.forEachIndexed { row, points ->
                points.forEachIndexed { column, point ->
                    val hue = if (column >= FAR_COLUMN) far else near
                    val alpha = strength * shown.value * point.share
                    setVertex(row, column, Offset(point.x, point.y), hue.copy(alpha = alpha))
                }
            }
        }
    }
    return (if (opaque) background(colors.surface) else this).drawBehind {
        // Sized on the width alone, so a bar and the screen under it draw the very same wash.
        val wash = Size(size.width, size.width * HEIGHT)
        clipRect { with(mesh) { draw(wash) } }
    }
}

/** A point of the mesh: where it sits in the wash, and how much of the glow's strength it carries. */
private class MeshPoint(val x: Float, val y: Float, val share: Float)

private const val HALF = 0.5f
private const val DARK_STRENGTH = 0.34f
private const val LIGHT_STRENGTH = 0.22f

// As tall as the screen is wide: the wash ends a little under the title and the tabs.
private const val HEIGHT = 1f

// How far the far side drifts from the tint towards the theme's primary.
private const val FAR_MIX = 0.6f
private const val FAR_COLUMN = 2

// Brightest over the title, a second, fainter swell in the far corner, nothing left at the foot.
private val MESH = listOf(
    listOf(MeshPoint(0f, 0f, 0.9f), MeshPoint(0.3f, 0f, 1f), MeshPoint(0.68f, 0f, 0.3f), MeshPoint(1f, 0f, 0.7f)),
    listOf(
        MeshPoint(0f, 0.4f, 0.45f),
        MeshPoint(0.36f, 0.34f, 0.5f),
        MeshPoint(0.7f, 0.24f, 0.1f),
        MeshPoint(1f, 0.36f, 0.3f)
    ),
    listOf(MeshPoint(0f, 1f, 0f), MeshPoint(0.3f, 1f, 0f), MeshPoint(0.7f, 1f, 0f), MeshPoint(1f, 1f, 0f))
)
