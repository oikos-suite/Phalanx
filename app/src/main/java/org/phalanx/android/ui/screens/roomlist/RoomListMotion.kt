package org.phalanx.android.ui.screens.roomlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.hypot
import org.phalanx.android.ui.components.pressShrink

private const val PRESSED_SCALE = 0.97f

// The middle of the floating toolbar, over the navigation bar.
private val SearchFromBottom = 48.dp

/**
 * Opens the search as a circle growing out of the toolbar's search pill until it covers the screen, and
 * closes it back into the pill, so it reads as the pill unfolding rather than a new page.
 */
@Composable
internal fun SearchReveal(visible: Boolean, content: @Composable () -> Unit) {
    val motion = MaterialTheme.motionScheme
    val density = LocalDensity.current
    val bottom = WindowInsets.navigationBars.getBottom(density)
    AnimatedVisibility(visible = visible, enter = EnterTransition.None, exit = ExitTransition.None) {
        val open by transition.animateFloat(
            transitionSpec = {
                if (targetState == EnterExitState.Visible) motion.defaultSpatialSpec() else motion.fastEffectsSpec()
            }
        ) { if (it == EnterExitState.Visible) 1f else 0f }
        Box(
            Modifier.drawWithContent {
                val center = Offset(size.width / 2, size.height - bottom - SearchFromBottom.toPx())
                val reach = hypot(size.width, size.height)
                val circle = Path().apply { addOval(Rect(center, reach * open.coerceIn(0f, 1f))) }
                clipPath(circle) { this@drawWithContent.drawContent() }
            }
        ) { content() }
    }
}

/** Pressing sinks the row a little, the Expressive cue that a long press will act on it. */
@Composable
internal fun Modifier.pressSink(interaction: InteractionSource): Modifier = pressShrink(interaction, PRESSED_SCALE)
