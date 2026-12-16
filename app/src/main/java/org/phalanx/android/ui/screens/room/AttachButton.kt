package org.phalanx.android.ui.screens.room

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.LocalPageGlass
import org.phalanx.android.ui.components.glassControlColor
import org.phalanx.android.ui.components.pressShrink
import org.phalanx.android.ui.theme.Symbols

/**
 * The composer's "+". Opening the tray turns it into a cross in the chat's colour: the plus
 * alone makes the eighth of a turn while the button squares off on the theme's spring, staying
 * upright inside its place in the bar, so the same button reads as the way out.
 */
@Composable
internal fun AttachButton(open: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val tint = LocalRoomTint.current.takeOrElse { colors.primary }
    val turn by animateFloatAsState(if (open) OPEN_TURN else 0f, motion.defaultSpatialSpec())
    val corner by animateDpAsState(if (open) OpenCorner else Size / 2, motion.defaultSpatialSpec())
    // At rest a control on the composer: see-through on its glass, the field's pill colour otherwise.
    val rest = if (LocalPageGlass.current != null) glassControlColor() else colors.surfaceContainerHigh
    val container by animateColorAsState(if (open) tint else rest, motion.defaultEffectsSpec())
    val content by animateColorAsState(if (open) inkOn(tint) else colors.onSurface, motion.defaultEffectsSpec())
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(corner),
        color = container,
        contentColor = content,
        interactionSource = interaction,
        modifier = Modifier.size(Size).pressShrink(interaction)
    ) {
        Box(contentAlignment = Alignment.Center) {
            val label = if (open) R.string.composer_attach_close else R.string.composer_attach
            Icon(
                Symbols.Add,
                contentDescription = stringResource(label),
                modifier = Modifier.graphicsLayer { rotationZ = turn }
            )
        }
    }
}

private val Size = 52.dp
private val OpenCorner = 16.dp
private const val OPEN_TURN = 45f
