package org.phalanx.android.ui.screens.roomlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlin.math.hypot
import org.phalanx.android.ui.components.pressShrink

private const val PRESSED_SCALE = 0.97f

/**
 * Opens the search as a circle growing out of the home's search button, whose centre is [from],
 * until it covers the screen, and closes it back into the button, so it reads as the button
 * unfolding rather than a new page.
 */
@Composable
internal fun SearchReveal(visible: Boolean, from: () -> Offset, content: @Composable () -> Unit) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(visible = visible, enter = EnterTransition.None, exit = ExitTransition.None) {
        val open by transition.animateFloat(
            transitionSpec = {
                if (targetState == EnterExitState.Visible) motion.defaultSpatialSpec() else motion.fastEffectsSpec()
            }
        ) { if (it == EnterExitState.Visible) 1f else 0f }
        Box(
            Modifier.drawWithContent {
                val reach = hypot(size.width, size.height)
                val circle = Path().apply { addOval(Rect(from(), reach * open.coerceIn(0f, 1f))) }
                clipPath(circle) { this@drawWithContent.drawContent() }
            }
        ) { content() }
    }
}

/** Pressing sinks the row a little, the Expressive cue that a long press will act on it. */
@Composable
internal fun Modifier.pressSink(interaction: InteractionSource): Modifier = pressShrink(interaction, PRESSED_SCALE)
