package org.phalanx.android.ui.screens.roomlist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.phalanx.android.data.model.Bridge

/**
 * The networks a chat is on, as small app icons overlapping at the avatar's foot, ringed in the
 * row's [ring] colour so they read as cut out of it. Nothing for a chat on Matrix alone.
 */
@Composable
internal fun NetworkBadges(networks: List<Bridge>, ring: Color, modifier: Modifier = Modifier) {
    if (networks.isEmpty()) return
    val description = networks.map { stringResource(it.label) }.joinToString()
    Box(modifier.semantics { contentDescription = description }) {
        networks.asReversed().forEachIndexed { reversed, bridge ->
            val index = networks.size - 1 - reversed
            NetworkBadge(bridge, ring, Modifier.offset(x = -STEP * index))
        }
    }
}

/**
 * One network as its own app icon would show it, so every badge is the same size and weight: the
 * logo in white on the brand's colour, or, for a logo that is already a filled disc or tile, the
 * logo itself in the brand's colour over white, as the icon on the home screen looks.
 */
@Composable
private fun NetworkBadge(bridge: Bridge, ring: Color, modifier: Modifier = Modifier) {
    val logo = bridge.logo
    val filled = bridge in FilledLogos
    Surface(
        shape = CircleShape,
        color = if (filled) Color.White else bridge.brand,
        contentColor = if (filled) bridge.brand else Color.White,
        border = BorderStroke(RING, ring),
        modifier = modifier.size(BADGE)
    ) {
        Box(contentAlignment = Alignment.Center) {
            when {
                logo == null -> Text(stringResource(bridge.label).take(1), style = MaterialTheme.typography.labelSmall)
                filled -> Icon(painterResource(logo), contentDescription = null, Modifier.size(BADGE))
                else -> Icon(painterResource(logo), contentDescription = null, Modifier.size(GLYPH))
            }
        }
    }
}

/** Logos drawn as a whole disc or tile with the mark cut out of it. */
private val FilledLogos = setOf(Bridge.Telegram, Bridge.GoogleMessages, Bridge.IMessage)

private val BADGE = 20.dp
private val GLYPH = 11.dp
private val RING = 2.dp
private val STEP = 14.dp
