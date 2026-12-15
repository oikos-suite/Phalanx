package org.phalanx.android.ui.screens.settings

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.ui.components.pressShrink
import org.phalanx.android.ui.theme.AvatarInk
import org.phalanx.android.ui.theme.TileShape

/** One page of settings as a tile: its shape and accent, its name, and what it holds. */
@Composable
internal fun CategoryTile(category: SettingsCategory, onClick: () -> Unit, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Surface(
        onClick = onClick,
        shape = TileShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        interactionSource = interaction,
        modifier = modifier.pressShrink(interaction, TILE_PRESSED_SCALE)
    ) {
        // Every tile the same height, the tallest a two-line name and summary need, so the grid reads
        // as one even block.
        Column(
            Modifier.heightIn(min = TileHeight).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryIcon(category, pressed)
            Text(
                text = stringResource(category.title),
                style = MaterialTheme.typography.titleMedium,
                // oikos: a tile names its page in title-medium at 700.
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(category.summary),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private const val TILE_PRESSED_SCALE = 0.95f

// Padding 32, icon 44, gaps 16, two lines of title (44) and of summary (40).
private val TileHeight = 176.dp

/**
 * Each page gets its own pastel, the icon on a rounded square in it; pressed, the square rounds
 * further towards a circle, so the tile answers the finger.
 */
@Composable
private fun CategoryIcon(category: SettingsCategory, pressed: Boolean) {
    val round by animateIntAsState(
        if (pressed) PRESSED_ROUND else REST_ROUND,
        MaterialTheme.motionScheme.fastSpatialSpec()
    )
    Surface(shape = RoundedCornerShape(percent = round), color = toneOf(category), contentColor = AvatarInk) {
        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            Icon(painterResource(category.icon), contentDescription = null, modifier = Modifier.size(22.dp))
        }
    }
}

private const val REST_ROUND = 40
private const val PRESSED_ROUND = 50
